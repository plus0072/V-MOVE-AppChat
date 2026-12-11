package com.example.util

import android.content.Context

enum class LineSendMode(val label: String) {
    DIRECT_API("ส่งตรงผ่าน LINE API (Token)"),
    APPS_SCRIPT("ส่งผ่าน Google Apps Script")
}

object LineSendPrefs {
    private const val PREFS_NAME = "vmove_line_send_prefs"
    private const val KEY_SEND_MODE = "line_send_mode"
    private const val KEY_CHANNEL_TOKEN = "line_channel_access_token"
    private const val KEY_AUTO_SEND_NEW = "auto_send_new_records"
    private const val KEY_SHOW_AUTO_SEND_BUTTON = "show_auto_send_button"
    private const val KEY_LINE_OA_BOT_ID = "line_oa_bot_id"

    const val DEFAULT_LINE_OA_BOT_ID = "U1493af586ce5fffff576c985740b71b9"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSendMode(context: Context): LineSendMode {
        val raw = prefs(context).getString(KEY_SEND_MODE, LineSendMode.DIRECT_API.name)
        return LineSendMode.entries.find { it.name == raw } ?: LineSendMode.DIRECT_API
    }

    fun setSendMode(context: Context, mode: LineSendMode) {
        prefs(context).edit().putString(KEY_SEND_MODE, mode.name).apply()
    }

    fun getChannelAccessToken(context: Context): String =
        prefs(context).getString(KEY_CHANNEL_TOKEN, "").orEmpty().trim()

    fun setChannelAccessToken(context: Context, token: String) {
        prefs(context).edit().putString(KEY_CHANNEL_TOKEN, token.trim()).apply()
    }

    fun isAutoSendNewEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_AUTO_SEND_NEW, false)

    fun setAutoSendNewEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_AUTO_SEND_NEW, enabled).apply()
    }

    fun isShowAutoSendButtonEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SHOW_AUTO_SEND_BUTTON, false)

    fun setShowAutoSendButtonEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_SHOW_AUTO_SEND_BUTTON, enabled).apply()
    }

    fun normalizeLineOaBotId(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return DEFAULT_LINE_OA_BOT_ID
        val extracted = Regex("chat\\.line\\.biz/([^/?#]+)").find(trimmed)?.groupValues?.getOrNull(1)
        return (extracted ?: trimmed).trim().ifBlank { DEFAULT_LINE_OA_BOT_ID }
    }

    fun getLineOaBotId(context: Context): String {
        val raw = prefs(context).getString(KEY_LINE_OA_BOT_ID, DEFAULT_LINE_OA_BOT_ID).orEmpty()
        return normalizeLineOaBotId(raw)
    }

    fun setLineOaBotId(context: Context, rawId: String): String {
        val normalized = normalizeLineOaBotId(rawId)
        prefs(context).edit().putString(KEY_LINE_OA_BOT_ID, normalized).apply()
        return normalized
    }

    fun isConfiguredForAutoSend(context: Context): Boolean {
        return when (getSendMode(context)) {
            LineSendMode.DIRECT_API -> getChannelAccessToken(context).isNotBlank()
            LineSendMode.APPS_SCRIPT -> true
        }
    }

    const val APPS_SCRIPT_SNIPPET = """// เพิ่มลงใน Google Apps Script (doPost) ของชีต FormData
function doPost(e) {
  var data = JSON.parse(e.postData.contents);
  var sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName('FormData');

  if (data.action === 'sendLineMessage') {
    var token = 'ใส่_CHANNEL_ACCESS_TOKEN_ของคุณที่นี่';
    var res = UrlFetchApp.fetch('https://api.line.me/v2/bot/message/push', {
      method: 'post',
      contentType: 'application/json',
      headers: { 'Authorization': 'Bearer ' + token },
      payload: JSON.stringify({
        to: data.userId,
        messages: [{ type: 'text', text: data.message }]
      }),
      muteHttpExceptions: true
    });
    if (res.getResponseCode() === 200) {
      sheet.getRange(data.row, 10).setValue('ส่งข้อความแล้ว');
      return ContentService.createTextOutput(JSON.stringify({ ok: true })).setMimeType(ContentService.MimeType.JSON);
    }
    return ContentService.createTextOutput(JSON.stringify({ ok: false, error: res.getContentText() })).setMimeType(ContentService.MimeType.JSON);
  }

  if (data.action === 'updateSentStatus') {
    sheet.getRange(data.row, 10).setValue('ส่งข้อความแล้ว');
    return ContentService.createTextOutput(JSON.stringify({ ok: true })).setMimeType(ContentService.MimeType.JSON);
  }
}"""
}
