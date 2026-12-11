package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.BookingItem
import com.example.model.TicketPickupMethod
import com.example.model.TicketPickupRecord
import com.example.model.TicketScheduleHelper
import com.example.model.TicketScheduleRule
import com.example.ui.components.QrScannerCard
import com.example.ui.components.SearchFieldBar
import com.example.ui.theme.AmberActivity
import com.example.ui.theme.AmberActivityBg
import com.example.ui.theme.KittyLavender
import com.example.ui.theme.KittyPink
import com.example.ui.theme.KittyPinkDark
import com.example.ui.theme.KittyPinkSoft
import com.example.ui.theme.LineGreen
import com.example.ui.theme.LineGreenContainer
import com.example.ui.theme.LineGreenDark
import com.example.ui.theme.RoseAlert
import com.example.util.TicketPickupPrefs
import com.example.viewmodel.CrmUiState
import kotlinx.coroutines.delay

@Composable
fun TicketPickupScreen(
    uiState: CrmUiState,
    onUpdateTicketSearch: (String) -> Unit,
    onFindBooking: (String) -> BookingItem?,
    onFindRefCardInData2: (BookingItem) -> String?,
    onFindBookingForData2Pickup: (TicketPickupRecord) -> BookingItem?,
    onIsBookingPickedUp: (BookingItem) -> Boolean,
    onConfirmExistingColCPickup: (BookingItem, String, (String) -> Unit) -> Unit,
    onSaveNewCardToData2: (
        booking: BookingItem?,
        cardNumberInput: String,
        nameInput: String,
        phoneInput: String,
        method: TicketPickupMethod,
        onResult: (Boolean, String) -> Unit
    ) -> Unit,
    onSaveScheduleRule: (TicketScheduleRule) -> Unit,
    onToggleScheduleRule: (String, Boolean) -> Unit,
    onDeleteScheduleRule: (String) -> Unit,
    onSaveData2WebAppUrl: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showData2History by remember { mutableStateOf(false) }
    var showPickedUpTab by remember { mutableStateOf(false) }
    var showScriptDialog by remember { mutableStateOf(false) }
    var showPasscodeDialog by remember { mutableStateOf(false) }
    var showConditionSettingsDialog by remember { mutableStateOf(false) }
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            currentTimeMillis = System.currentTimeMillis()
        }
    }

    // Camera QR scanner states
    var showTopScanner by remember { mutableStateOf(false) }
    var showListSearchScanner by remember { mutableStateOf(false) }
    var quickLookupInput by remember { mutableStateOf("") }

    // Per-booking Assign Card / Reissue Card dialog state
    var assignTargetBooking by remember { mutableStateOf<BookingItem?>(null) }
    var showAssignDialog by remember { mutableStateOf(false) }
    var showAssignScanner by remember { mutableStateOf(false) }
    var assignCardInput by remember { mutableStateOf("") }
    var assignNameInput by remember { mutableStateOf("") }
    var assignPhoneInput by remember { mutableStateOf("") }
    var assignIsReissue by remember { mutableStateOf(false) }
    var assignMethod by remember { mutableStateOf(TicketPickupMethod.MANUAL) }
    var assignErrorMessage by remember { mutableStateOf<String?>(null) }

    var pendingCameraAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingCameraAction?.invoke()
        } else {
            onShowMessage("กรุณาอนุญาตสิทธิ์กล้องเพื่อสแกน QR Code (หรือเลือกพิมพ์ตัวเลขเองได้ค่ะ)")
        }
        pendingCameraAction = null
    }

    fun requestCameraAndRun(action: () -> Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            action()
        } else {
            pendingCameraAction = action
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun openAssignCardModal(
        booking: BookingItem?,
        openCameraImmediately: Boolean,
        initialCode: String = "",
        initialName: String? = null,
        initialPhone: String? = null,
        isReissue: Boolean = false
    ) {
        assignTargetBooking = booking
        assignCardInput = initialCode
        assignNameInput = (initialName ?: booking?.name.orEmpty()).let { if (it == "-") "" else it }
        val rawPhone = initialPhone ?: booking?.phone.orEmpty()
        assignPhoneInput = rawPhone
            .trimStart('\'')
            .filter { it.isDigit() }
            .let { d -> if (d.length == 9 && !d.startsWith("0")) "0$d" else d }
            .take(10)
        assignIsReissue = isReissue
        assignErrorMessage = null
        assignMethod = if (openCameraImmediately) TicketPickupMethod.QR else TicketPickupMethod.MANUAL
        showAssignDialog = true
        if (openCameraImmediately) {
            requestCameraAndRun { showAssignScanner = true }
        } else {
            showAssignScanner = false
        }
    }

    if (showScriptDialog) {
        Data2ScriptSetupDialog(
            currentUrl = uiState.data2WebAppUrl,
            onSaveUrl = { newUrl ->
                onSaveData2WebAppUrl(newUrl)
                showScriptDialog = false
                onShowMessage("บันทึกลิงก์เชื่อมต่อแล้ว ✨")
            },
            onDismiss = { showScriptDialog = false },
            onCopied = { onShowMessage("คัดลอกโค้ดตั้งค่าแล้ว 📋") }
        )
    }

    if (showPasscodeDialog) {
        ConditionPasscodeDialog(
            onSuccess = {
                showPasscodeDialog = false
                showConditionSettingsDialog = true
            },
            onDismiss = { showPasscodeDialog = false }
        )
    }

    if (showConditionSettingsDialog) {
        TicketConditionSettingsDialog(
            uiState = uiState,
            currentTimeMillis = currentTimeMillis,
            onSaveRule = onSaveScheduleRule,
            onToggleRule = onToggleScheduleRule,
            onDeleteRule = onDeleteScheduleRule,
            onShowMessage = onShowMessage,
            onDismiss = { showConditionSettingsDialog = false }
        )
    }

    if (showAssignDialog) {
        AlertDialog(
            onDismissRequest = {
                showAssignScanner = false
                showAssignDialog = false
            },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.QrCodeScanner,
                    contentDescription = null,
                    tint = KittyPink
                )
            },
            title = {
                Text(
                    text = if (assignIsReissue) "🔄 ออกบัตรใหม่ (คัดลอกชื่อ-เบอร์โทร)" else "🎫 บันทึกเลขบัตร",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (assignIsReissue) {
                            "คัดลอกชื่อและเบอร์โทรให้แล้ว กรุณาสแกน QR Code หรือพิมพ์หมายเลขบัตรใหม่ค่ะ"
                        } else {
                            "กรุณาสแกน QR Code หรือพิมพ์เลขบัตร เพื่อบันทึกข้อมูลผู้รับบัตร"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = {
                            if (showAssignScanner) {
                                showAssignScanner = false
                            } else {
                                assignMethod = TicketPickupMethod.QR
                                requestCameraAndRun { showAssignScanner = true }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showAssignScanner) KittyLavender else KittyPink
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("assign_dialog_scan_qr_button")
                    ) {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (showAssignScanner) "ปิดกล้องสแกน" else "📷 สแกน QR Code")
                    }

                    AnimatedVisibility(visible = showAssignScanner) {
                        QrScannerCard(
                            onCodeScanned = { code ->
                                assignCardInput = code
                                assignMethod = TicketPickupMethod.QR
                                showAssignScanner = false
                                assignErrorMessage = null
                            },
                            onClose = { showAssignScanner = false }
                        )
                    }

                    OutlinedTextField(
                        value = assignCardInput,
                        onValueChange = {
                            assignCardInput = it
                            assignMethod = TicketPickupMethod.MANUAL
                            assignErrorMessage = null
                        },
                        label = { Text("เลขบัตร (QR / พิมพ์ตัวเลขเอง)") },
                        placeholder = { Text("กรอกเลขบัตรหรือสแกน QR") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assign_card_number_input")
                    )

                    OutlinedTextField(
                        value = assignNameInput,
                        onValueChange = {
                            assignNameInput = it
                            assignErrorMessage = null
                        },
                        label = { Text("ชื่อ-นามสกุล") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assign_card_name_input")
                    )

                    OutlinedTextField(
                        value = assignPhoneInput,
                        onValueChange = { input ->
                            assignPhoneInput = input.filter { it.isDigit() }.take(10)
                            assignErrorMessage = null
                        },
                        label = { Text("เบอร์โทร (สูงสุด 10 หลัก)") },
                        supportingText = { Text("${assignPhoneInput.length}/10 หลัก") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assign_card_phone_input")
                    )

                    assignErrorMessage?.let { errMsg ->
                        Surface(
                            color = RoseAlert.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, RoseAlert.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = RoseAlert,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = errMsg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RoseAlert,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showScriptDialog = true },
                                    border = BorderStroke(1.dp, RoseAlert),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseAlert),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ตั้งค่าการเชื่อมต่อ", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        assignErrorMessage = null
                        onSaveNewCardToData2(
                            assignTargetBooking,
                            assignCardInput,
                            assignNameInput,
                            assignPhoneInput,
                            assignMethod
                        ) { success, msg ->
                            if (success) {
                                showAssignScanner = false
                                showAssignDialog = false
                                onShowMessage(msg)
                            } else {
                                assignErrorMessage = msg
                            }
                        }
                    },
                    enabled = !uiState.isSubmittingTicket && assignCardInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = LineGreen),
                    modifier = Modifier.testTag("save_to_data2_confirm_button")
                ) {
                    if (uiState.isSubmittingTicket) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("กำลังบันทึก...")
                    } else {
                        Text("💾 บันทึก")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAssignScanner = false
                    showAssignDialog = false
                }) {
                    Text("ยกเลิก")
                }
            }
        )
    }

    val activeRules = uiState.activeScheduleRulesAt(currentTimeMillis)
    val upcomingRules = uiState.upcomingOrOtherEnabledRulesAt(currentTimeMillis)
    val nowHHmm = TicketScheduleHelper.currentHHmm(currentTimeMillis)
    val filteredList = uiState.strictFilteredTicketBookingsAt(currentTimeMillis)

    Column(modifier = modifier.fillMaxSize()) {
        // Pinned top bar: sub-mode switcher + top Condition button (kept above list so it never obscures rows)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = !showData2History,
                        onClick = { showData2History = false },
                        label = { Text("🎫 รับบัตรขึ้นรถ") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KittyPinkSoft,
                            selectedLabelColor = KittyPinkDark
                        ),
                        modifier = Modifier.testTag("ticket_subtab_pickup")
                    )
                    FilterChip(
                        selected = showData2History,
                        onClick = { showData2History = true },
                        label = { Text("🪪 เลขบัตรอ้างอิง (${uiState.ticketPickups.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LineGreenContainer,
                            selectedLabelColor = LineGreenDark
                        ),
                        modifier = Modifier.testTag("ticket_subtab_history")
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = { showScriptDialog = true },
                        modifier = Modifier.testTag("data2_script_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Code,
                            contentDescription = "ตั้งค่าการเชื่อมต่อ",
                            tint = KittyPinkDark
                        )
                    }
                }

                if (!showData2History) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (activeRules.isNotEmpty()) LineGreenDark else KittyPinkDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            when {
                                activeRules.isNotEmpty() -> {
                                    val firstRule = activeRules.first()
                                    val actText = if (firstRule.activity == "all") "ทุกกิจกรรม" else firstRule.activity
                                    val itemText = if (firstRule.item == "all") "ทุกรายการ" else firstRule.item
                                    val extra = if (activeRules.size > 1) " (+${activeRules.size - 1})" else ""
                                    Text(
                                        text = "🟢 $actText • $itemText$extra",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = LineGreenDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "⏰ ${firstRule.displayStartTime}-${firstRule.displayEndTime} • ตอนนี้ $nowHHmm น. • ${filteredList.size} รายการ (${filteredList.sumOf { it.amount }} ที่)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                upcomingRules.isNotEmpty() -> {
                                    val nextRule = upcomingRules.first()
                                    Text(
                                        text = "⏳ ตั้งล่วงหน้า ${upcomingRules.size} รายการ (ตอนนี้ $nowHHmm น.)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = AmberActivity,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "ถัดไป: ${if (nextRule.date == "all") "ทุกวัน" else nextRule.date} ${nextRule.displayStartTime}-${nextRule.displayEndTime}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                else -> {
                                    Text(
                                        text = "🐾 ยังไม่ได้ตั้งค่าเงื่อนไขแสดงผล",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = KittyPinkDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "กดปุ่ม 'เงื่อนไข' ด้านขวาเพื่อเลือกกิจกรรมและเวลา",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { showPasscodeDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KittyPink,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_ticket_condition_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "เงื่อนไข",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (showData2History) {
            val refQuery = quickLookupInput.trim().lowercase()
            val filteredPickups = if (refQuery.isBlank()) {
                uiState.ticketPickups
            } else {
                uiState.ticketPickups.filter { pickup ->
                    pickup.code.lowercase().contains(refQuery) ||
                        pickup.name.lowercase().contains(refQuery) ||
                        formatThaiPhone(pickup.phone).lowercase().contains(refQuery)
                }
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // Pinned Quick QR Scan / Search Card above the Reference Cards list
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, KittyPink.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🔍 ค้นหา / สแกน QR เลขบัตร",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = KittyPinkDark,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = {
                                        openAssignCardModal(
                                            booking = null,
                                            openCameraImmediately = false,
                                            initialCode = quickLookupInput
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, LineGreen),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LineGreenDark),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .height(36.dp)
                                        .testTag("quick_add_data2_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("เพิ่มเลขบัตร", style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            SearchFieldBar(
                                value = quickLookupInput,
                                onValueChange = { quickLookupInput = it },
                                placeholder = "ค้นหาเลขบัตร ชื่อ หรือเบอร์โทร...",
                                testTag = "quick_lookup_input",
                                onQrScanClick = {
                                    if (showTopScanner) {
                                        showTopScanner = false
                                    } else {
                                        requestCameraAndRun { showTopScanner = true }
                                    }
                                },
                                qrButtonTestTag = "top_quick_scan_button"
                            )

                            AnimatedVisibility(visible = showTopScanner) {
                                QrScannerCard(
                                    onCodeScanned = { code ->
                                        showTopScanner = false
                                        quickLookupInput = code
                                        onShowMessage("สแกนค้นหา '$code' แล้ว 🔍")
                                    },
                                    onClose = { showTopScanner = false }
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (filteredPickups.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "ไม่พบข้อมูลเลขบัตร 🪪",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (refQuery.isBlank()) {
                                            "ข้อมูลเลขบัตร ชื่อ และเบอร์โทรจะแสดงที่นี่ค่ะ"
                                        } else {
                                            "ไม่พบรายการที่ตรงกับ \"$quickLookupInput\""
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredPickups) { pickup ->
                            Data2ReferenceCard(
                                pickup = pickup,
                                onReissueCard = {
                                    val matchedBooking = onFindBookingForData2Pickup(pickup)
                                    openAssignCardModal(
                                        booking = matchedBooking,
                                        openCameraImmediately = false,
                                        initialCode = "",
                                        initialName = pickup.name,
                                        initialPhone = pickup.phone,
                                        isReissue = true
                                    )
                                }
                            )
                        }
                    }
                }
            }
        } else {
            val pendingBookings = filteredList.filter { !onIsBookingPickedUp(it) }
            val pickedUpBookings = filteredList.filter { onIsBookingPickedUp(it) }
            val displayedBookings = if (showPickedUpTab) pickedUpBookings else pendingBookings

            Column(modifier = Modifier.fillMaxSize()) {
                // 1. Pinned Search Bar with built-in QR Code scanner button + Status Tabs
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SearchFieldBar(
                            value = uiState.ticketSearchQuery,
                            onValueChange = onUpdateTicketSearch,
                            placeholder = "ค้นหาชื่อ เลขบัตร เบอร์โทร หรือสแกน QR...",
                            testTag = "ticket_list_search_input",
                            onQrScanClick = {
                                if (showListSearchScanner) {
                                    showListSearchScanner = false
                                } else {
                                    requestCameraAndRun { showListSearchScanner = true }
                                }
                            },
                            qrButtonTestTag = "ticket_list_scan_qr_button"
                        )

                        AnimatedVisibility(visible = showListSearchScanner) {
                            QrScannerCard(
                                onCodeScanned = { code ->
                                    showListSearchScanner = false
                                    onUpdateTicketSearch(code)
                                    onShowMessage("สแกนค้นหา '$code' แล้ว 🔍")
                                },
                                onClose = { showListSearchScanner = false }
                            )
                        }

                        if (activeRules.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = !showPickedUpTab,
                                    onClick = { showPickedUpTab = false },
                                    label = {
                                        Text(
                                            text = "⏳ ยังไม่รับบัตร (${pendingBookings.size})",
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = KittyPinkSoft,
                                        selectedLabelColor = KittyPinkDark
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("ticket_status_tab_pending")
                                )
                                FilterChip(
                                    selected = showPickedUpTab,
                                    onClick = { showPickedUpTab = true },
                                    label = {
                                        Text(
                                            text = "✅ รับบัตรแล้ว (${pickedUpBookings.size})",
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = LineGreenContainer,
                                        selectedLabelColor = LineGreenDark
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("ticket_status_tab_picked_up")
                                )
                            }
                        }
                    }
                }

                // 2. Passenger Cards List (scrolls independently under the fixed search header)
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (activeRules.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = KittyPinkSoft.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (upcomingRules.isNotEmpty()) {
                                            "⏳ ยังไม่อยู่ในช่วงเวลาที่กำหนดให้แสดงรายชื่อ"
                                        } else {
                                            "🔐 รอกำหนดเงื่อนไขการรับบัตร"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (upcomingRules.isNotEmpty()) {
                                            "รายชื่อจะแสดงอัตโนมัติเมื่อถึงวันที่และช่วงเวลาที่กำหนด หรือกด 'เงื่อนไข' ด้านบนเพื่อแก้ไขวัน/เวลา"
                                        } else {
                                            "กดปุ่ม 'เงื่อนไข' ด้านบน แล้วใส่รหัสผ่านเพื่อกำหนดกิจกรรม รายการ วันที่ และช่วงเวลา"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else if (displayedBookings.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = when {
                                            filteredList.isEmpty() -> "ไม่พบรายชื่อที่ตรงตามเงื่อนไขทั้งหมด 🐱"
                                            showPickedUpTab -> "ยังไม่มีรายชื่อที่รับบัตรแล้ว 🎫"
                                            else -> "รับบัตรครบทุกรายชื่อแล้ว ✨"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = when {
                                            filteredList.isEmpty() -> "ลองเปลี่ยนวัน เวลา กิจกรรม รายการ หรือคำค้นหาใหม่อีกครั้งน้า"
                                            showPickedUpTab -> "เมื่อกดรับบัตรหรือเพิ่มเลขบัตร รายชื่อจะแสดงที่นี่ค่ะ"
                                            else -> "สามารถดูรายชื่อที่รับบัตรแล้วได้ที่ช่อง 'รับบัตรแล้ว' ด้านบนค่ะ"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(displayedBookings, key = { it.id }) { booking ->
                            val pickedUp = onIsBookingPickedUp(booking)
                            val refData2 = onFindRefCardInData2(booking)
                            TicketData1Card(
                                booking = booking,
                                refData2Code = refData2,
                                isPickedUp = pickedUp,
                                isSubmitting = uiState.isSubmittingTicket,
                                onConfirmPickup = { cardNum ->
                                    onConfirmExistingColCPickup(booking, cardNum, onShowMessage)
                                },
                                onReissueCard = {
                                    openAssignCardModal(
                                        booking = booking,
                                        openCameraImmediately = false,
                                        initialCode = "",
                                        initialName = booking.name,
                                        initialPhone = booking.phone,
                                        isReissue = true
                                    )
                                },
                                onScanQrForRow = { openAssignCardModal(booking, openCameraImmediately = true) },
                                onTypeCodeForRow = { openAssignCardModal(booking, openCameraImmediately = false) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TicketData1Card(
    booking: BookingItem,
    refData2Code: String?,
    isPickedUp: Boolean,
    isSubmitting: Boolean,
    onConfirmPickup: (String) -> Unit,
    onReissueCard: () -> Unit,
    onScanQrForRow: () -> Unit,
    onTypeCodeForRow: () -> Unit
) {
    val context = LocalContext.current
    val hasColCNumber = booking.hasNumericColC
    val hasRefCardInData2 = !refData2Code.isNullOrBlank() && refData2Code != "-"
    val effectiveCardNumber = when {
        hasColCNumber -> booking.colCCardNumber.trim()
        hasRefCardInData2 -> refData2Code!!.trim()
        else -> ""
    }
    val hasReadyCardNumber = effectiveCardNumber.isNotBlank()
    val pickedUpDisplayNumber = effectiveCardNumber.ifBlank {
        booking.colCCardNumber.trim().takeIf { it.isNotBlank() && it != "-" }
            ?: booking.idCode.trim().takeIf { it.isNotBlank() && it != "-" }
            ?: "-"
    }
    val formattedPhone = formatThaiPhone(booking.phone)
    val dialDigits = formattedPhone.filter { it.isDigit() }

    if (isPickedUp) {
        // Picked-up card: green border, full row number + separate full-width name row + tap-to-dial phone
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
            ),
            border = BorderStroke(1.5.dp, LineGreen),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🪪 $pickedUpDisplayNumber",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "รับบัตรแล้ว",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = booking.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = dialDigits.length >= 6) {
                            dialThaiPhone(context, formattedPhone)
                        }
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "📞 $formattedPhone",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        return
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (hasReadyCardNumber) LineGreen else RoseAlert
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card number row + separate full-width Name row (green if assigned, red if missing)
            Surface(
                color = if (hasReadyCardNumber) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                } else {
                    RoseAlert.copy(alpha = 0.14f)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (hasReadyCardNumber) "🪪 $effectiveCardNumber" else "⚠️ ไม่มีหมายเลขบัตร",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (hasReadyCardNumber) MaterialTheme.colorScheme.onSecondaryContainer else RoseAlert,
                        maxLines = 1,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = booking.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = dialDigits.length >= 6) {
                        dialThaiPhone(context, formattedPhone)
                    }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "📞 $formattedPhone",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Conditional Actions: Show รับบัตร + ออกบัตรใหม่ if Col C OR DATA2 already has a card number!
            if (hasReadyCardNumber) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onConfirmPickup(effectiveCardNumber) },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LineGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                            .testTag("ticket_pickup_colc_button_${booking.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ConfirmationNumber,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "รับบัตร ($effectiveCardNumber)",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onReissueCard,
                        enabled = !isSubmitting,
                        border = BorderStroke(1.dp, KittyPink),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = KittyPinkDark),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("reissue_card_button_${booking.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ออกบัตรใหม่",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            } else {
                // Column C is NOT a number yet -> Show Scan QR Code OR Type Number buttons, then save to DATA2!
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onScanQrForRow,
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KittyPink,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("row_scan_qr_button_${booking.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("สแกน QR", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = onTypeCodeForRow,
                        enabled = !isSubmitting,
                        border = BorderStroke(1.dp, KittyPink),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = KittyPinkDark),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("row_type_code_button_${booking.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("พิมพ์ตัวเลขเอง", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun Data2ReferenceCard(
    pickup: TicketPickupRecord,
    onReissueCard: () -> Unit
) {
    val context = LocalContext.current
    val formattedPhone = formatThaiPhone(pickup.phone)
    val dialDigits = formattedPhone.filter { it.isDigit() }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, KittyPink.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "🪪 หมายเลขบัตร: ${pickup.code}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = KittyPinkDark
                )
                Text(
                    text = "👤 ชื่อ: ${pickup.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = dialDigits.length >= 6) {
                            dialThaiPhone(context, formattedPhone)
                        }
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "📞 เบอร์โทร: $formattedPhone",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            OutlinedButton(
                onClick = onReissueCard,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, KittyPink),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = KittyPinkDark),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("reissue_card_data2_${pickup.sheetRow}_${pickup.code}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "ออกบัตรใหม่",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

private fun dialThaiPhone(context: Context, rawPhone: String) {
    val digits = formatThaiPhone(rawPhone).filter { it.isDigit() }
    if (digits.length >= 6) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits"))
        context.startActivity(intent)
    }
}

private fun formatThaiPhone(raw: String): String {
    val trimmed = raw.trim().trimStart('\'')
    if (trimmed.isBlank() || trimmed == "-") return "-"
    val digits = trimmed.filter { it.isDigit() }
    return when {
        digits.length == 9 && !digits.startsWith("0") -> "0$digits"
        digits.isNotEmpty() && trimmed.all { it.isDigit() || it == '\'' || it == '-' || it == ' ' } -> digits
        else -> trimmed
    }
}

@Composable
private fun Data2ScriptSetupDialog(
    currentUrl: String,
    onSaveUrl: (String) -> Unit,
    onDismiss: () -> Unit,
    onCopied: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var urlInput by remember(currentUrl) { mutableStateOf(currentUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Code,
                contentDescription = null,
                tint = KittyPink
            )
        },
        title = {
            Text(
                text = "⚙️ ตั้งค่าการเชื่อมต่อ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "1. คัดลอกโค้ดด้านล่างไปวางใน Google Apps Script แล้วกด Deploy > New deployment > Web App (Who has access: Anyone)\n2. นำลิงก์ Web App (/exec) มาวางด้านล่างแล้วกดบันทึก",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(TicketPickupPrefs.APPS_SCRIPT_DATA2_SNIPPET))
                        onCopied()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("คัดลอกโค้ดเชื่อมต่อ")
                }

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("ลิงก์ Google Apps Script Web App (/exec)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("data2_webapp_url_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveUrl(urlInput) },
                colors = ButtonDefaults.buttonColors(containerColor = KittyPink)
            ) {
                Text("บันทึกลิงก์")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ปิด")
            }
        }
    )
}
