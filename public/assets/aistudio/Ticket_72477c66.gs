/***********************
 * Ticket.gs
 * ฟังก์ชันจากโค้ดที่ 2 (ตั๋วรถ + FormActivity)
 * ถูกเรียกจาก doPost หลักใน Code.gs
 * คืนค่า null ถ้า action ไม่ใช่ของไฟล์นี้
 ***********************/
const TICKET_CONFIG = {
  DATA2_SHEET_ID: "1UG7LzrgneR8rmQluVGwc7oxKHtEy3IcqUvCGADdGVjo",
  DATA1_SHEET_ID: "19HPPuaWXnKpUTauO1C6kD0r2z4QrlRZweFvX9lruhKI"
};

function ticketJson_(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}

function handleTicketActions(data) {
  try {
    // 1. บันทึก DATA2 (A=key, B=ID, C=ชื่อ, D='0เบอร์โทร) และอัปเดต data1 คอลัมน์ K = รับตั๋วรถ
    if (data.action === 'recordTicketPickup' || data.action === 'addToData2') {
      if (data.saveToData2 !== false && data.cardNumber) {
        var ssData2 = SpreadsheetApp.openById(TICKET_CONFIG.DATA2_SHEET_ID);
        var sheetData2 = ssData2.getSheetByName('DATA2');
        if (!sheetData2) {
          return ticketJson_({ ok: false, error: 'ไม่พบปลายทางบันทึก' });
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
        var ssData1 = SpreadsheetApp.openById(TICKET_CONFIG.DATA1_SHEET_ID);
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

      return ticketJson_({ ok: true });
    }

    // 2. อัปเดตวันที่และเวลาใน FormActivity
    if (data.action === 'updateFormActivity' && data.row && Number(data.row) >= 2) {
      var ssForm = SpreadsheetApp.openById(TICKET_CONFIG.DATA1_SHEET_ID);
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
      return ticketJson_({ ok: true });
    }

    // ไม่ใช่คำสั่งของไฟล์นี้ ให้ doPost หลักจัดการต่อ
    return null;
  } catch (err) {
    return ticketJson_({ ok: false, error: err.toString() });
  }
}
