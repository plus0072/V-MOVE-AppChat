package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmberActivity
import com.example.ui.theme.AmberActivityBg
import com.example.ui.theme.BrandCobalt
import com.example.ui.theme.BrandCobaltLight
import com.example.ui.theme.IndigoActivity
import com.example.ui.theme.IndigoActivityBg
import com.example.ui.theme.OrangeActivity
import com.example.ui.theme.OrangeActivityBg
import com.example.ui.theme.PurpleActivity
import com.example.ui.theme.PurpleActivityBg
import com.example.ui.theme.SurfaceMutedLight
import com.example.ui.theme.TextSecondaryLight

data class ChatRecord(
    val sheetRow: Int,
    val recordId: String,
    val userId: String,
    val displayName: String,
    val inputName: String,
    val amount: Int,
    val activity: String,
    val item: String,
    val travelTime: String,
    val sentStatus: String,
    val phone2: String,
    val idChatOA: String,
    val profileImageUrl: String = ""
) {
    fun buildLineChatUrl(
        lineOaBotId: String = com.example.util.LineSendPrefs.DEFAULT_LINE_OA_BOT_ID
    ): String {
        if (idChatOA.isBlank()) return ""
        val botId = com.example.util.LineSendPrefs.normalizeLineOaBotId(lineOaBotId)
        return "https://chat.line.biz/$botId/chat/$idChatOA"
    }

    val lineChatUrl: String
        get() = buildLineChatUrl()

    fun normalizedPhone(): String {
        val digits = phone2.filter { it.isDigit() }
        return if (digits.isNotEmpty() && !digits.startsWith("0")) "0$digits" else digits
    }

    fun buildConfirmationMessage(): String {
        val phone = normalizedPhone().ifBlank { phone2 }
        return "🐱✨ ยืนยันการจองกิจกรรม\n" +
            "👤 คุณ$inputName\n" +
            "🎀 กิจกรรม: $activity\n" +
            "🎁 รายการ: $item\n" +
            "📱 เบอร์โทร: $phone\n" +
            "🚌 ออกเดินทางเวลา: $travelTime\n" +
            "⏰ กรุณามาก่อนเวลาออกเดินทางอย่างน้อย 30 นาทีนะคะ\n" +
            "📍 จุดขึ้นรถบัส: วิหารคด 1 เสา B2\n\n" +
            "🐾 หากติดธุระไม่สะดวกไปร่วมกิจกรรม กรุณาแจ้งยกเลิกล่วงหน้าอย่างน้อย 30 นาทีน้า 💕"
    }

    val isSentStatus: Boolean
        get() = sentStatus.trim() == "ส่งข้อความแล้ว"

    val isCancelledStatus: Boolean
        get() = sentStatus.trim() == "ยกเลิกแล้ว"
}

data class CustomerChatGroup(
    val userId: String,
    val displayName: String,
    val inputName: String,
    val allRecords: List<ChatRecord>,
    val lastRowIndex: Int,
    val profileImageUrl: String = ""
)

data class BookingItem(
    val id: Int,
    val sheetRow: Int = 0,
    val idCode: String,
    val colCCardNumber: String = "",
    val colKStatus: String = "",
    val date: String,
    val name: String,
    val activity: String,
    val item: String,
    val amount: Int,
    val phone: String,
    val departure: String
) {
    val hasNumericColC: Boolean
        get() {
            val trimmed = colCCardNumber.trim()
            return trimmed.isNotBlank() &&
                trimmed != "-" &&
                trimmed.any { it.isDigit() } &&
                trimmed.all { it.isDigit() || it == '-' || it == ' ' }
        }

    val isPickedUpFromSheet: Boolean
        get() = colKStatus.contains("รับตั๋วรถ") || colKStatus.contains("รับบัตร")
}

enum class TicketPickupMethod(val code: String, val label: String) {
    QR("QR", "สแกน QR Code"),
    MANUAL("MANUAL", "พิมพ์เลขบัตร/รหัส"),
    NO_ID("NO_ID", "ไม่มีเลขบัตรประจำตัว")
}

data class TicketPickupRecord(
    val sheetRow: Int,
    val key: String = "",
    val code: String,
    val name: String,
    val activity: String,
    val item: String,
    val date: String,
    val time: String,
    val phone: String,
    val amount: Int,
    val method: String,
    val status: String,
    val note: String,
    val timestamp: String,
    val isPendingSync: Boolean = false
)

data class SummaryStat(
    val key: String,
    val activity: String,
    val item: String,
    val amount: Int,
    val cancel: Int,
    val current: Int,
    val ticket: Int
) {
    val progressPercent: Float
        get() = if (amount > 0) (current.toFloat() / amount.toFloat()).coerceIn(0f, 1f) else 0f
}

data class ActivityColorStyle(
    val containerColor: Color,
    val contentColor: Color,
    val accentBarColor: Color
)

fun activityStyleFor(activity: String): ActivityColorStyle {
    return when {
        activity.contains("ตักบาตร") -> ActivityColorStyle(OrangeActivityBg, OrangeActivity, OrangeActivity)
        activity.contains("จุดประทีป") -> ActivityColorStyle(AmberActivityBg, AmberActivity, AmberActivity)
        activity.contains("ทอดผ้าป่า") -> ActivityColorStyle(PurpleActivityBg, PurpleActivity, PurpleActivity)
        activity.contains("ปล่อยปลา") -> ActivityColorStyle(BrandCobaltLight, BrandCobalt, BrandCobalt)
        activity.contains("บัส") || activity.contains("รถ") -> ActivityColorStyle(IndigoActivityBg, IndigoActivity, IndigoActivity)
        else -> ActivityColorStyle(SurfaceMutedLight, TextSecondaryLight, Color(0xFF94A3B8))
    }
}

enum class AppTab(val label: String) {
    CHATS("แชต 🐱"),
    BOOKINGS("รายการ 🎀"),
    TICKETS("รับบัตร 🎫"),
    SUMMARY("สถิติ 🐾")
}

enum class ChatFilter(val label: String) {
    ALL("ทั้งหมด 🐾"),
    PENDING("รอส่ง ⏳"),
    SENT("ส่งแล้ว ✅")
}

data class FormActivityItem(
    val sheetRow: Int = 0,
    val activity: String,
    val item: String,
    val date: String = "",
    val time: String = ""
)

data class TicketScheduleRule(
    val id: String,
    val activity: String,
    val item: String,
    val date: String,
    val displayStartTime: String = "00:00",
    val displayEndTime: String = "23:59",
    val roundTime: String = "all",
    val isEnabled: Boolean = true,
    val formActivityRow: Int = 0
)

object TicketScheduleHelper {
    private val thaiMonths = listOf(
        "มกราคม", "กุมภาพันธ์", "มีนาคม", "เมษายน", "พฤษภาคม", "มิถุนายน",
        "กรกฎาคม", "สิงหาคม", "กันยายน", "ตุลาคม", "พฤศจิกายน", "ธันวาคม"
    )

    fun formatThaiDateFromCalendar(cal: java.util.Calendar): String {
        val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
        val monthIdx = cal.get(java.util.Calendar.MONTH).coerceIn(0, 11)
        val year = cal.get(java.util.Calendar.YEAR)
        val thaiYear = if (year < 2400) year + 543 else year
        return "$day ${thaiMonths[monthIdx]} $thaiYear"
    }

    fun formatThaiDateFromUtcMillis(utcMillis: Long): String {
        val utcCal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        return formatThaiDateFromCalendar(utcCal)
    }

    fun todayThaiDate(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
        return formatThaiDateFromCalendar(cal)
    }

    fun tomorrowThaiDate(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(java.util.Calendar.DAY_OF_MONTH, 1)
        }
        return formatThaiDateFromCalendar(cal)
    }

    fun parseTimeRange(rawTime: String): Pair<String, String>? {
        val normalized = rawTime.trim().replace(".", ":")
        val matches = Regex("(\\d{1,2})\\s*:\\s*(\\d{1,2})").findAll(normalized).toList()
        if (matches.size >= 2) {
            val h1 = matches[0].groupValues[1].toIntOrNull()
            val m1 = matches[0].groupValues[2].toIntOrNull()
            val h2 = matches[1].groupValues[1].toIntOrNull()
            val m2 = matches[1].groupValues[2].toIntOrNull()
            if (h1 != null && m1 != null && h2 != null && m2 != null &&
                h1 in 0..23 && m1 in 0..59 && h2 in 0..23 && m2 in 0..59
            ) {
                return formatHHmm(h1, m1) to formatHHmm(h2, m2)
            }
        }
        return null
    }

    fun currentHHmm(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
        val h = cal.get(java.util.Calendar.HOUR_OF_DAY)
        val m = cal.get(java.util.Calendar.MINUTE)
        return String.format(java.util.Locale.US, "%02d:%02d", h, m)
    }

    /**
     * Parses Thai/slash/ISO date strings to normalized (day, month 1..12, gregorianYear).
     */
    fun parseDateComponents(rawDate: String): Triple<Int, Int, Int>? {
        val s = rawDate.trim()
        if (s.isBlank() || s == "-" || s == "all") return null

        // Check Thai month name format: e.g. "2 ธันวาคม 2569"
        val monthIdx = thaiMonths.indexOfFirst { s.contains(it) }
        if (monthIdx >= 0) {
            val nums = Regex("\\d+").findAll(s).mapNotNull { it.value.toIntOrNull() }.toList()
            if (nums.size >= 2) {
                val day = nums[0]
                val rawYear = nums.last()
                val gregYear = if (rawYear >= 2400) rawYear - 543 else rawYear
                return Triple(day, monthIdx + 1, gregYear)
            }
        }

        // Check yyyy-MM-dd
        Regex("^(\\d{4})-(\\d{1,2})-(\\d{1,2})$").find(s)?.let { m ->
            val rawY = m.groupValues[1].toIntOrNull() ?: return null
            val mo = m.groupValues[2].toIntOrNull() ?: return null
            val d = m.groupValues[3].toIntOrNull() ?: return null
            val gregY = if (rawY >= 2400) rawY - 543 else rawY
            return Triple(d, mo, gregY)
        }

        // Check dd/MM/yyyy or d/M/yyyy
        val parts = s.split("/", "-")
        if (parts.size == 3) {
            val d = parts[0].trim().toIntOrNull()
            val mo = parts[1].trim().toIntOrNull()
            val rawY = parts[2].trim().toIntOrNull()
            if (d != null && mo != null && rawY != null && d in 1..31 && mo in 1..12) {
                val gregY = if (rawY >= 2400) rawY - 543 else rawY
                return Triple(d, mo, gregY)
            }
        }
        return null
    }

    fun datesMatch(dateA: String, dateB: String): Boolean {
        val a = dateA.trim()
        val b = dateB.trim()
        if (a == "all" || b == "all") return true
        if (a.equals(b, ignoreCase = true)) return true
        val compA = parseDateComponents(a)
        val compB = parseDateComponents(b)
        return compA != null && compB != null && compA == compB
    }

    fun parseMinutesOfDay(rawTime: String): Int? {
        val cleaned = rawTime.trim().replace(".", ":")
        val m = Regex("(\\d{1,2})\\s*:\\s*(\\d{1,2})").find(cleaned) ?: return null
        val h = m.groupValues[1].toIntOrNull() ?: return null
        val min = m.groupValues[2].toIntOrNull() ?: return null
        if (h !in 0..23 || min !in 0..59) return null
        return h * 60 + min
    }

    fun formatHHmm(hour: Int, minute: Int): String =
        String.format(java.util.Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))

    fun isRuleActiveAt(rule: TicketScheduleRule, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (!rule.isEnabled) return false
        val today = todayThaiDate(nowMillis)
        if (rule.date.isNotBlank() && rule.date != "all" && !datesMatch(rule.date, today)) {
            return false
        }
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
        val nowMinutes = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
        val startMin = parseMinutesOfDay(rule.displayStartTime) ?: 0
        val endMin = parseMinutesOfDay(rule.displayEndTime) ?: (23 * 60 + 59)

        return if (startMin <= endMin) {
            nowMinutes in startMin..endMin
        } else {
            // Overnight window e.g. 22:00 - 02:00
            nowMinutes >= startMin || nowMinutes <= endMin
        }
    }

    fun matchesBooking(rule: TicketScheduleRule, booking: BookingItem): Boolean {
        val matchAct = rule.activity.isBlank() || rule.activity == "all" ||
            booking.activity.trim().equals(rule.activity.trim(), ignoreCase = true)
        val matchItem = rule.item.isBlank() || rule.item == "all" ||
            booking.item.trim().equals(rule.item.trim(), ignoreCase = true)
        return matchAct && matchItem
    }
}
