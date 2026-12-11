package com.example.data

import com.example.model.BookingItem
import com.example.model.ChatRecord
import com.example.model.CustomerChatGroup
import com.example.model.FormActivityItem
import com.example.model.SummaryStat
import com.example.model.TicketPickupRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class CrmFetchResult(
    val customers: List<CustomerChatGroup>,
    val completedRecords: Map<String, Boolean>,
    val visibleRecords: Map<String, Boolean>,
    val cancelledRecords: Map<String, Boolean> = emptyMap(),
    val cancelledFormRecords: List<ChatRecord> = emptyList()
)

sealed class SendLineResult {
    data object Success : SendLineResult()
    data object MissingToken : SendLineResult()
    data class Error(val message: String) : SendLineResult()
}

sealed class TicketSubmitResult {
    data class Success(val message: String) : TicketSubmitResult()
    data class Error(val message: String) : TicketSubmitResult()
}

sealed class CancelChatResult {
    data class Success(
        val formUpdated: Boolean,
        val data1Updated: Boolean,
        val message: String,
        val data1UpdatedCount: Int = if (data1Updated) 1 else 0
    ) : CancelChatResult()
    data class Error(val message: String) : CancelChatResult()
}

class CrmRepository {
    companion object {
        private const val CRM_SHEET_ID = "1XicHQ7p4mcYo-CJvKQFymqyXrMUOP68XaUD78PyqPe0"
        private const val CRM_SHEET_NAME = "FormData"
        private const val STATS_SHEET_ID = "19HPPuaWXnKpUTauO1C6kD0r2z4QrlRZweFvX9lruhKI"
        private const val BOOKING_DATA_SHEET = "data1"
        private const val FORM_ACTIVITY_SHEET = "FormActivity"
        private const val DATA2_SHEET_ID = "1UG7LzrgneR8rmQluVGwc7oxKHtEy3IcqUvCGADdGVjo"
        private const val TICKET_PICKUP_SHEET = "DATA2"
        private const val SUMMARY_SHEET_NAME = "สรุปยอดจอง"
        private const val WEB_APP_URL =
            "https://script.google.com/macros/s/AKfycbykPRnk68c1xVID43GU9H1imxWRR_oqvlLU3RzwMBe_ZMgKYJkvc-UltDk9pcXobuTj/exec"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private fun fetchGvizJson(sheetId: String, sheetName: String): JSONObject {
        val encodedSheet = URLEncoder.encode(sheetName, "UTF-8")
        val url = "https://docs.google.com/spreadsheets/d/$sheetId/gviz/tq?tqx=out:json&sheet=$encodedSheet"
        val request = Request.Builder().url(url).get().build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code}")
            }
            val body = response.body?.string().orEmpty()
            val start = body.indexOf('{')
            val end = body.lastIndexOf('}')
            if (start < 0 || end <= start) {
                throw IllegalStateException("Invalid sheet JSON response")
            }
            return JSONObject(body.substring(start, end + 1))
        }
    }

    suspend fun fetchCrmChats(): CrmFetchResult = withContext(Dispatchers.IO) {
        val json = fetchGvizJson(CRM_SHEET_ID, CRM_SHEET_NAME)
        val table = json.getJSONObject("table")
        val rows = table.optJSONArray("rows") ?: JSONArray()
        val cols = table.optJSONArray("cols") ?: JSONArray()

        val rawItems = mutableListOf<ChatRecord>()
        val cancelledFormItems = mutableListOf<ChatRecord>()
        for (idx in 0 until rows.length()) {
            val rowObj = rows.optJSONObject(idx) ?: continue
            val cells = rowObj.optJSONArray("c") ?: continue
            val sheetRow = idx + 2

            var userId = ""
            var displayName = "-"
            var inputName = "-"
            var amount = 1
            var activity = "-"
            var item = "-"
            var travelTime = "-"
            var sentStatus = ""
            var phone2 = "-"
            var idChatOA = ""
            var profileImageUrl = ""

            for (i in 0 until cells.length()) {
                if (i >= cols.length()) break
                val cell = cells.optJSONObject(i)
                val valStr = cellString(cell)
                when (i) {
                    1 -> userId = valStr
                    2 -> displayName = valStr.ifBlank { "-" }
                    4 -> inputName = valStr.ifBlank { "-" }
                    5 -> amount = cellInt(cell, 1)
                    6 -> activity = valStr.ifBlank { "-" }
                    7 -> item = valStr.ifBlank { "-" }
                    8 -> travelTime = valStr.ifBlank { "-" }
                    9 -> sentStatus = valStr
                    10 -> phone2 = valStr.ifBlank { "-" }
                    11 -> idChatOA = valStr
                    12 -> profileImageUrl = valStr.trim().let { if (it == "-") "" else it }
                }
            }

            val identifier = (userId.ifBlank { displayName.takeIf { it != "-" } ?: inputName }).trim()
            val hasIdentity = identifier.isNotBlank() && identifier != "-"
            val record = ChatRecord(
                sheetRow = sheetRow,
                recordId = "$identifier-$sheetRow",
                userId = identifier,
                displayName = displayName,
                inputName = inputName,
                amount = amount,
                activity = activity,
                item = item,
                travelTime = travelTime,
                sentStatus = sentStatus,
                phone2 = phone2,
                idChatOA = idChatOA,
                profileImageUrl = profileImageUrl
            )

            if (record.isCancelledStatus && (hasIdentity || inputName != "-")) {
                cancelledFormItems.add(record)
            }
            if ((userId.isNotBlank() || displayName.isNotBlank()) && idChatOA.isNotBlank()) {
                rawItems.add(record)
            }
        }

        val groupedMap = LinkedHashMap<String, MutableList<ChatRecord>>()
        val lastRowMap = mutableMapOf<String, Int>()
        val completedMap = mutableMapOf<String, Boolean>()
        val visibleMap = mutableMapOf<String, Boolean>()
        val cancelledMap = cancelledFormItems.associate { it.recordId to true }

        for (record in rawItems) {
            val list = groupedMap.getOrPut(record.userId) { mutableListOf() }
            list.add(record)
            val prevLast = lastRowMap[record.userId] ?: 0
            if (record.sheetRow > prevLast) {
                lastRowMap[record.userId] = record.sheetRow
            }
            if (record.isSentStatus) {
                completedMap[record.recordId] = true
                visibleMap[record.recordId] = false
            } else if (record.isCancelledStatus) {
                visibleMap[record.recordId] = false
            } else {
                visibleMap[record.recordId] = true
            }
        }

        val customers = groupedMap.entries.map { (identifier, list) ->
            val sortedRecords = list.sortedByDescending { it.sheetRow }
            val first = sortedRecords.first()
            val resolvedName = if (first.displayName != "-") {
                first.displayName
            } else {
                first.inputName.ifBlank { identifier }
            }
            val resolvedProfileUrl = sortedRecords
                .firstOrNull { it.profileImageUrl.startsWith("http", ignoreCase = true) }
                ?.profileImageUrl
                .orEmpty()
            CustomerChatGroup(
                userId = identifier,
                displayName = resolvedName,
                inputName = first.inputName,
                allRecords = sortedRecords,
                lastRowIndex = lastRowMap[identifier] ?: first.sheetRow,
                profileImageUrl = resolvedProfileUrl
            )
        }.sortedByDescending { it.lastRowIndex }

        CrmFetchResult(
            customers = customers,
            completedRecords = completedMap,
            visibleRecords = visibleMap,
            cancelledRecords = cancelledMap,
            cancelledFormRecords = cancelledFormItems.sortedByDescending { it.sheetRow }
        )
    }

    suspend fun fetchBookings(): List<BookingItem> = withContext(Dispatchers.IO) {
        val json = fetchGvizJson(STATS_SHEET_ID, BOOKING_DATA_SHEET)
        val table = json.getJSONObject("table")
        val cols = table.optJSONArray("cols") ?: JSONArray()
        val hasColLabels = (0 until cols.length()).any { i ->
            cols.optJSONObject(i)?.optString("label").orEmpty().isNotBlank()
        }
        val rowOffset = if (hasColLabels) 2 else 1
        val rows = table.optJSONArray("rows") ?: JSONArray()
        val result = mutableListOf<BookingItem>()

        for (idx in 0 until rows.length()) {
            val rowObj = rows.optJSONObject(idx) ?: continue
            val cells = rowObj.optJSONArray("c") ?: continue

            val idCode = cellFormattedOrString(cells.optJSONObject(0)).ifBlank { "-" }
            val dateCell = cells.optJSONObject(1)
            val rawDate = cellString(dateCell).ifBlank { dateCell?.optString("f").orEmpty().ifBlank { "-" } }
            val colCCardNumber = cellFormattedOrString(cells.optJSONObject(2))
            val name = cellString(cells.optJSONObject(3)).ifBlank { "-" }
            val activity = cellString(cells.optJSONObject(4)).ifBlank { "-" }
            val item = cellString(cells.optJSONObject(6)).ifBlank { "-" }
            val amount = cellInt(cells.optJSONObject(7), 0)
            val phone = cellFormattedOrString(cells.optJSONObject(8)).ifBlank { "-" }
            val colKStatus = cellString(cells.optJSONObject(10)).trim()
            val departure = cellFormattedTimeOrString(cells.optJSONObject(14)).ifBlank { "-" }

            if (name != "-" && amount > 0) {
                result.add(
                    BookingItem(
                        id = idx,
                        sheetRow = idx + rowOffset,
                        idCode = idCode,
                        colCCardNumber = colCCardNumber,
                        colKStatus = colKStatus,
                        date = formatThaiFullDate(rawDate),
                        name = name,
                        activity = activity,
                        item = item,
                        amount = amount,
                        phone = phone,
                        departure = departure
                    )
                )
            }
        }
        result.reversed()
    }

    suspend fun fetchTicketPickupsFromData2(): List<TicketPickupRecord> = withContext(Dispatchers.IO) {
        val json = try {
            fetchGvizJson(DATA2_SHEET_ID, TICKET_PICKUP_SHEET)
        } catch (_: Exception) {
            return@withContext emptyList()
        }

        val table = json.optJSONObject("table") ?: return@withContext emptyList()
        val cols = table.optJSONArray("cols") ?: JSONArray()
        val rows = table.optJSONArray("rows") ?: JSONArray()
        if (rows.length() == 0) return@withContext emptyList()

        val colLabels = (0 until cols.length()).map { i ->
            cols.optJSONObject(i)?.optString("label").orEmpty().trim()
        }
        val hasColLabels = colLabels.any { it.isNotBlank() }
        val startRowIdx: Int
        val headers: List<String>

        if (hasColLabels) {
            headers = colLabels
            startRowIdx = 0
        } else {
            val firstCells = rows.optJSONObject(0)?.optJSONArray("c")
            val firstRowValues = if (firstCells != null) {
                (0 until firstCells.length()).map { i -> cellString(firstCells.optJSONObject(i)).trim() }
            } else {
                emptyList()
            }
            val looksLikeHeader = firstRowValues.any { v ->
                val l = v.lowercase()
                l.contains("key") || l.contains("ชื่อ") || l.contains("เลข") || l.contains("เบอร์") ||
                    l.contains("บัตร") || l.contains("name") || l.contains("phone") || l.contains("id")
            }
            if (looksLikeHeader) {
                headers = firstRowValues
                startRowIdx = 1
            } else {
                headers = emptyList()
                startRowIdx = 0
            }
        }

        fun findCol(vararg keywords: String): Int {
            return headers.indexOfFirst { h ->
                val lower = h.lowercase()
                keywords.any { lower.contains(it.lowercase()) }
            }
        }

        val keyIdx = findCol("key", "คีย์")
        val codeIdx = findCol("เลขบัตร", "qr", "รหัส", "code", "id", "card", "เลข")
        val nameIdx = findCol("ชื่อ", "name", "ผู้จอง", "ผู้รับ")
        val phoneIdx = findCol("เบอร์", "โทร", "phone", "tel")
        val activityIdx = findCol("กิจกรรม", "activity")
        val itemIdx = findCol("รายการ", "item")
        val dateIdx = findCol("วันที่", "date", "วัน")
        val timeIdx = findCol("ออก", "เวลา", "time", "รอบ")
        val amountIdx = findCol("จำนวน", "ที่นั่ง", "amount", "qty")
        val methodIdx = findCol("วิธี", "method", "สแกน", "scan")
        val statusIdx = findCol("สถานะ", "status")
        val noteIdx = findCol("หมายเหตุ", "note", "ไม่มีบัตร")
        val timestampIdx = findCol("timestamp", "ประทับเวลา", "เวลาบันทึก", "created")

        val result = mutableListOf<TicketPickupRecord>()
        for (idx in startRowIdx until rows.length()) {
            val cells = rows.optJSONObject(idx)?.optJSONArray("c") ?: continue
            fun readAt(colIndex: Int, fallbackIndex: Int, isDate: Boolean = false, isTime: Boolean = false): String {
                val target = if (colIndex >= 0) colIndex else fallbackIndex
                if (target < 0 || target >= cells.length()) return ""
                val cell = cells.optJSONObject(target)
                return when {
                    isDate -> {
                        val raw = cellString(cell).ifBlank { cell?.optString("f").orEmpty() }
                        formatThaiFullDate(raw)
                    }
                    isTime -> cellFormattedTimeOrString(cell)
                    else -> cellFormattedOrString(cell)
                }
            }

            // Default column order: A(0)=key, B(1)=ID(เลขบัตร), C(2)=ชื่อ, D(3)=เบอร์โทร
            val key = readAt(keyIdx, 0)
            val code = readAt(codeIdx, 1)
            val name = readAt(nameIdx, 2)
            val rawPhone = readAt(phoneIdx, 3).trim().trimStart('\'')
            val phoneDigits = rawPhone.filter { it.isDigit() }
            val phone = when {
                rawPhone.isBlank() || rawPhone == "-" -> "-"
                phoneDigits.length == 9 && !phoneDigits.startsWith("0") -> "0$phoneDigits"
                phoneDigits.isNotEmpty() && rawPhone.all { it.isDigit() || it == '\'' } -> phoneDigits
                else -> rawPhone
            }
            val activity = readAt(activityIdx, -1)
            val item = readAt(itemIdx, -1)
            val date = readAt(dateIdx, -1, isDate = true)
            val time = readAt(timeIdx, -1, isTime = true)
            val amount = if (amountIdx >= 0 && amountIdx < cells.length()) {
                cellInt(cells.optJSONObject(amountIdx), 1)
            } else 1
            val method = readAt(methodIdx, -1).ifBlank { "-" }
            val status = readAt(statusIdx, -1).ifBlank { "มีเลขบัตร" }
            val note = readAt(noteIdx, -1)
            val timestamp = readAt(timestampIdx, -1, isTime = true)

            if (code.isNotBlank() || name.isNotBlank() || phone != "-") {
                result.add(
                    TicketPickupRecord(
                        sheetRow = idx + 2,
                        key = key,
                        code = code.ifBlank { "-" },
                        name = name.ifBlank { "-" },
                        activity = activity.ifBlank { "-" },
                        item = item.ifBlank { "-" },
                        date = date.ifBlank { "-" },
                        time = time.ifBlank { "-" },
                        phone = phone.ifBlank { "-" },
                        amount = amount.coerceAtLeast(1),
                        method = method,
                        status = status,
                        note = note,
                        timestamp = timestamp
                    )
                )
            }
        }
        result.reversed()
    }

    suspend fun submitTicketPickupToData2(
        record: TicketPickupRecord,
        saveToData2: Boolean,
        bookingRow: Int,
        webAppUrl: String = WEB_APP_URL
    ): TicketSubmitResult = withContext(Dispatchers.IO) {
        val targetUrl = webAppUrl.trim().ifBlank { WEB_APP_URL }
        if (!targetUrl.startsWith("https://")) {
            return@withContext TicketSubmitResult.Error("ลิงก์เชื่อมต่อไม่ถูกต้อง (ต้องขึ้นต้นด้วย https://)")
        }
        try {
            val cleanPhone = record.phone.trim().trimStart('\'')
            val phoneDigitsOnly = cleanPhone.filter { it.isDigit() }
            val sheetPhone = when {
                cleanPhone == "-" || cleanPhone.isBlank() -> ""
                cleanPhone.startsWith("0") -> "'$cleanPhone"
                phoneDigitsOnly.length == 9 -> "'0$phoneDigitsOnly"
                else -> cleanPhone
            }

            val payload = JSONObject().apply {
                put("action", "recordTicketPickup")
                put("data1SheetId", STATS_SHEET_ID)
                put("data2SheetId", DATA2_SHEET_ID)
                put("sheet", TICKET_PICKUP_SHEET)
                put("saveToData2", saveToData2)
                put("key", record.key)
                put("cardNumber", record.code)
                put("code", record.code)
                put("id", record.code)
                put("idCode", record.code)
                put("name", record.name)
                put("phone", sheetPhone)
                put("activity", record.activity)
                put("item", record.item)
                put("date", record.date)
                put("time", record.time)
                put("amount", record.amount)
                put("method", record.method)
                put("status", record.status)
                put("note", record.note)
                put("bookingRow", bookingRow)
                put("bookingName", record.name)
                put("updateColC", true)
                put("colKValue", "รับตั๋วรถ")
                put("timestamp", record.timestamp)
            }.toString()

            val body = payload.toRequestBody("text/plain; charset=utf-8".toMediaType())
            val request = Request.Builder().url(targetUrl).post(body).build()
            client.newCall(request).execute().use { response ->
                val respBody = response.body?.string().orEmpty().trim()
                if (response.isSuccessful || response.code in 200..399) {
                    if (respBody.startsWith("<")) {
                        val isAuthPage = respBody.contains("ServiceLogin") || respBody.contains("accounts.google.com")
                        val errMsg = if (isAuthPage) {
                            "ยังไม่ได้เปิดสิทธิ์เข้าถึงเป็น 'ทุกคน (Anyone)' หรือยังไม่ได้ Deploy เวอร์ชันใหม่"
                        } else {
                            "ระบบปลายทางยังไม่รองรับการบันทึก (กรุณากดตั้งค่าเพื่อคัดลอกโค้ดไป Deploy ใหม่)"
                        }
                        return@withContext TicketSubmitResult.Error(errMsg)
                    }

                    if (respBody.isNotBlank()) {
                        try {
                            val json = JSONObject(respBody)
                            if (json.has("ok") && !json.optBoolean("ok", true)) {
                                val err = json.optString("error").ifBlank { "บันทึกไม่สำเร็จ" }
                                return@withContext TicketSubmitResult.Error("บันทึกไม่สำเร็จ: $err")
                            }
                        } catch (_: Exception) {
                            if (respBody.contains("\"ok\":false", ignoreCase = true) ||
                                respBody.contains("\"error\"", ignoreCase = true)
                            ) {
                                return@withContext TicketSubmitResult.Error("บันทึกไม่สำเร็จ: $respBody")
                            }
                        }
                    }

                    TicketSubmitResult.Success("บันทึกข้อมูลเรียบร้อยแล้ว 🎫")
                } else {
                    TicketSubmitResult.Error("บันทึกไม่สำเร็จ (HTTP ${response.code})")
                }
            }
        } catch (e: Exception) {
            TicketSubmitResult.Error("เชื่อมต่อไม่สำเร็จ: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    suspend fun fetchSummaryStats(): List<SummaryStat> = withContext(Dispatchers.IO) {
        val json = fetchGvizJson(STATS_SHEET_ID, SUMMARY_SHEET_NAME)
        val rows = json.getJSONObject("table").optJSONArray("rows") ?: JSONArray()
        val result = mutableListOf<SummaryStat>()

        for (idx in 0 until rows.length()) {
            val rowObj = rows.optJSONObject(idx) ?: continue
            val cells = rowObj.optJSONArray("c") ?: continue
            val activityCell = cells.optJSONObject(1) ?: continue
            val activity = cellString(activityCell).ifBlank { "-" }
            if (activity == "กิจกรรม" || activity == "-") continue

            result.add(
                SummaryStat(
                    key = cellString(cells.optJSONObject(0)).ifBlank { "-" },
                    activity = activity,
                    item = cellString(cells.optJSONObject(2)).ifBlank { "-" },
                    amount = cellInt(cells.optJSONObject(3), 0),
                    cancel = cellInt(cells.optJSONObject(4), 0),
                    current = cellInt(cells.optJSONObject(5), 0),
                    ticket = cellInt(cells.optJSONObject(6), 0)
                )
            )
        }
        result
    }

    suspend fun fetchFormActivities(): List<FormActivityItem> = withContext(Dispatchers.IO) {
        val json = try {
            fetchGvizJson(STATS_SHEET_ID, FORM_ACTIVITY_SHEET)
        } catch (_: Exception) {
            return@withContext emptyList()
        }

        val table = json.optJSONObject("table") ?: return@withContext emptyList()
        val cols = table.optJSONArray("cols") ?: JSONArray()
        val rows = table.optJSONArray("rows") ?: JSONArray()
        if (rows.length() == 0) return@withContext emptyList()

        val colLabels = (0 until cols.length()).map { i ->
            cols.optJSONObject(i)?.optString("label").orEmpty().trim()
        }
        val hasColLabels = colLabels.any { it.isNotBlank() }
        val startRowIdx: Int
        val headers: List<String>

        if (hasColLabels) {
            headers = colLabels
            startRowIdx = 0
        } else {
            val firstCells = rows.optJSONObject(0)?.optJSONArray("c")
            val firstRowValues = if (firstCells != null) {
                (0 until firstCells.length()).map { i -> cellString(firstCells.optJSONObject(i)).trim() }
            } else emptyList()
            val looksLikeHeader = firstRowValues.any { v ->
                val l = v.lowercase()
                l.contains("กิจกรรม") || l.contains("รายการ") || l.contains("วันที่") ||
                    l.contains("เวลา") || l.contains("activity") || l.contains("item") || l.contains("date")
            }
            if (looksLikeHeader) {
                headers = firstRowValues
                startRowIdx = 1
            } else {
                headers = emptyList()
                startRowIdx = 0
            }
        }

        fun findCol(vararg keywords: String): Int {
            return headers.indexOfFirst { h ->
                val lower = h.lowercase()
                keywords.any { lower.contains(it.lowercase()) }
            }
        }

        val activityIdx = findCol("กิจกรรม", "activity")
        val itemIdx = findCol("รายการ", "item", "ประเภท")
        val dateIdx = findCol("วันที่", "date", "วัน")
        val timeIdx = findCol("เวลาออก", "ช่วงเวลา", "เวลา", "รอบ", "รถออก", "time")

        val result = mutableListOf<FormActivityItem>()
        for (idx in startRowIdx until rows.length()) {
            val cells = rows.optJSONObject(idx)?.optJSONArray("c") ?: continue
            val rowOffset = if (hasColLabels) 2 else 1

            fun readCell(colIndex: Int, fallback: Int, isDate: Boolean = false, isTime: Boolean = false): String {
                val target = if (colIndex >= 0) colIndex else fallback
                if (target < 0 || target >= cells.length()) return ""
                val cell = cells.optJSONObject(target)
                return when {
                    isDate -> {
                        val raw = cellString(cell).ifBlank { cell?.optString("f").orEmpty() }
                        formatThaiFullDate(raw)
                    }
                    isTime -> cellFormattedTimeOrString(cell)
                    else -> cellFormattedOrString(cell)
                }
            }

            // Smart fallback if sheet has no headers: check if col 0 looks like key/id or activity
            val col0 = cellFormattedOrString(cells.optJSONObject(0))
            val looksLikeKey = col0.length <= 10 && col0.all { it.isLetterOrDigit() || it == '-' || it == '_' } &&
                cols.length() >= 3 && cellFormattedOrString(cells.optJSONObject(1)).isNotBlank()
            val defaultActIdx = if (looksLikeKey) 1 else 0
            val defaultItemIdx = if (looksLikeKey) 2 else 1
            val defaultDateIdx = if (looksLikeKey) 3 else 2
            val defaultTimeIdx = if (looksLikeKey) 4 else 3

            val activity = readCell(activityIdx, defaultActIdx).trim()
            val item = readCell(itemIdx, defaultItemIdx).trim()
            val date = readCell(dateIdx, defaultDateIdx, isDate = true).trim()
            val time = readCell(timeIdx, defaultTimeIdx, isTime = true).trim()

            if (activity.isNotBlank() && activity != "-" && activity != "กิจกรรม") {
                result.add(
                    FormActivityItem(
                        sheetRow = idx + rowOffset,
                        activity = activity,
                        item = item.ifBlank { "-" },
                        date = if (date == "-") "" else date,
                        time = if (time == "-") "" else time
                    )
                )
            }
        }
        result
    }

    suspend fun updateFormActivityDateTime(
        row: Int,
        date: String,
        time: String,
        webAppUrl: String = WEB_APP_URL
    ): Boolean = withContext(Dispatchers.IO) {
        if (row < 2) return@withContext false
        val targetUrl = webAppUrl.trim().ifBlank { WEB_APP_URL }
        if (!targetUrl.startsWith("https://")) return@withContext false
        try {
            val payload = JSONObject().apply {
                put("action", "updateFormActivity")
                put("row", row)
                put("date", date)
                put("time", time)
            }.toString()
            val body = payload.toRequestBody("text/plain; charset=utf-8".toMediaType())
            val request = Request.Builder().url(targetUrl).post(body).build()
            client.newCall(request).execute().use { it.isSuccessful || it.code in 200..399 }
        } catch (_: Exception) {
            false
        }
    }

    suspend fun updateSentStatus(record: ChatRecord): Boolean = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("action", "updateSentStatus")
                put("row", record.sheetRow)
                put("record", recordToJson(record))
            }.toString()

            val body = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder().url(WEB_APP_URL).post(body).build()
            client.newCall(request).execute().use { it.isSuccessful || it.code in 200..399 }
        } catch (_: Exception) {
            false
        }
    }

    suspend fun cancelSentChat(
        record: ChatRecord,
        data1Row: Int = 0
    ): CancelChatResult = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("action", "cancelSentChat")
                put("row", record.sheetRow)
                if (data1Row >= 2) {
                    put("data1Row", data1Row)
                }
                put("record", recordToJson(record))
            }.toString()

            val body = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder().url(WEB_APP_URL).post(body).build()
            client.newCall(request).execute().use { response ->
                val respBody = response.body?.string().orEmpty().trim()
                if (response.isSuccessful || response.code in 200..399) {
                    if (respBody.startsWith("<")) {
                        return@withContext CancelChatResult.Error(
                            "ยังไม่ได้เพิ่ม CancelChat.gs หรือยังไม่ได้ Deploy เวอร์ชันใหม่ใน Apps Script"
                        )
                    }
                    if (respBody.isNotBlank()) {
                        try {
                            val json = JSONObject(respBody)
                            if (json.has("ok") && !json.optBoolean("ok", true)) {
                                val err = json.optString("error").ifBlank { "ยกเลิกไม่สำเร็จ" }
                                val friendlyErr = if (err.contains("Invalid Action", ignoreCase = true)) {
                                    "ยังไม่ได้เชื่อมต่อ CancelChat.gs ใน Code.gs และ Deploy เวอร์ชันใหม่"
                                } else {
                                    "ยกเลิกไม่สำเร็จ: $err"
                                }
                                return@withContext CancelChatResult.Error(friendlyErr)
                            }
                            return@withContext CancelChatResult.Success(
                                formUpdated = json.optBoolean("formUpdated", true),
                                data1Updated = json.optBoolean("data1Updated", false),
                                message = json.optString("message").ifBlank { "ยกเลิกข้อความเรียบร้อยแล้ว" }
                            )
                        } catch (_: Exception) {
                            if (respBody.contains("\"ok\":false", ignoreCase = true) ||
                                respBody.contains("Invalid Action", ignoreCase = true)
                            ) {
                                return@withContext CancelChatResult.Error(
                                    "ยังไม่ได้เชื่อมต่อ CancelChat.gs ใน Code.gs และ Deploy เวอร์ชันใหม่"
                                )
                            }
                        }
                    }
                    CancelChatResult.Success(
                        formUpdated = true,
                        data1Updated = true,
                        message = "ยกเลิกข้อความเรียบร้อยแล้ว"
                    )
                } else {
                    CancelChatResult.Error("ยกเลิกไม่สำเร็จ (HTTP ${response.code})")
                }
            }
        } catch (e: Exception) {
            CancelChatResult.Error("เชื่อมต่อ Apps Script ไม่สำเร็จ: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    suspend fun cancelSentChatBatch(
        records: List<ChatRecord>,
        webAppUrl: String = WEB_APP_URL
    ): CancelChatResult = withContext(Dispatchers.IO) {
        if (records.isEmpty()) {
            return@withContext CancelChatResult.Success(
                formUpdated = true,
                data1Updated = false,
                message = "ไม่มีรายการที่ต้องปรับใน data1",
                data1UpdatedCount = 0
            )
        }
        val targetUrl = webAppUrl.trim().ifBlank { WEB_APP_URL }
        if (!targetUrl.startsWith("https://")) {
            return@withContext CancelChatResult.Error("ลิงก์ Apps Script ไม่ถูกต้อง")
        }
        try {
            val arr = JSONArray()
            records.forEach { arr.put(recordToJson(it)) }
            val payload = JSONObject().apply {
                put("action", "cancelSentChatBatch")
                put("records", arr)
            }.toString()

            val body = payload.toRequestBody("text/plain; charset=utf-8".toMediaType())
            val request = Request.Builder().url(targetUrl).post(body).build()
            client.newCall(request).execute().use { response ->
                val respBody = response.body?.string().orEmpty().trim()
                if (response.isSuccessful || response.code in 200..399) {
                    if (respBody.startsWith("<")) {
                        return@withContext CancelChatResult.Error(
                            "ยังไม่ได้เพิ่ม CancelChat.gs หรือยังไม่ได้ Deploy เวอร์ชันใหม่ใน Apps Script"
                        )
                    }
                    if (respBody.isNotBlank()) {
                        try {
                            val json = JSONObject(respBody)
                            if (json.has("ok") && !json.optBoolean("ok", true)) {
                                val err = json.optString("error").ifBlank { "ปรับข้อมูลไม่สำเร็จ" }
                                val friendlyErr = if (err.contains("Invalid Action", ignoreCase = true)) {
                                    "ยังไม่ได้เชื่อมต่อ CancelChat.gs ใน Code.gs และ Deploy เวอร์ชันใหม่"
                                } else {
                                    "ปรับข้อมูลไม่สำเร็จ: $err"
                                }
                                return@withContext CancelChatResult.Error(friendlyErr)
                            }
                            val updatedCount = json.optInt("data1UpdatedCount", records.size)
                            return@withContext CancelChatResult.Success(
                                formUpdated = true,
                                data1Updated = updatedCount > 0,
                                message = json.optString("message").ifBlank {
                                    "ปรับข้อมูลยกเลิกใน data1 เรียบร้อยแล้ว"
                                },
                                data1UpdatedCount = updatedCount
                            )
                        } catch (_: Exception) {
                            if (respBody.contains("\"ok\":false", ignoreCase = true) ||
                                respBody.contains("Invalid Action", ignoreCase = true)
                            ) {
                                return@withContext CancelChatResult.Error(
                                    "ยังไม่ได้เชื่อมต่อ CancelChat.gs ใน Code.gs และ Deploy เวอร์ชันใหม่"
                                )
                            }
                        }
                    }
                    CancelChatResult.Success(
                        formUpdated = true,
                        data1Updated = true,
                        message = "ปรับข้อมูลยกเลิกใน data1 เรียบร้อยแล้ว",
                        data1UpdatedCount = records.size
                    )
                } else {
                    CancelChatResult.Error("ปรับข้อมูลไม่สำเร็จ (HTTP ${response.code})")
                }
            }
        } catch (e: Exception) {
            CancelChatResult.Error("เชื่อมต่อ Apps Script ไม่สำเร็จ: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    suspend fun sendLineMessageDirect(
        channelAccessToken: String,
        record: ChatRecord
    ): SendLineResult = withContext(Dispatchers.IO) {
        val token = channelAccessToken.trim()
        if (token.isBlank()) {
            return@withContext SendLineResult.MissingToken
        }
        val targetUserId = record.userId.trim()
        if (!targetUserId.startsWith("U") || targetUserId.length < 10) {
            return@withContext SendLineResult.Error(
                "ไม่พบ LINE User ID ที่ถูกต้องสำหรับ ${record.displayName} (พบค่า: $targetUserId)"
            )
        }

        try {
            val payload = JSONObject().apply {
                put("to", targetUserId)
                put(
                    "messages",
                    JSONArray().put(
                        JSONObject().apply {
                            put("type", "text")
                            put("text", record.buildConfirmationMessage())
                        }
                    )
                )
            }.toString()

            val body = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url("https://api.line.me/v2/bot/message/push")
                .addHeader("Authorization", "Bearer $token")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val respBody = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    updateSentStatus(record)
                    SendLineResult.Success
                } else {
                    val lineErr = try {
                        JSONObject(respBody).optString("message")
                    } catch (_: Exception) {
                        ""
                    }
                    val friendlyMsg = when (response.code) {
                        401 -> "Channel Access Token ไม่ถูกต้องหรือหมดอายุ กรุณาตรวจสอบ Token"
                        429 -> "โควตาข้อความ LINE OA เดือนนี้เต็มแล้ว (HTTP 429)"
                        400 -> "ส่งไม่สำเร็จ: ${lineErr.ifBlank { "userId ไม่ถูกต้องหรือลูกค้าบล็อกบัญชี" }}"
                        else -> "ส่งไม่สำเร็จ (HTTP ${response.code}) ${lineErr}".trim()
                    }
                    SendLineResult.Error(friendlyMsg)
                }
            }
        } catch (e: Exception) {
            SendLineResult.Error("เชื่อมต่อ LINE API ไม่สำเร็จ: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    suspend fun sendLineMessageViaAppsScript(record: ChatRecord): SendLineResult = withContext(Dispatchers.IO) {
        val targetUserId = record.userId.trim()
        if (!targetUserId.startsWith("U") || targetUserId.length < 10) {
            return@withContext SendLineResult.Error(
                "ไม่พบ LINE User ID ที่ถูกต้องสำหรับ ${record.displayName}"
            )
        }
        try {
            val payload = JSONObject().apply {
                put("action", "sendLineMessage")
                put("row", record.sheetRow)
                put("userId", targetUserId)
                put("idChatOA", record.idChatOA)
                put("message", record.buildConfirmationMessage())
                put("record", recordToJson(record))
            }.toString()

            val body = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder().url(WEB_APP_URL).post(body).build()
            client.newCall(request).execute().use { response ->
                val respBody = response.body?.string().orEmpty()
                if (response.isSuccessful || response.code in 200..399) {
                    if (respBody.contains("\"ok\":false") || respBody.contains("\"error\"")) {
                        val err = try {
                            JSONObject(respBody).optString("error")
                        } catch (_: Exception) {
                            respBody
                        }
                        SendLineResult.Error("Apps Script แจ้งข้อผิดพลาด: $err")
                    } else {
                        SendLineResult.Success
                    }
                } else {
                    SendLineResult.Error("Apps Script ตอบกลับ HTTP ${response.code}")
                }
            }
        } catch (e: Exception) {
            SendLineResult.Error("เชื่อมต่อ Google Apps Script ไม่สำเร็จ: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    private fun recordToJson(record: ChatRecord): JSONObject {
        return JSONObject().apply {
            put("sheetRow", record.sheetRow)
            put("recordId", record.recordId)
            put("userId", record.userId)
            put("displayName", record.displayName)
            put("inputName", record.inputName)
            put("amount", record.amount)
            put("activity", record.activity)
            put("item", record.item)
            put("travelTime", record.travelTime)
            put("sentStatus", record.sentStatus)
            put("phone2", record.phone2)
            put("idChatOA", record.idChatOA)
        }
    }

    private fun cellFormattedOrString(cell: JSONObject?): String {
        if (cell == null) return ""
        val formatted = cell.optString("f").trim()
        val raw = cellString(cell).trim()
        return if (formatted.isNotBlank() && !raw.startsWith("Date(")) formatted else raw.ifBlank { formatted }
    }

    private fun cellFormattedTimeOrString(cell: JSONObject?): String {
        if (cell == null) return ""
        val formatted = cell.optString("f").trim()
        if (formatted.isNotBlank()) return formatted
        val raw = cellString(cell).trim()
        if (raw.startsWith("Date(")) {
            val nums = Regex("\\d+").findAll(raw).map { it.value.toInt() }.toList()
            if (nums.size >= 5) {
                return String.format("%02d:%02d", nums[3], nums[4])
            }
        }
        return raw
    }

    private fun cellString(cell: JSONObject?): String {
        if (cell == null || cell.isNull("v")) return ""
        val value = cell.opt("v") ?: return ""
        return when (value) {
            is Number -> {
                val d = value.toDouble()
                if (d % 1.0 == 0.0) d.toLong().toString() else value.toString()
            }
            else -> value.toString()
        }
    }

    private fun cellInt(cell: JSONObject?, defaultVal: Int): Int {
        if (cell == null || cell.isNull("v")) return defaultVal
        val value = cell.opt("v") ?: return defaultVal
        return when (value) {
            is Number -> value.toInt()
            else -> value.toString().toIntOrNull() ?: defaultVal
        }
    }

    private fun formatThaiFullDate(dateVal: String): String {
        if (dateVal.isBlank() || dateVal == "-") return "-"
        var year = -1
        var month = -1
        var day = -1

        if (dateVal.contains("Date")) {
            val nums = Regex("\\d+").findAll(dateVal).map { it.value.toInt() }.toList()
            if (nums.size >= 3) {
                year = nums[0]
                month = nums[1]
                day = nums[2]
            }
        } else {
            val parts = dateVal.split("/")
            if (parts.size == 3) {
                day = parts[0].toIntOrNull() ?: -1
                month = (parts[1].toIntOrNull() ?: 0) - 1
                year = parts[2].toIntOrNull() ?: -1
            }
        }

        if (day <= 0 || month !in 0..11 || year <= 0) return dateVal
        val thaiYear = if (year < 2400) year + 543 else year
        val months = listOf(
            "มกราคม", "กุมภาพันธ์", "มีนาคม", "เมษายน", "พฤษภาคม", "มิถุนายน",
            "กรกฎาคม", "สิงหาคม", "กันยายน", "ตุลาคม", "พฤศจิกายน", "ธันวาคม"
        )
        return "$day ${months[month]} $thaiYear"
    }
}
