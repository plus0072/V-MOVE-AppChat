package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CancelChatResult
import com.example.data.CrmRepository
import com.example.data.SendLineResult
import com.example.data.TicketSubmitResult
import com.example.model.AppTab
import com.example.model.BookingItem
import com.example.model.ChatFilter
import com.example.model.ChatRecord
import com.example.model.CustomerChatGroup
import com.example.model.FormActivityItem
import com.example.model.SummaryStat
import com.example.model.TicketPickupMethod
import com.example.model.TicketPickupRecord
import com.example.model.TicketScheduleHelper
import com.example.model.TicketScheduleRule
import com.example.util.ChatNotificationHelper
import com.example.util.LineSendMode
import com.example.util.LineSendPrefs
import com.example.util.NotificationPrefs
import com.example.util.TicketPickupPrefs
import com.example.worker.ChatSyncScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CrmUiState(
    val activeTab: AppTab = AppTab.CHATS,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val customers: List<CustomerChatGroup> = emptyList(),
    val bookings: List<BookingItem> = emptyList(),
    val summaryStats: List<SummaryStat> = emptyList(),
    val selectedCustomerId: String? = null,
    val visibleRecords: Map<String, Boolean> = emptyMap(),
    val completedRecords: Map<String, Boolean> = emptyMap(),
    val cancelledRecords: Map<String, Boolean> = emptyMap(),
    val cancelledFormRecords: List<ChatRecord> = emptyList(),
    val syncedCancelledRecordIds: Set<String> = emptySet(),
    val sendingRecordIds: Set<String> = emptySet(),
    val cancellingRecordIds: Set<String> = emptySet(),
    val isBatchCancellingData1: Boolean = false,
    val cancelRemainingCount: Int = 0,
    val chatSearchQuery: String = "",
    val chatFilter: ChatFilter = ChatFilter.ALL,
    val bookingSearchQuery: String = "",
    val filterActivity: String = "all",
    val filterItem: String = "all",
    val summarySearchQuery: String = "",
    val notificationsEnabled: Boolean = true,
    val hasNotificationPermission: Boolean = false,
    val lastCheckedTimeText: String = "ยังไม่เคยตรวจสอบ",
    val newDataBannerMessage: String? = null,
    val lineSendMode: LineSendMode = LineSendMode.DIRECT_API,
    val lineChannelToken: String = "",
    val lineOaBotId: String = LineSendPrefs.DEFAULT_LINE_OA_BOT_ID,
    val autoSendNewRecords: Boolean = false,
    val showAutoSendButton: Boolean = false,
    val ticketPickups: List<TicketPickupRecord> = emptyList(),
    val pickedUpBookingIds: Set<Int> = emptySet(),
    val isSubmittingTicket: Boolean = false,
    val ticketDateFilter: String = "all",
    val ticketTimeFilter: String = "all",
    val ticketActivityFilter: String = "all",
    val ticketItemFilter: String = "all",
    val ticketStrictRequireAll: Boolean = true,
    val ticketSearchQuery: String = "",
    val data2WebAppUrl: String = TicketPickupPrefs.DEFAULT_WEB_APP_URL,
    val formActivities: List<FormActivityItem> = emptyList(),
    val ticketScheduleRules: List<TicketScheduleRule> = emptyList(),
    val isDarkMode: Boolean = false,
    val isBulkMarkingSent: Boolean = false,
    val bulkRemainingCount: Int = 0
) {
    val selectedCustomer: CustomerChatGroup?
        get() = customers.find { it.userId == selectedCustomerId }

    val isLineAutoSendReady: Boolean
        get() = lineSendMode == LineSendMode.APPS_SCRIPT || lineChannelToken.isNotBlank()

    fun isRecordSent(record: ChatRecord): Boolean =
        completedRecords[record.recordId] == true && cancelledRecords[record.recordId] != true

    fun isRecordCancelled(record: ChatRecord): Boolean =
        cancelledRecords[record.recordId] == true || record.isCancelledStatus

    fun isRecordPending(record: ChatRecord): Boolean =
        !isRecordSent(record) && !isRecordCancelled(record)

    fun findMatchingActiveBookingInData1(record: ChatRecord): BookingItem? {
        val rName = record.inputName.trim().replace(Regex("\\s+"), " ").lowercase()
        val rAct = record.activity.trim().replace(Regex("\\s+"), " ").lowercase()
        val rItem = record.item.trim().replace(Regex("\\s+"), " ").lowercase()
        if (rName.isBlank() || rName == "-") return null

        val rPhone = record.normalizedPhone()
        return bookings.firstOrNull { b ->
            if (b.amount <= 0) return@firstOrNull false
            val bName = b.name.trim().replace(Regex("\\s+"), " ").lowercase()
            val bAct = b.activity.trim().replace(Regex("\\s+"), " ").lowercase()
            val bItem = b.item.trim().replace(Regex("\\s+"), " ").lowercase()
            val bPhone = b.phone.trimStart('\'').filter { it.isDigit() }.let { d ->
                if (d.length == 9 && !d.startsWith("0")) "0$d" else d
            }
            val baseMatch = bName == rName && bAct == rAct && bItem == rItem
            if (!baseMatch) return@firstOrNull false
            rPhone.length < 6 || bPhone.length < 6 || rPhone == bPhone
        }
    }

    fun needsData1CancelSync(record: ChatRecord): Boolean =
        record.recordId !in syncedCancelledRecordIds && findMatchingActiveBookingInData1(record) != null

    val pendingData1CancelRecords: List<ChatRecord>
        get() = cancelledFormRecords.filter { needsData1CancelSync(it) }

    val syncedCancelledFormRecords: List<ChatRecord>
        get() = cancelledFormRecords.filterNot { needsData1CancelSync(it) }

    val sortedFilteredCustomers: List<CustomerChatGroup>
        get() {
            val q = chatSearchQuery.trim().lowercase()
            return customers
                .filter { customer ->
                    val matchesSearch = q.isEmpty() ||
                        customer.displayName.lowercase().contains(q) ||
                        customer.allRecords.any {
                            it.inputName.lowercase().contains(q) ||
                                it.activity.lowercase().contains(q) ||
                                it.phone2.contains(q)
                        }
                    val hasPending = customer.allRecords.any { isRecordPending(it) }
                    val hasSent = customer.allRecords.any { isRecordSent(it) }
                    val matchesFilter = when (chatFilter) {
                        ChatFilter.ALL -> true
                        ChatFilter.PENDING -> hasPending
                        ChatFilter.SENT -> !hasPending && hasSent
                    }
                    matchesSearch && matchesFilter
                }
                .sortedWith(
                    compareBy<CustomerChatGroup> { customer ->
                        if (customer.allRecords.any { isRecordPending(it) }) 0 else 1
                    }.thenByDescending { it.lastRowIndex }
                )
        }

    val pendingCustomerCount: Int
        get() = customers.count { c -> c.allRecords.any { isRecordPending(it) } }

    val pendingRecords: List<ChatRecord>
        get() = customers.flatMap { customer ->
            customer.allRecords.filter { isRecordPending(it) }
        }

    fun isBookingPickedUp(booking: BookingItem): Boolean {
        if (booking.id in pickedUpBookingIds || booking.isPickedUpFromSheet) return true
        val colCLower = booking.colCCardNumber.trim().lowercase()
        val codeLower = booking.idCode.trim().lowercase()
        val nameLower = booking.name.trim().replace(Regex("\\s+"), " ").lowercase()
        return ticketPickups.any { pickup ->
            val pCode = pickup.code.trim().lowercase()
            val pName = pickup.name.trim().replace(Regex("\\s+"), " ").lowercase()
            val cardMatch = (colCLower.isNotBlank() && colCLower != "-" && pCode == colCLower) ||
                (codeLower.isNotBlank() && codeLower != "-" && pCode == codeLower)
            val pickedStatusMatch = pickup.status.contains("รับบัตร") &&
                nameLower.isNotBlank() && nameLower != "-" && pName == nameLower &&
                (pickup.activity == "-" || pickup.activity == booking.activity)
            (cardMatch && pickup.status.contains("รับบัตร")) || pickedStatusMatch
        }
    }

    fun findChatDisplayNameForBooking(booking: BookingItem): String? {
        val bName = booking.name.trim().replace(Regex("\\s+"), " ").lowercase()
        val bPhone = booking.phone.filter { it.isDigit() }.let { d ->
            if (d.length == 9 && !d.startsWith("0")) "0$d" else d
        }
        val allChatRecords = customers.flatMap { it.allRecords }
        val exactMatch = allChatRecords.firstOrNull { rec ->
            val rName = rec.inputName.trim().replace(Regex("\\s+"), " ").lowercase()
            val rPhone = rec.normalizedPhone()
            val nameOk = bName.isNotBlank() && bName != "-" && rName == bName
            val phoneOk = bPhone.length >= 6 && rPhone == bPhone
            val actOk = rec.activity.trim().equals(booking.activity.trim(), ignoreCase = true)
            (nameOk || phoneOk) && actOk && rec.displayName.isNotBlank() && rec.displayName != "-"
        }
        if (exactMatch != null) return exactMatch.displayName

        val personMatch = allChatRecords.firstOrNull { rec ->
            val rName = rec.inputName.trim().replace(Regex("\\s+"), " ").lowercase()
            val rPhone = rec.normalizedPhone()
            val nameOk = bName.isNotBlank() && bName != "-" && rName == bName
            val phoneOk = bPhone.length >= 6 && rPhone == bPhone
            (nameOk || phoneOk) && rec.displayName.isNotBlank() && rec.displayName != "-"
        }
        return personMatch?.displayName
    }

    val filteredBookings: List<BookingItem>
        get() {
            val q = bookingSearchQuery.trim().lowercase()
            return bookings.filter { b ->
                if (isBookingPickedUp(b)) return@filter false
                val chatName = findChatDisplayNameForBooking(b).orEmpty().lowercase()
                val matchSearch = q.isEmpty() ||
                    b.name.lowercase().contains(q) ||
                    b.activity.lowercase().contains(q) ||
                    b.item.lowercase().contains(q) ||
                    chatName.contains(q)
                val matchAct = filterActivity == "all" || b.activity == filterActivity
                val matchItem = filterItem == "all" || b.item == filterItem
                matchSearch && matchAct && matchItem
            }
        }

    val availableActivities: List<String>
        get() = bookings
            .filterNot(::isBookingPickedUp)
            .map { it.activity }
            .filter { it.isNotBlank() && it != "-" }
            .distinct()

    val availableItems: List<String>
        get() = bookings
            .filterNot(::isBookingPickedUp)
            .filter { filterActivity == "all" || it.activity == filterActivity }
            .map { it.item }
            .filter { it.isNotBlank() && it != "-" }
            .distinct()

    val filteredSummaryStats: List<SummaryStat>
        get() {
            val q = summarySearchQuery.trim().lowercase()
            return summaryStats.filter { s ->
                q.isEmpty() ||
                    s.activity.lowercase().contains(q) ||
                    s.item.lowercase().contains(q) ||
                    s.key.lowercase().contains(q)
            }
        }

    val totalCurrentBookings: Int
        get() = summaryStats.sumOf { it.current }

    val availableTicketDates: List<String>
        get() = bookings.map { it.date }.filter { it.isNotBlank() && it != "-" }.distinct()

    val availableTicketTimes: List<String>
        get() = bookings
            .filter { ticketDateFilter == "all" || it.date == ticketDateFilter }
            .map { it.departure }
            .filter { it.isNotBlank() && it != "-" }
            .distinct()

    val availableTicketActivities: List<String>
        get() = bookings
            .filter {
                (ticketDateFilter == "all" || it.date == ticketDateFilter) &&
                    (ticketTimeFilter == "all" || it.departure == ticketTimeFilter)
            }
            .map { it.activity }
            .filter { it.isNotBlank() && it != "-" }
            .distinct()

    val availableTicketItems: List<String>
        get() = bookings
            .filter {
                (ticketDateFilter == "all" || it.date == ticketDateFilter) &&
                    (ticketTimeFilter == "all" || it.departure == ticketTimeFilter) &&
                    (ticketActivityFilter == "all" || it.activity == ticketActivityFilter)
            }
            .map { it.item }
            .filter { it.isNotBlank() && it != "-" }
            .distinct()

    val isAllTicketFiltersSelected: Boolean
        get() = ticketDateFilter != "all" &&
            ticketTimeFilter != "all" &&
            ticketActivityFilter != "all" &&
            ticketItemFilter != "all"

    val allScheduleActivities: List<String>
        get() {
            val fromForm = formActivities
                .map { it.activity.trim() }
                .filter { it.isNotBlank() && it != "-" }
                .distinct()
            if (fromForm.isNotEmpty()) return fromForm
            return bookings
                .map { it.activity.trim() }
                .filter { it.isNotBlank() && it != "-" }
                .distinct()
        }

    fun itemsForScheduleActivity(activity: String): List<String> {
        val actTrim = activity.trim()
        val fromForm = formActivities
            .filter { actTrim == "all" || it.activity.trim().equals(actTrim, ignoreCase = true) }
            .map { it.item.trim() }
            .filter { it.isNotBlank() && it != "-" }
            .distinct()
        if (fromForm.isNotEmpty() || formActivities.isNotEmpty()) return fromForm
        return bookings
            .filter { actTrim == "all" || it.activity.trim().equals(actTrim, ignoreCase = true) }
            .map { it.item.trim() }
            .filter { it.isNotBlank() && it != "-" }
            .distinct()
    }

    fun datesForScheduleSelection(activity: String, item: String): List<String> {
        val actTrim = activity.trim()
        val itemTrim = item.trim()
        return formActivities
            .filter {
                (actTrim == "all" || it.activity.trim().equals(actTrim, ignoreCase = true)) &&
                    (itemTrim == "all" || it.item.trim().equals(itemTrim, ignoreCase = true))
            }
            .map { it.date.trim() }
            .filter { it.isNotBlank() && it != "-" }
            .distinct()
    }

    fun findFormActivityEntry(activity: String, item: String): FormActivityItem? {
        val actTrim = activity.trim()
        val itemTrim = item.trim()
        return formActivities.firstOrNull {
            it.activity.trim().equals(actTrim, ignoreCase = true) &&
                (itemTrim == "all" || it.item.trim().equals(itemTrim, ignoreCase = true))
        } ?: formActivities.firstOrNull {
            it.activity.trim().equals(actTrim, ignoreCase = true)
        }
    }

    fun findFormActivityRow(activity: String, item: String): Int =
        findFormActivityEntry(activity, item)?.sheetRow ?: 0

    fun activeScheduleRulesAt(nowMillis: Long = System.currentTimeMillis()): List<TicketScheduleRule> =
        ticketScheduleRules.filter { TicketScheduleHelper.isRuleActiveAt(it, nowMillis) }

    fun upcomingOrOtherEnabledRulesAt(nowMillis: Long = System.currentTimeMillis()): List<TicketScheduleRule> =
        ticketScheduleRules.filter { it.isEnabled && !TicketScheduleHelper.isRuleActiveAt(it, nowMillis) }

    fun strictFilteredTicketBookingsAt(nowMillis: Long = System.currentTimeMillis()): List<BookingItem> {
        val activeRules = activeScheduleRulesAt(nowMillis)
        if (activeRules.isEmpty()) return emptyList()
        val q = ticketSearchQuery.trim().lowercase()
        val qDigits = q.filter { it.isDigit() }
        val matchingData2Records = if (q.isNotEmpty()) {
            ticketPickups.filter { p ->
                val pCode = p.code.trim().lowercase()
                pCode.isNotBlank() && pCode != "-" && (pCode.contains(q) || q.contains(pCode))
            }
        } else emptyList()

        return bookings.filter { b ->
            val matchesAnyRule = activeRules.any { rule -> TicketScheduleHelper.matchesBooking(rule, b) }
            val bPhoneDigits = b.phone.filter { it.isDigit() }.let { d ->
                if (d.length == 9 && !d.startsWith("0")) "0$d" else d
            }
            val matchesViaData2 = matchingData2Records.any { p ->
                val pName = p.name.trim().replace(Regex("\\s+"), " ").lowercase()
                val bName = b.name.trim().replace(Regex("\\s+"), " ").lowercase()
                val pPhoneDigits = p.phone.trimStart('\'').filter { it.isDigit() }.let { d ->
                    if (d.length == 9 && !d.startsWith("0")) "0$d" else d
                }
                (pName.isNotBlank() && pName != "-" && pName == bName) ||
                    (pPhoneDigits.length >= 6 && pPhoneDigits == bPhoneDigits)
            }
            val matchSearch = q.isEmpty() ||
                b.name.lowercase().contains(q) ||
                b.colCCardNumber.lowercase().contains(q) ||
                b.idCode.lowercase().contains(q) ||
                b.phone.lowercase().contains(q) ||
                (qDigits.isNotEmpty() && bPhoneDigits.contains(qDigits)) ||
                matchesViaData2
            matchesAnyRule && matchSearch
        }
    }

    val strictFilteredTicketBookings: List<BookingItem>
        get() = strictFilteredTicketBookingsAt(System.currentTimeMillis())
}

class CrmViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CrmRepository()
    private var autoPollJob: Job? = null

    private val _uiState = MutableStateFlow(
        CrmUiState(
            notificationsEnabled = NotificationPrefs.isNotificationsEnabled(application),
            hasNotificationPermission = ChatNotificationHelper.hasNotificationPermission(application),
            lastCheckedTimeText = formatCheckedTime(NotificationPrefs.getLastCheckedTimeMs(application)),
            lineSendMode = LineSendPrefs.getSendMode(application),
            lineChannelToken = LineSendPrefs.getChannelAccessToken(application),
            lineOaBotId = LineSendPrefs.getLineOaBotId(application),
            autoSendNewRecords = LineSendPrefs.isAutoSendNewEnabled(application),
            showAutoSendButton = LineSendPrefs.isShowAutoSendButtonEnabled(application),
            ticketDateFilter = TicketPickupPrefs.getDateFilter(application),
            ticketTimeFilter = TicketPickupPrefs.getTimeFilter(application),
            ticketActivityFilter = TicketPickupPrefs.getActivityFilter(application),
            ticketItemFilter = TicketPickupPrefs.getItemFilter(application),
            ticketStrictRequireAll = TicketPickupPrefs.isStrictRequireAll(application),
            data2WebAppUrl = TicketPickupPrefs.getData2WebAppUrl(application),
            ticketScheduleRules = TicketPickupPrefs.getScheduleRules(application),
            isDarkMode = TicketPickupPrefs.isDarkMode(application)
        )
    )
    val uiState: StateFlow<CrmUiState> = _uiState.asStateFlow()

    init {
        val app = getApplication<Application>()
        ChatNotificationHelper.ensureChannel(app)
        if (_uiState.value.notificationsEnabled || (_uiState.value.showAutoSendButton && _uiState.value.autoSendNewRecords)) {
            ChatSyncScheduler.schedulePeriodicCheck(app)
            startForegroundAutoPoll()
        }
        refreshAll(silent = false)
    }

    fun refreshPermissionStatus() {
        val app = getApplication<Application>()
        val granted = ChatNotificationHelper.hasNotificationPermission(app)
        _uiState.update { it.copy(hasNotificationPermission = granted) }
        if (granted && (_uiState.value.notificationsEnabled || (_uiState.value.showAutoSendButton && _uiState.value.autoSendNewRecords))) {
            ChatSyncScheduler.schedulePeriodicCheck(app)
            startForegroundAutoPoll()
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        val app = getApplication<Application>()
        NotificationPrefs.setNotificationsEnabled(app, enabled)
        _uiState.update {
            it.copy(
                notificationsEnabled = enabled,
                hasNotificationPermission = ChatNotificationHelper.hasNotificationPermission(app)
            )
        }
        syncBackgroundScheduler(app)
    }

    fun updateLineSendConfig(
        lineOaBotId: String,
        showAutoSendButton: Boolean,
        mode: LineSendMode,
        channelToken: String,
        autoSendNew: Boolean
    ) {
        val app = getApplication<Application>()
        val normalizedBotId = LineSendPrefs.setLineOaBotId(app, lineOaBotId)
        val trimmedToken = channelToken.trim()
        LineSendPrefs.setShowAutoSendButtonEnabled(app, showAutoSendButton)
        LineSendPrefs.setSendMode(app, mode)
        LineSendPrefs.setChannelAccessToken(app, trimmedToken)
        LineSendPrefs.setAutoSendNewEnabled(app, autoSendNew)

        _uiState.update {
            it.copy(
                lineOaBotId = normalizedBotId,
                showAutoSendButton = showAutoSendButton,
                lineSendMode = mode,
                lineChannelToken = trimmedToken,
                autoSendNewRecords = autoSendNew
            )
        }
        syncBackgroundScheduler(app)
    }

    private fun syncBackgroundScheduler(app: Application) {
        if (_uiState.value.notificationsEnabled || (_uiState.value.showAutoSendButton && _uiState.value.autoSendNewRecords)) {
            ChatSyncScheduler.schedulePeriodicCheck(app)
            startForegroundAutoPoll()
        } else {
            ChatSyncScheduler.cancelPeriodicCheck(app)
            autoPollJob?.cancel()
        }
    }

    private fun startForegroundAutoPoll() {
        if (autoPollJob?.isActive == true) return
        autoPollJob = viewModelScope.launch {
            while (isActive) {
                delay(60_000L)
                val s = _uiState.value
                if ((s.notificationsEnabled || (s.showAutoSendButton && s.autoSendNewRecords)) && !s.isLoading && !s.isBulkMarkingSent) {
                    refreshAll(silent = true)
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun refreshAll(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }
            try {
                val crmDeferred = async { repository.fetchCrmChats() }
                val bookingsDeferred = async { repository.fetchBookings() }
                val summaryDeferred = async { repository.fetchSummaryStats() }
                val ticketPickupsDeferred = async { repository.fetchTicketPickupsFromData2() }
                val formActivitiesDeferred = async { repository.fetchFormActivities() }

                val crmResult = crmDeferred.await()
                val bookings = bookingsDeferred.await()
                val summary = summaryDeferred.await()
                val ticketPickups = ticketPickupsDeferred.await()
                val formActivities = formActivitiesDeferred.await()

                val app = getApplication<Application>()
                val nowMs = System.currentTimeMillis()
                NotificationPrefs.setLastCheckedTimeMs(app, nowMs)

                val allRecords = crmResult.customers.flatMap { it.allRecords }
                val currentMaxRow = allRecords.maxOfOrNull { it.sheetRow } ?: 0
                val lastSeenMaxRow = NotificationPrefs.getLastSeenMaxRow(app)

                var detectedNewCount = 0
                var autoSentCount = 0
                val updatedCompleted = crmResult.completedRecords.toMutableMap()
                val updatedVisible = crmResult.visibleRecords.toMutableMap()
                val updatedCancelled = crmResult.cancelledRecords.toMutableMap()

                if (lastSeenMaxRow == 0) {
                    if (currentMaxRow > 0) {
                        NotificationPrefs.setLastSeenMaxRow(app, currentMaxRow)
                    }
                } else if (currentMaxRow > lastSeenMaxRow) {
                    val newPending = allRecords
                        .filter { it.sheetRow > lastSeenMaxRow && !it.isSentStatus && !it.isCancelledStatus }
                        .sortedByDescending { it.sheetRow }
                    NotificationPrefs.setLastSeenMaxRow(app, currentMaxRow)
                    detectedNewCount = newPending.size

                    if (newPending.isNotEmpty()) {
                        val stateSnapshot = _uiState.value
                        if (stateSnapshot.showAutoSendButton && stateSnapshot.autoSendNewRecords && stateSnapshot.isLineAutoSendReady) {
                            for (rec in newPending) {
                                val res = performSend(rec, stateSnapshot.lineSendMode, stateSnapshot.lineChannelToken)
                                if (res is SendLineResult.Success) {
                                    autoSentCount++
                                    updatedCompleted[rec.recordId] = true
                                    updatedVisible[rec.recordId] = false
                                }
                            }
                        }

                        if (stateSnapshot.notificationsEnabled) {
                            ChatNotificationHelper.showNewChatsNotification(
                                context = app,
                                newRecords = newPending,
                                autoSentCount = autoSentCount
                            )
                        }
                    }
                }

                val activeSendingIds = _uiState.value.sendingRecordIds
                if (activeSendingIds.isNotEmpty()) {
                    for (id in activeSendingIds) {
                        if (_uiState.value.completedRecords[id] == true) {
                            updatedCompleted[id] = true
                            updatedVisible[id] = false
                        }
                    }
                }

                _uiState.update { current ->
                    val currentSelectedStillExists = current.selectedCustomerId != null &&
                        crmResult.customers.any { it.userId == current.selectedCustomerId }
                    val bannerMsg = when {
                        autoSentCount > 0 -> "พบข้อมูลใหม่ $detectedNewCount รายการ • ส่ง LINE OA อัตโนมัติแล้ว $autoSentCount รายการ"
                        detectedNewCount > 0 -> "พบข้อมูลแชตใหม่ $detectedNewCount รายการ"
                        else -> current.newDataBannerMessage
                    }
                    current.copy(
                        isLoading = false,
                        errorMessage = null,
                        customers = crmResult.customers,
                        completedRecords = updatedCompleted,
                        cancelledRecords = updatedCancelled,
                        cancelledFormRecords = crmResult.cancelledFormRecords,
                        visibleRecords = updatedVisible,
                        bookings = bookings,
                        summaryStats = summary,
                        ticketPickups = ticketPickups,
                        formActivities = formActivities,
                        selectedCustomerId = if (currentSelectedStillExists) current.selectedCustomerId else null,
                        lastCheckedTimeText = formatCheckedTime(nowMs),
                        newDataBannerMessage = bannerMsg
                    )
                }
            } catch (_: Exception) {
                if (!silent) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "ไม่สามารถโหลดข้อมูลล่าสุดได้ กรุณาตรวจสอบอินเทอร์เน็ตแล้วลองใหม่"
                        )
                    }
                }
            }
        }
    }

    fun autoSendRecord(
        record: ChatRecord,
        onNeedsConfig: () -> Unit,
        onFeedback: (String) -> Unit
    ) {
        val state = _uiState.value
        if (!state.isLineAutoSendReady) {
            onNeedsConfig()
            onFeedback("กรุณาใส่ LINE Channel Access Token ก่อนส่งข้อความอัตโนมัติ")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sendingRecordIds = it.sendingRecordIds + record.recordId) }
            val result = performSend(record, state.lineSendMode, state.lineChannelToken)
            _uiState.update { it.copy(sendingRecordIds = it.sendingRecordIds - record.recordId) }

            when (result) {
                is SendLineResult.Success -> {
                    _uiState.update { s ->
                        s.copy(
                            completedRecords = s.completedRecords + (record.recordId to true),
                            visibleRecords = s.visibleRecords + (record.recordId to false)
                        )
                    }
                    onFeedback("ส่งข้อความยืนยันเข้า LINE OA ของ ${record.inputName} สำเร็จแล้ว")
                }
                is SendLineResult.MissingToken -> {
                    onNeedsConfig()
                    onFeedback("กรุณาใส่ LINE Channel Access Token ก่อนส่งอัตโนมัติ")
                }
                is SendLineResult.Error -> {
                    onFeedback(result.message)
                }
            }
        }
    }

    fun autoSendAllPendingForCustomer(
        customer: CustomerChatGroup,
        onNeedsConfig: () -> Unit,
        onFeedback: (String) -> Unit
    ) {
        val state = _uiState.value
        if (!state.isLineAutoSendReady) {
            onNeedsConfig()
            onFeedback("กรุณาใส่ LINE Channel Access Token ก่อนส่งข้อความอัตโนมัติ")
            return
        }

        val pending = customer.allRecords.filter { state.isRecordPending(it) }
        if (pending.isEmpty()) {
            onFeedback("รายการของ ${customer.displayName} ส่งครบทั้งหมดแล้ว")
            return
        }

        viewModelScope.launch {
            val ids = pending.map { it.recordId }.toSet()
            _uiState.update { it.copy(sendingRecordIds = it.sendingRecordIds + ids) }

            var successCount = 0
            var lastError: String? = null
            for (rec in pending) {
                val res = performSend(rec, state.lineSendMode, state.lineChannelToken)
                _uiState.update { it.copy(sendingRecordIds = it.sendingRecordIds - rec.recordId) }
                when (res) {
                    is SendLineResult.Success -> {
                        successCount++
                        _uiState.update { s ->
                            s.copy(
                                completedRecords = s.completedRecords + (rec.recordId to true),
                                visibleRecords = s.visibleRecords + (rec.recordId to false)
                            )
                        }
                    }
                    is SendLineResult.MissingToken -> {
                        _uiState.update { it.copy(sendingRecordIds = it.sendingRecordIds - ids) }
                        onNeedsConfig()
                        return@launch
                    }
                    is SendLineResult.Error -> {
                        lastError = res.message
                    }
                }
            }

            val summaryMsg = if (lastError != null && successCount < pending.size) {
                "ส่งสำเร็จ $successCount/${pending.size} รายการ ($lastError)"
            } else {
                "ส่งข้อความเข้า LINE OA ให้ ${customer.displayName} สำเร็จทั้งหมด $successCount รายการ"
            }
            onFeedback(summaryMsg)
        }
    }

    private suspend fun performSend(
        record: ChatRecord,
        mode: LineSendMode,
        token: String
    ): SendLineResult {
        return when (mode) {
            LineSendMode.DIRECT_API -> repository.sendLineMessageDirect(token, record)
            LineSendMode.APPS_SCRIPT -> repository.sendLineMessageViaAppsScript(record)
        }
    }

    fun dismissNewDataBanner() {
        _uiState.update { it.copy(newDataBannerMessage = null) }
    }

    fun sendTestNotification(): Boolean {
        val app = getApplication<Application>()
        if (!ChatNotificationHelper.hasNotificationPermission(app)) {
            return false
        }
        val latestRecord = _uiState.value.customers.firstOrNull()?.allRecords?.firstOrNull()
        ChatNotificationHelper.showTestNotification(app, latestRecord)
        return true
    }

    fun openCustomerFromNotification(customerId: String?) {
        if (!customerId.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    activeTab = AppTab.CHATS,
                    selectedCustomerId = customerId,
                    newDataBannerMessage = null
                )
            }
        }
    }

    fun selectCustomer(userId: String?) {
        _uiState.update { it.copy(selectedCustomerId = userId) }
    }

    fun updateChatSearch(query: String) {
        _uiState.update { it.copy(chatSearchQuery = query) }
    }

    fun updateChatFilter(filter: ChatFilter) {
        _uiState.update { it.copy(chatFilter = filter) }
    }

    fun toggleRecordVisibility(recordId: String) {
        _uiState.update { state ->
            val currentVisible = state.visibleRecords[recordId] != false
            state.copy(
                visibleRecords = state.visibleRecords + (recordId to !currentVisible)
            )
        }
    }

    fun markRecordAsSent(record: ChatRecord) {
        _uiState.update { state ->
            state.copy(
                completedRecords = state.completedRecords + (record.recordId to true),
                visibleRecords = state.visibleRecords + (record.recordId to false)
            )
        }
        viewModelScope.launch {
            repository.updateSentStatus(record)
        }
    }

    fun cancelSentChat(
        record: ChatRecord,
        onFeedback: (String) -> Unit
    ) {
        if (record.recordId in _uiState.value.cancellingRecordIds) return
        val data1Row = _uiState.value.findMatchingActiveBookingInData1(record)?.sheetRow ?: 0
        viewModelScope.launch {
            _uiState.update { it.copy(cancellingRecordIds = it.cancellingRecordIds + record.recordId) }
            val result = repository.cancelSentChat(
                record = record,
                data1Row = data1Row
            )
            when (result) {
                is CancelChatResult.Success -> {
                    val updatedRecord = record.copy(sentStatus = "ยกเลิกแล้ว")
                    _uiState.update { s ->
                        val updatedCustomers = s.customers.mapNotNull { group ->
                            if (group.userId == record.userId) {
                                val remaining = group.allRecords.filterNot { it.recordId == record.recordId }
                                if (remaining.isEmpty()) null else group.copy(allRecords = remaining)
                            } else group
                        }
                        val nextSelectedId = if (
                            s.selectedCustomerId == record.userId &&
                            updatedCustomers.none { it.userId == record.userId }
                        ) null else s.selectedCustomerId

                        val existingCancelled = s.cancelledFormRecords.filterNot { it.recordId == record.recordId }
                        val nextCancelledList = (listOf(updatedRecord) + existingCancelled)
                            .sortedByDescending { it.sheetRow }

                        s.copy(
                            cancellingRecordIds = s.cancellingRecordIds - record.recordId,
                            cancelledRecords = s.cancelledRecords + (record.recordId to true),
                            cancelledFormRecords = nextCancelledList,
                            syncedCancelledRecordIds = if (result.data1Updated) {
                                s.syncedCancelledRecordIds + record.recordId
                            } else s.syncedCancelledRecordIds,
                            completedRecords = s.completedRecords - record.recordId,
                            visibleRecords = s.visibleRecords - record.recordId,
                            customers = updatedCustomers,
                            selectedCustomerId = nextSelectedId
                        )
                    }
                    val detail = if (result.data1Updated) {
                        "ยกเลิก ${record.inputName} และปรับข้อมูลใน data1 (H=0, J=ยกเลิกการจอง, M=1) แล้ว 🚫"
                    } else {
                        "ปรับสถานะ ${record.inputName} เป็น \"ยกเลิกแล้ว\" แล้ว (ไม่พบแถวค้างใน data1) 🚫"
                    }
                    onFeedback(detail)
                    if (result.data1Updated) {
                        refreshAll(silent = true)
                    }
                }
                is CancelChatResult.Error -> {
                    _uiState.update { it.copy(cancellingRecordIds = it.cancellingRecordIds - record.recordId) }
                    onFeedback(result.message)
                }
            }
        }
    }

    fun syncAllCancelledToData1(onFeedback: (String) -> Unit) {
        val state = _uiState.value
        if (state.isBatchCancellingData1) return
        val targets = state.pendingData1CancelRecords
        if (targets.isEmpty()) {
            val msg = if (state.cancelledFormRecords.isNotEmpty()) {
                "รายการยกเลิกทั้ง ${state.cancelledFormRecords.size} รายการถูกปรับใน data1 แล้ว ✨"
            } else {
                "ไม่พบรายการ \"ยกเลิกแล้ว\" ใน FormData คอลัมน์ J"
            }
            onFeedback(msg)
            return
        }

        val ids = targets.map { it.recordId }.toSet()
        _uiState.update {
            it.copy(
                isBatchCancellingData1 = true,
                cancelRemainingCount = targets.size,
                cancellingRecordIds = it.cancellingRecordIds + ids
            )
        }
        onFeedback("กำลังปรับข้อมูลยกเลิกใน data1 (${targets.size} รายการ)...")

        viewModelScope.launch {
            var remaining = targets.size
            var data1UpdatedCount = 0
            var lastError: String? = null

            for (record in targets) {
                val data1Row = _uiState.value.findMatchingActiveBookingInData1(record)?.sheetRow ?: 0
                val result = repository.cancelSentChat(
                    record = record,
                    data1Row = data1Row
                )
                remaining--
                when (result) {
                    is CancelChatResult.Success -> {
                        if (result.data1Updated) {
                            data1UpdatedCount++
                        }
                        _uiState.update { s ->
                            s.copy(
                                cancellingRecordIds = s.cancellingRecordIds - record.recordId,
                                cancelRemainingCount = remaining,
                                syncedCancelledRecordIds = if (result.data1Updated) {
                                    s.syncedCancelledRecordIds + record.recordId
                                } else s.syncedCancelledRecordIds
                            )
                        }
                    }
                    is CancelChatResult.Error -> {
                        lastError = result.message
                        _uiState.update { s ->
                            s.copy(
                                cancellingRecordIds = s.cancellingRecordIds - record.recordId,
                                cancelRemainingCount = remaining
                            )
                        }
                    }
                }
            }

            _uiState.update {
                it.copy(
                    isBatchCancellingData1 = false,
                    cancelRemainingCount = 0
                )
            }

            val finalMsg = when {
                data1UpdatedCount > 0 && lastError == null ->
                    "ปรับข้อมูลยกเลิกใน data1 สำเร็จ $data1UpdatedCount/${targets.size} รายการ ✅"
                data1UpdatedCount > 0 && lastError != null ->
                    "ปรับสำเร็จ $data1UpdatedCount/${targets.size} รายการ ($lastError)"
                lastError != null ->
                    lastError
                else ->
                    "เชื่อมต่อสำเร็จ แต่ไม่พบแถวค้างที่ตรงกันใน data1 (ตรวจสอบชื่อ/กิจกรรมในชีต data1)"
            }
            onFeedback(finalMsg)
            if (data1UpdatedCount > 0) {
                refreshAll(silent = true)
            }
        }
    }

    fun markAllPendingAsSent(
        records: List<ChatRecord>,
        onFeedback: (String) -> Unit
    ) {
        if (records.isEmpty() || _uiState.value.isBulkMarkingSent) return
        val ids = records.map { it.recordId }.toSet()

        _uiState.update { state ->
            state.copy(
                completedRecords = state.completedRecords + records.associate { it.recordId to true },
                visibleRecords = state.visibleRecords + records.associate { it.recordId to false },
                sendingRecordIds = state.sendingRecordIds + ids,
                isBulkMarkingSent = true,
                bulkRemainingCount = records.size
            )
        }

        onFeedback("กำลังส่งข้อมูล (${records.size} รายการ)...")

        viewModelScope.launch {
            var remaining = records.size
            var successCount = 0
            for (record in records) {
                val ok = repository.updateSentStatus(record)
                if (ok) successCount++
                remaining--
                _uiState.update { state ->
                    state.copy(
                        sendingRecordIds = state.sendingRecordIds - record.recordId,
                        bulkRemainingCount = remaining
                    )
                }
            }
            _uiState.update { it.copy(isBulkMarkingSent = false, bulkRemainingCount = 0) }
            val msg = if (successCount == records.size) {
                "ส่งข้อมูลครบทั้ง $successCount รายการแล้ว ✅"
            } else {
                "คัดลอก ${records.size} ข้อความแล้ว • ส่ง Google Sheet สำเร็จ $successCount/${records.size} รายการ"
            }
            onFeedback(msg)
        }
    }

    fun updateBookingSearch(query: String) {
        _uiState.update { it.copy(bookingSearchQuery = query) }
    }

    fun updateBookingActivityFilter(activity: String) {
        _uiState.update { state ->
            val validItems = state.bookings
                .filterNot(state::isBookingPickedUp)
                .filter { activity == "all" || it.activity == activity }
                .map { it.item }
                .filter { it.isNotBlank() && it != "-" }
                .distinct()
            val nextItem = if (state.filterItem == "all" || state.filterItem in validItems) {
                state.filterItem
            } else {
                "all"
            }
            state.copy(filterActivity = activity, filterItem = nextItem)
        }
    }

    fun updateBookingItemFilter(item: String) {
        _uiState.update { it.copy(filterItem = item) }
    }

    fun updateSummarySearch(query: String) {
        _uiState.update { it.copy(summarySearchQuery = query) }
    }

    fun updateTicketSearch(query: String) {
        _uiState.update { it.copy(ticketSearchQuery = query) }
    }

    fun updateData2WebAppUrl(url: String) {
        val app = getApplication<Application>()
        TicketPickupPrefs.setData2WebAppUrl(app, url)
        _uiState.update { it.copy(data2WebAppUrl = TicketPickupPrefs.getData2WebAppUrl(app)) }
    }

    fun toggleDarkMode() {
        val app = getApplication<Application>()
        val next = !_uiState.value.isDarkMode
        TicketPickupPrefs.setDarkMode(app, next)
        _uiState.update { it.copy(isDarkMode = next) }
    }

    fun updateTicketDateFilter(date: String) {
        val app = getApplication<Application>()
        TicketPickupPrefs.setDateFilter(app, date)
        _uiState.update { state ->
            val nextTimes = state.bookings
                .filter { date == "all" || it.date == date }
                .map { it.departure }
                .distinct()
            val validTime = if (state.ticketTimeFilter == "all" || state.ticketTimeFilter in nextTimes) {
                state.ticketTimeFilter
            } else {
                "all".also { TicketPickupPrefs.setTimeFilter(app, it) }
            }
            state.copy(ticketDateFilter = date, ticketTimeFilter = validTime)
        }
    }

    fun updateTicketTimeFilter(time: String) {
        val app = getApplication<Application>()
        TicketPickupPrefs.setTimeFilter(app, time)
        _uiState.update { it.copy(ticketTimeFilter = time) }
    }

    fun updateTicketActivityFilter(activity: String) {
        val app = getApplication<Application>()
        TicketPickupPrefs.setActivityFilter(app, activity)
        _uiState.update { state ->
            val validItems = state.bookings
                .filter { activity == "all" || it.activity == activity }
                .map { it.item }
                .distinct()
            val validItem = if (state.ticketItemFilter == "all" || state.ticketItemFilter in validItems) {
                state.ticketItemFilter
            } else {
                "all".also { TicketPickupPrefs.setItemFilter(app, it) }
            }
            state.copy(ticketActivityFilter = activity, ticketItemFilter = validItem)
        }
    }

    fun updateTicketItemFilter(item: String) {
        val app = getApplication<Application>()
        TicketPickupPrefs.setItemFilter(app, item)
        _uiState.update { it.copy(ticketItemFilter = item) }
    }

    fun setTicketStrictRequireAll(strict: Boolean) {
        val app = getApplication<Application>()
        TicketPickupPrefs.setStrictRequireAll(app, strict)
        _uiState.update { it.copy(ticketStrictRequireAll = strict) }
    }

    fun clearTicketFilters() {
        val app = getApplication<Application>()
        TicketPickupPrefs.setDateFilter(app, "all")
        TicketPickupPrefs.setTimeFilter(app, "all")
        TicketPickupPrefs.setActivityFilter(app, "all")
        TicketPickupPrefs.setItemFilter(app, "all")
        _uiState.update {
            it.copy(
                ticketDateFilter = "all",
                ticketTimeFilter = "all",
                ticketActivityFilter = "all",
                ticketItemFilter = "all"
            )
        }
    }

    fun saveScheduleRule(rule: TicketScheduleRule) {
        val app = getApplication<Application>()
        _uiState.update { state ->
            val exists = state.ticketScheduleRules.any { it.id == rule.id }
            val nextRules = if (exists) {
                state.ticketScheduleRules.map { if (it.id == rule.id) rule else it }
            } else {
                state.ticketScheduleRules + rule
            }
            TicketPickupPrefs.saveScheduleRules(app, nextRules)
            state.copy(ticketScheduleRules = nextRules)
        }
        if (rule.formActivityRow >= 2) {
            val timeRangeText = "${rule.displayStartTime}-${rule.displayEndTime}"
            viewModelScope.launch {
                repository.updateFormActivityDateTime(
                    row = rule.formActivityRow,
                    date = rule.date,
                    time = timeRangeText,
                    webAppUrl = _uiState.value.data2WebAppUrl
                )
            }
        }
    }

    fun toggleScheduleRule(ruleId: String, enabled: Boolean) {
        val app = getApplication<Application>()
        _uiState.update { state ->
            val nextRules = state.ticketScheduleRules.map {
                if (it.id == ruleId) it.copy(isEnabled = enabled) else it
            }
            TicketPickupPrefs.saveScheduleRules(app, nextRules)
            state.copy(ticketScheduleRules = nextRules)
        }
    }

    fun deleteScheduleRule(ruleId: String) {
        val app = getApplication<Application>()
        _uiState.update { state ->
            val nextRules = state.ticketScheduleRules.filterNot { it.id == ruleId }
            TicketPickupPrefs.saveScheduleRules(app, nextRules)
            state.copy(ticketScheduleRules = nextRules)
        }
    }

    fun findBookingByScannedOrTypedCode(rawInput: String): BookingItem? {
        val cleaned = rawInput.trim()
        if (cleaned.isBlank()) return null
        val lower = cleaned.lowercase()
        val digitsOnly = cleaned.filter { it.isDigit() }
        val state = _uiState.value

        fun normPhone(p: String): String {
            val d = p.filter { it.isDigit() }
            return if (d.isNotEmpty() && !d.startsWith("0")) "0$d" else d
        }

        // First check if code exists in DATA2 reference sheet to get matched name/phone
        val data2Match = state.ticketPickups.firstOrNull { p ->
            val pCode = p.code.trim().lowercase()
            val pPhone = normPhone(p.phone)
            val inputPhone = normPhone(cleaned)
            (pCode.isNotBlank() && pCode != "-" && (pCode == lower || lower.contains(pCode))) ||
                (digitsOnly.length >= 6 && pPhone == inputPhone)
        }

        fun matches(b: BookingItem): Boolean {
            val bColC = b.colCCardNumber.trim().lowercase()
            val bId = b.idCode.trim().lowercase()
            val bPhone = normPhone(b.phone)
            val inputPhone = normPhone(cleaned)

            val directMatch = (bColC.isNotBlank() && bColC != "-" && (bColC == lower || lower.contains(bColC))) ||
                (bId.isNotBlank() && bId != "-" && (bId == lower || lower.contains(bId))) ||
                (digitsOnly.length >= 6 && bPhone == inputPhone) ||
                b.name.trim().lowercase() == lower

            val viaData2Match = if (data2Match != null) {
                val dName = data2Match.name.trim().lowercase()
                val dPhone = normPhone(data2Match.phone)
                (dName.isNotBlank() && dName != "-" && b.name.trim().lowercase() == dName) ||
                    (dPhone.length >= 6 && bPhone == dPhone)
            } else false

            return directMatch || viaData2Match
        }

        return state.strictFilteredTicketBookings.firstOrNull { matches(it) }
            ?: state.bookings.firstOrNull { matches(it) }
    }

    private fun normalizePersonName(name: String): String =
        name.trim().replace(Regex("\\s+"), " ").lowercase()

    private fun normalizePhoneDigits(phone: String): String {
        val d = phone.trimStart('\'').filter { it.isDigit() }
        return if (d.length == 9 && !d.startsWith("0")) "0$d" else d
    }

    fun findReferenceCardInData2(booking: BookingItem): String? {
        val state = _uiState.value
        val bName = normalizePersonName(booking.name)
        val bPhoneDigits = normalizePhoneDigits(booking.phone)
        val matched = state.ticketPickups.firstOrNull { pickup ->
            val pName = normalizePersonName(pickup.name)
            val pPhoneDigits = normalizePhoneDigits(pickup.phone)
            val nameMatch = bName.isNotBlank() && bName != "-" && pName == bName
            val phoneMatch = bPhoneDigits.length >= 6 && pPhoneDigits == bPhoneDigits
            (nameMatch || phoneMatch) && pickup.code.isNotBlank() && pickup.code != "-"
        }
        return matched?.code
    }

    fun findBookingForData2Pickup(pickup: TicketPickupRecord): BookingItem? {
        val state = _uiState.value
        val pName = normalizePersonName(pickup.name)
        val pPhone = normalizePhoneDigits(pickup.phone)
        if ((pName.isBlank() || pName == "-") && pPhone.length < 6) return null

        fun matches(b: BookingItem): Boolean {
            val bName = normalizePersonName(b.name)
            val bPhone = normalizePhoneDigits(b.phone)
            val nameMatch = pName.isNotBlank() && pName != "-" && bName == pName
            val phoneMatch = pPhone.length >= 6 && bPhone == pPhone
            return nameMatch || phoneMatch
        }

        val strictMatches = state.strictFilteredTicketBookings.filter { matches(it) }
        if (strictMatches.isNotEmpty()) {
            return strictMatches.firstOrNull { !isBookingAlreadyPickedUp(it) } ?: strictMatches.first()
        }
        val allMatches = state.bookings.filter { matches(it) }
        return allMatches.firstOrNull { !isBookingAlreadyPickedUp(it) } ?: allMatches.firstOrNull()
    }

    fun isBookingAlreadyPickedUp(booking: BookingItem): Boolean =
        _uiState.value.isBookingPickedUp(booking)

    fun confirmPickupWithExistingCard(
        booking: BookingItem,
        cardNumber: String,
        onFeedback: (String) -> Unit
    ) {
        val trimmedCard = cardNumber.trim()
        val nowTime = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
        val record = TicketPickupRecord(
            sheetRow = 0,
            key = TicketPickupPrefs.generateRandomKey8(),
            code = trimmedCard,
            name = booking.name,
            activity = booking.activity,
            item = booking.item,
            date = booking.date,
            time = booking.departure,
            phone = booking.phone,
            amount = booking.amount.coerceAtLeast(1),
            method = "เลขบัตรในระบบ",
            status = "รับตั๋วรถ",
            note = "รับตั๋วรถ",
            timestamp = nowTime
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingTicket = true) }
            val result = repository.submitTicketPickupToData2(
                record = record,
                saveToData2 = false,
                bookingRow = booking.sheetRow,
                webAppUrl = _uiState.value.data2WebAppUrl
            )
            when (result) {
                is TicketSubmitResult.Success -> {
                    _uiState.update { s ->
                        val updatedBookings = s.bookings.map { b ->
                            if (b.id == booking.id) {
                                b.copy(
                                    colCCardNumber = trimmedCard.ifBlank { b.colCCardNumber },
                                    colKStatus = "รับตั๋วรถ"
                                )
                            } else b
                        }
                        s.copy(
                            isSubmittingTicket = false,
                            bookings = updatedBookings,
                            pickedUpBookingIds = s.pickedUpBookingIds + booking.id
                        )
                    }
                    onFeedback("ยืนยันรับบัตรให้คุณ ${booking.name} (เลขบัตร $trimmedCard) แล้ว 🎫")
                }
                is TicketSubmitResult.Error -> {
                    _uiState.update { it.copy(isSubmittingTicket = false) }
                    onFeedback(result.message)
                }
            }
        }
    }

    fun saveCardToData2AndPickup(
        booking: BookingItem?,
        cardNumberInput: String,
        nameInput: String,
        phoneInput: String,
        method: TicketPickupMethod,
        onResult: (Boolean, String) -> Unit
    ) {
        val cardNum = cardNumberInput.trim()
        if (cardNum.isBlank()) {
            onResult(false, "กรุณาสแกน QR Code หรือพิมพ์เลขบัตรก่อนบันทึกค่ะ")
            return
        }
        val resolvedName = nameInput.trim().ifBlank { booking?.name ?: "-" }
        val phoneDigits = phoneInput.filter { it.isDigit() }.take(10)
        val resolvedPhone = phoneDigits.ifBlank {
            val fallbackDigits = booking?.phone.orEmpty().filter { it.isDigit() }.let { d ->
                if (d.length == 9 && !d.startsWith("0")) "0$d" else d
            }.take(10)
            fallbackDigits.ifBlank { "-" }
        }
        val state = _uiState.value
        val nowTime = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
        val generatedKey = TicketPickupPrefs.generateRandomKey8()

        val record = TicketPickupRecord(
            sheetRow = 0,
            key = generatedKey,
            code = cardNum,
            name = resolvedName,
            activity = booking?.activity ?: state.ticketActivityFilter.takeIf { it != "all" } ?: "-",
            item = booking?.item ?: state.ticketItemFilter.takeIf { it != "all" } ?: "-",
            date = booking?.date ?: state.ticketDateFilter.takeIf { it != "all" } ?: "-",
            time = booking?.departure ?: state.ticketTimeFilter.takeIf { it != "all" } ?: "-",
            phone = resolvedPhone,
            amount = booking?.amount?.coerceAtLeast(1) ?: 1,
            method = method.label,
            status = "รับตั๋วรถ",
            note = "รับตั๋วรถ",
            timestamp = nowTime
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingTicket = true) }
            val result = repository.submitTicketPickupToData2(
                record = record,
                saveToData2 = true,
                bookingRow = booking?.sheetRow ?: 0,
                webAppUrl = _uiState.value.data2WebAppUrl
            )
            when (result) {
                is TicketSubmitResult.Success -> {
                    _uiState.update { s ->
                        val updatedBookings = if (booking != null) {
                            s.bookings.map { b ->
                                if (b.id == booking.id) {
                                    b.copy(colCCardNumber = cardNum, colKStatus = "รับตั๋วรถ")
                                } else b
                            }
                        } else s.bookings
                        val updatedPickedIds = if (booking != null) {
                            s.pickedUpBookingIds + booking.id
                        } else s.pickedUpBookingIds

                        s.copy(
                            isSubmittingTicket = false,
                            bookings = updatedBookings,
                            pickedUpBookingIds = updatedPickedIds,
                            ticketPickups = listOf(record) + s.ticketPickups
                        )
                    }
                    onResult(true, "บันทึกเลขบัตร $cardNum • $resolvedName เรียบร้อยแล้ว 🎫")
                }
                is TicketSubmitResult.Error -> {
                    _uiState.update { it.copy(isSubmittingTicket = false) }
                    onResult(false, result.message)
                }
            }
        }
    }

    private fun formatCheckedTime(timeMs: Long): String {
        if (timeMs <= 0L) return "ยังไม่เคยตรวจสอบ"
        val fmt = SimpleDateFormat("HH:mm:ss น.", Locale.getDefault())
        return fmt.format(Date(timeMs))
    }
}
