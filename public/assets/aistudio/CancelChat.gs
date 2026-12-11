/***********************
 * CancelChat.gs
 * ไฟล์แยกสำหรับจัดการปุ่ม "ยกเลิก" / "ยกเลิกข้อความ" จากแอพ V-MOVE Chat
 * ถูกเรียกจาก doPost หลักใน Code.gs (ไม่กระทบฟังก์ชันเดิมและ LIFF)
 * คืนค่า null ถ้า action ไม่ใช่ของไฟล์นี้
 ***********************/
const CANCEL_CHAT_CONFIG = {
  FORM_SHEET_ID: "1XicHQ7p4mcYo-CJvKQFymqyXrMUOP68XaUD78PyqPe0",
  BOOKING_SHEET_ID: "19HPPuaWXnKpUTauO1C6kD0r2z4QrlRZweFvX9lruhKI",
  FORM_SHEET_NAME: "FormData",
  BOOKING_SHEET_NAME: "data1",
  CHATS_SHEET_NAME: "LineChats"
};

function cancelChatJson_(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}

function cancelChatNormalizePhone_(v) {
  var p = String(v == null ? "" : v).replace(/\D/g, "");
  if (p.length === 9) p = "0" + p;
  return p;
}

function cancelChatNormText_(v) {
  return String(v == null ? "" : v).trim().replace(/\s+/g, " ").toLowerCase();
}

function cancelSingleRecordInSheets_(sheetForm, sheetData1, sheetChats, itemData) {
  var record = itemData.record || itemData || {};
  var rowIndex = Number(itemData.row || record.sheetRow || 0);
  var hintData1Row = Number(itemData.data1Row || 0);
  var targetUserId = String(record.userId || itemData.userId || "").trim();
  var targetName = String(record.inputName || record.name || itemData.inputName || "").trim();
  var targetAct = String(record.activity || itemData.activity || "").trim();
  var targetItem = String(record.item || itemData.item || "").trim();
  var targetPhone = cancelChatNormalizePhone_(record.phone2 || record.phone || itemData.phone || "");
  var targetTime = String(record.travelTime || record.departure || itemData.travelTime || "").trim();

  // 1. อัปเดตสถานะในชีต FormData คอลัมน์ J (คอลัมน์ 10) เป็น "ยกเลิกแล้ว"
  var formUpdated = false;
  if (sheetForm && sheetForm.getLastRow() >= 2) {
    var formLastRow = sheetForm.getLastRow();
    var resolvedFormRow = 0;

    if (rowIndex >= 2 && rowIndex <= formLastRow) {
      var rowVals = sheetForm.getRange(rowIndex, 1, 1, 10).getValues()[0];
      var rowUid = String(rowVals[1] || "").trim();
      var rowInputName = String(rowVals[4] || "").trim();
      var rowAct = String(rowVals[6] || "").trim();
      var nameMatches = !targetName || cancelChatNormText_(rowInputName) === cancelChatNormText_(targetName);
      var uidMatches = !targetUserId || rowUid === targetUserId;
      var actMatches = !targetAct || cancelChatNormText_(rowAct) === cancelChatNormText_(targetAct);
      if ((uidMatches && nameMatches) || (nameMatches && actMatches)) {
        resolvedFormRow = rowIndex;
      }
    }

    if (!resolvedFormRow) {
      var allForm = sheetForm.getRange(1, 1, formLastRow, 10).getValues();
      for (var f = allForm.length - 1; f >= 1; f--) {
        var fUid = String(allForm[f][1] || "").trim();
        var fName = String(allForm[f][4] || "").trim();
        var fAct = String(allForm[f][6] || "").trim();
        var fItem = String(allForm[f][7] || "").trim();
        if (
          (!targetUserId || fUid === targetUserId) &&
          cancelChatNormText_(fName) === cancelChatNormText_(targetName) &&
          cancelChatNormText_(fAct) === cancelChatNormText_(targetAct) &&
          cancelChatNormText_(fItem) === cancelChatNormText_(targetItem)
        ) {
          resolvedFormRow = f + 1;
          break;
        }
      }
    }

    if (resolvedFormRow >= 2) {
      var currentStatus = String(sheetForm.getRange(resolvedFormRow, 10).getValue() || "").trim();
      if (currentStatus !== "ยกเลิกแล้ว") {
        sheetForm.getRange(resolvedFormRow, 10).setValue("ยกเลิกแล้ว");
      }
      formUpdated = true;
    }
  }

  // 2. ค้นหาแถวที่ตรงกันในชีต data1 และปรับ:
  //    คอลัมน์ H (8)  = 0
  //    คอลัมน์ J (10) = "ยกเลิกการจอง"
  //    คอลัมน์ M (13) = 1
  var data1Updated = false;
  var matchedData1Row = 0;

  if (sheetData1 && sheetData1.getLastRow() >= 2) {
    var lastD1Row = sheetData1.getLastRow();
    var normTargetName = cancelChatNormText_(targetName);
    var normTargetAct = cancelChatNormText_(targetAct);
    var normTargetItem = cancelChatNormText_(targetItem);
    var normTargetTime = cancelChatNormText_(targetTime);

    var bestRow = 0;

    // 2.1 ถ้าแอพส่ง data1Row มาด้วย ให้ตรวจสอบแถวนั้นก่อนเพื่อความแม่นยำและรวดเร็ว
    if (hintData1Row >= 2 && hintData1Row <= lastD1Row) {
      var hintVals = sheetData1.getRange(hintData1Row, 1, 1, 15).getValues()[0];
      var hName = cancelChatNormText_(hintVals[3]);
      var hAct = cancelChatNormText_(hintVals[4]);
      var hItem = cancelChatNormText_(hintVals[6]);
      var hAmount = Number(hintVals[7] || 0);
      var hColJ = String(hintVals[9] || "").trim();
      if (
        hName === normTargetName &&
        hAct === normTargetAct &&
        hItem === normTargetItem &&
        !(hColJ === "ยกเลิกการจอง" && hAmount === 0)
      ) {
        bestRow = hintData1Row;
      }
    }

    // 2.2 ถ้ายังไม่ได้แถว ให้ค้นหาจากล่างขึ้นบนใน data1
    if (!bestRow) {
      var lastD1Col = Math.max(sheetData1.getLastColumn(), 15);
      var d1Values = sheetData1.getRange(1, 1, lastD1Row, lastD1Col).getValues();
      var bestScore = -1;

      for (var r = d1Values.length - 1; r >= 1; r--) {
        var dName = cancelChatNormText_(d1Values[r][3]);         // D: ชื่อลูกค้า
        var dAct = cancelChatNormText_(d1Values[r][4]);          // E: กิจกรรม
        var dItem = cancelChatNormText_(d1Values[r][6]);         // G: รายการ
        var dAmount = Number(d1Values[r][7] || 0);               // H: จำนวน
        var dPhone = cancelChatNormalizePhone_(d1Values[r][8]);  // I: เบอร์โทร
        var dColJ = String(d1Values[r][9] || "").trim();         // J: สถานะยกเลิก
        var dTime = cancelChatNormText_(d1Values[r][14]);        // O: เวลาเดินทาง

        if (dName !== normTargetName || dAct !== normTargetAct || dItem !== normTargetItem) {
          continue;
        }

        if (dColJ === "ยกเลิกการจอง" && dAmount === 0) {
          continue;
        }

        var score = 1;
        if (targetPhone && dPhone && targetPhone === dPhone) score += 4;
        if (normTargetTime && dTime && normTargetTime === dTime) score += 2;
        if (dAmount > 0) score += 1;

        if (score > bestScore) {
          bestScore = score;
          bestRow = r + 1;
          if (score >= 8) break;
        }
      }
    }

    if (bestRow >= 2) {
      sheetData1.getRange(bestRow, 8).setValue(0);                // H: ปรับเป็นเลข 0
      sheetData1.getRange(bestRow, 10).setValue("ยกเลิกการจอง"); // J: เติมข้อความ "ยกเลิกการจอง"
      sheetData1.getRange(bestRow, 13).setValue(1);               // M: เติมเลข 1
      data1Updated = true;
      matchedData1Row = bestRow;
    }
  }

  // 3. บันทึก Log ใน LineChats (ถ้ามีชีต)
  if (sheetChats) {
    sheetChats.appendRow([
      new Date(),
      targetUserId,
      String(record.displayName || "").trim(),
      "CANCEL_CHAT",
      "ยกเลิกข้อความ: " + targetName + " (" + targetAct + " - " + targetItem + ")"
    ]);
  }

  return {
    recordId: String(record.recordId || ""),
    formUpdated: formUpdated,
    data1Updated: data1Updated,
    data1Row: matchedData1Row
  };
}

/**
 * เรียกใช้ใน doPost(e) ของ Code.gs ต่อจาก handleTicketActions(data)
 *   if (typeof handleCancelChatActions === 'function') {
 *     const cancelChatResult = handleCancelChatActions(data);
 *     if (cancelChatResult) return cancelChatResult;
 *   }
 */
function handleCancelChatActions(data) {
  if (!data || (data.action !== "cancelSentChat" && data.action !== "cancelSentChatBatch")) {
    return null;
  }

  try {
    var ssForm = SpreadsheetApp.openById(CANCEL_CHAT_CONFIG.FORM_SHEET_ID);
    var sheetForm = ssForm.getSheetByName(CANCEL_CHAT_CONFIG.FORM_SHEET_NAME);
    var sheetChats = ssForm.getSheetByName(CANCEL_CHAT_CONFIG.CHATS_SHEET_NAME);

    var sheetData1 = null;
    if (CANCEL_CHAT_CONFIG.BOOKING_SHEET_ID) {
      var ssBooking = SpreadsheetApp.openById(CANCEL_CHAT_CONFIG.BOOKING_SHEET_ID);
      sheetData1 = ssBooking.getSheetByName(CANCEL_CHAT_CONFIG.BOOKING_SHEET_NAME);
    }

    if (data.action === "cancelSentChatBatch") {
      var records = Array.isArray(data.records) ? data.records : [];
      var data1UpdatedCount = 0;
      var formUpdatedCount = 0;
      var updatedIds = [];

      for (var i = 0; i < records.length; i++) {
        var res = cancelSingleRecordInSheets_(sheetForm, sheetData1, sheetChats, { record: records[i] });
        if (res.formUpdated) formUpdatedCount++;
        if (res.data1Updated) data1UpdatedCount++;
        if (res.recordId) updatedIds.push(res.recordId);
      }
      SpreadsheetApp.flush();

      return cancelChatJson_({
        ok: true,
        processedCount: records.length,
        formUpdatedCount: formUpdatedCount,
        data1UpdatedCount: data1UpdatedCount,
        updatedRecordIds: updatedIds,
        message: "ปรับข้อมูลยกเลิกใน data1 สำเร็จ " + data1UpdatedCount + "/" + records.length + " รายการ"
      });
    }

    var singleRes = cancelSingleRecordInSheets_(sheetForm, sheetData1, sheetChats, data);
    SpreadsheetApp.flush();

    return cancelChatJson_({
      ok: true,
      formUpdated: singleRes.formUpdated,
      data1Updated: singleRes.data1Updated,
      data1Row: singleRes.data1Row,
      message: singleRes.data1Updated
        ? "ปรับข้อมูลยกเลิกใน data1 เรียบร้อยแล้ว"
        : "อัปเดตสถานะยกเลิกแล้ว (ไม่พบแถวที่ค้างใน data1)"
    });
  } catch (err) {
    return cancelChatJson_({ ok: false, error: err.toString() });
  }
}
