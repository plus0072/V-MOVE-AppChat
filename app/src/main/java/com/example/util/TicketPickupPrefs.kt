package com.example.util

import android.content.Context
import com.example.model.TicketScheduleRule
import org.json.JSONArray
import org.json.JSONObject

object TicketPickupPrefs {
    private const val PREFS_NAME = "vmove_ticket_pickup_prefs"
    private const val KEY_DATE = "ticket_filter_date"
    private const val KEY_TIME = "ticket_filter_time"
    private const val KEY_ACTIVITY = "ticket_filter_activity"
    private const val KEY_ITEM = "ticket_filter_item"
    private const val KEY_STRICT_ALL = "ticket_strict_require_all"
    private const val KEY_DATA2_WEB_APP_URL = "data2_web_app_url"
    private const val KEY_SCHEDULE_RULES = "ticket_schedule_rules_json"
    private const val KEY_DARK_MODE = "app_dark_mode"

    const val CONDITION_PASSCODE = "1129"
    const val DEFAULT_WEB_APP_URL =
        "https://script.google.com/macros/s/AKfycbykPRnk68c1xVID43GU9H1imxWRR_oqvlLU3RzwMBe_ZMgKYJkvc-UltDk9pcXobuTj/exec"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getDateFilter(context: Context): String =
        prefs(context).getString(KEY_DATE, "all").orEmpty().ifBlank { "all" }

    fun setDateFilter(context: Context, value: String) {
        prefs(context).edit().putString(KEY_DATE, value).apply()
    }

    fun getTimeFilter(context: Context): String =
        prefs(context).getString(KEY_TIME, "all").orEmpty().ifBlank { "all" }

    fun setTimeFilter(context: Context, value: String) {
        prefs(context).edit().putString(KEY_TIME, value).apply()
    }

    fun getActivityFilter(context: Context): String =
        prefs(context).getString(KEY_ACTIVITY, "all").orEmpty().ifBlank { "all" }

    fun setActivityFilter(context: Context, value: String) {
        prefs(context).edit().putString(KEY_ACTIVITY, value).apply()
    }

    fun getItemFilter(context: Context): String =
        prefs(context).getString(KEY_ITEM, "all").orEmpty().ifBlank { "all" }

    fun setItemFilter(context: Context, value: String) {
        prefs(context).edit().putString(KEY_ITEM, value).apply()
    }

    fun isStrictRequireAll(context: Context): Boolean =
        prefs(context).getBoolean(KEY_STRICT_ALL, true)

    fun setStrictRequireAll(context: Context, strict: Boolean) {
        prefs(context).edit().putBoolean(KEY_STRICT_ALL, strict).apply()
    }

    fun getData2WebAppUrl(context: Context): String =
        prefs(context).getString(KEY_DATA2_WEB_APP_URL, DEFAULT_WEB_APP_URL)
            .orEmpty()
            .trim()
            .ifBlank { DEFAULT_WEB_APP_URL }

    fun setData2WebAppUrl(context: Context, url: String) {
        val cleaned = url.trim().ifBlank { DEFAULT_WEB_APP_URL }
        prefs(context).edit().putString(KEY_DATA2_WEB_APP_URL, cleaned).apply()
    }

    fun isDarkMode(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DARK_MODE, false)

    fun setDarkMode(context: Context, dark: Boolean) {
        prefs(context).edit().putBoolean(KEY_DARK_MODE, dark).apply()
    }

    fun generateRandomKey8(): String {
        val chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        return buildString(8) {
            repeat(8) {
                append(chars[kotlin.random.Random.nextInt(chars.length)])
            }
        }
    }

    fun getScheduleRules(context: Context): List<TicketScheduleRule> {
        val raw = prefs(context).getString(KEY_SCHEDULE_RULES, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                TicketScheduleRule(
                    id = obj.optString("id").ifBlank { generateRandomKey8() },
                    activity = obj.optString("activity", "all").ifBlank { "all" },
                    item = obj.optString("item", "all").ifBlank { "all" },
                    date = obj.optString("date", "all").ifBlank { "all" },
                    displayStartTime = obj.optString("displayStartTime", "00:00").ifBlank { "00:00" },
                    displayEndTime = obj.optString("displayEndTime", "23:59").ifBlank { "23:59" },
                    roundTime = obj.optString("roundTime", "all").ifBlank { "all" },
                    isEnabled = obj.optBoolean("isEnabled", true),
                    formActivityRow = obj.optInt("formActivityRow", 0)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveScheduleRules(context: Context, rules: List<TicketScheduleRule>) {
        val arr = JSONArray()
        rules.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("activity", r.activity)
                    put("item", r.item)
                    put("date", r.date)
                    put("displayStartTime", r.displayStartTime)
                    put("displayEndTime", r.displayEndTime)
                    put("roundTime", r.roundTime)
                    put("isEnabled", r.isEnabled)
                    put("formActivityRow", r.formActivityRow)
                }
            )
        }
        prefs(context).edit().putString(KEY_SCHEDULE_RULES, arr.toString()).apply()
    }

    const val APPS_SCRIPT_DATA2_SNIPPET = """function doPost(e) {
  try {
    var data = JSON.parse(e.postData.contents);

    // 1. บันทึก DATA2 (A=key, B=ID, C=ชื่อ, D='0เบอร์โทร) และอัปเดต data1 คอลัมน์ K = รับตั๋วรถ
    if (data.action === 'recordTicketPickup' || data.action === 'addToData2') {
      if (data.saveToData2 !== false && data.cardNumber) {
        var ssData2 = SpreadsheetApp.openById('1UG7LzrgneR8rmQluVGwc7oxKHtEy3IcqUvCGADdGVjo');
        var sheetData2 = ssData2.getSheetByName('DATA2');
        if (!sheetData2) {
          return ContentService.createTextOutput(JSON.stringify({ ok: false, error: 'ไม่พบปลายทางบันทึก' }))
            .setMimeType(ContentService.MimeType.JSON);
        }
        var phoneVal = String(data.phone || '').trim();
        if (phoneVal && phoneVal.charAt(0) === '0') {
          phoneVal = "'" + phoneVal;
        }
        sheetData2.appendRow([
          data.key || '',
          data.cardNumber || '',
          data.name || '',
          phoneVal
        ]);
      }

      if (data.bookingRow && Number(data.bookingRow) >= 2) {
        var ssData1 = SpreadsheetApp.openById('19HPPuaWXnKpUTauO1C6kD0r2z4QrlRZweFvX9lruhKI');
        var sheetData1 = ssData1.getSheetByName('data1');
        if (sheetData1) {
          var targetRow = Number(data.bookingRow);
          var expectedName = String(data.bookingName || data.name || '').trim();
          var rowName = String(sheetData1.getRange(targetRow, 4).getValue() || '').trim();
          if (expectedName && rowName !== expectedName) {
            var lastRow = sheetData1.getLastRow();
            if (lastRow >= 2) {
              var names = sheetData1.getRange(2, 4, lastRow - 1, 1).getValues();
              for (var i = 0; i < names.length; i++) {
                if (String(names[i][0] || '').trim() === expectedName) {
                  targetRow = i + 2;
                  break;
                }
              }
            }
          }
          if (data.updateColC !== false && data.cardNumber) {
            sheetData1.getRange(targetRow, 3).setValue(String(data.cardNumber).trim());
          }
          sheetData1.getRange(targetRow, 11).setValue(data.colKValue || 'รับตั๋วรถ');
        }
      }

      return ContentService.createTextOutput(JSON.stringify({ ok: true }))
        .setMimeType(ContentService.MimeType.JSON);
    }

    // 2. อัปเดตวันที่และเวลาใน FormActivity
    if (data.action === 'updateFormActivity' && data.row && Number(data.row) >= 2) {
      var ssForm = SpreadsheetApp.openById('19HPPuaWXnKpUTauO1C6kD0r2z4QrlRZweFvX9lruhKI');
      var sheetForm = ssForm.getSheetByName('FormActivity');
      if (sheetForm) {
        var headers = sheetForm.getRange(1, 1, 1, sheetForm.getLastColumn()).getValues()[0];
        for (var c = 0; c < headers.length; c++) {
          var h = String(headers[c] || '').toLowerCase();
          if (data.date && (h.indexOf('วัน') >= 0 || h.indexOf('date') >= 0)) {
            sheetForm.getRange(Number(data.row), c + 1).setValue(data.date);
          }
          if (data.time && (h.indexOf('เวลา') >= 0 || h.indexOf('time') >= 0 || h.indexOf('รอบ') >= 0)) {
            sheetForm.getRange(Number(data.row), c + 1).setValue(data.time);
          }
        }
      }
      return ContentService.createTextOutput(JSON.stringify({ ok: true }))
        .setMimeType(ContentService.MimeType.JSON);
    }

    // 3. อัปเดตสถานะแชตเดิม (FormData)
    if (data.action === 'updateSentStatus' && data.row) {
      var sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName('FormData');
      if (sheet) sheet.getRange(data.row, 10).setValue('ส่งข้อความแล้ว');
      return ContentService.createTextOutput(JSON.stringify({ ok: true }))
        .setMimeType(ContentService.MimeType.JSON);
    }

    return ContentService.createTextOutput(JSON.stringify({ ok: false, error: 'ไม่พบคำสั่ง: ' + data.action }))
      .setMimeType(ContentService.MimeType.JSON);
  } catch (err) {
    return ContentService.createTextOutput(JSON.stringify({ ok: false, error: err.toString() }))
      .setMimeType(ContentService.MimeType.JSON);
  }
}"""
}
