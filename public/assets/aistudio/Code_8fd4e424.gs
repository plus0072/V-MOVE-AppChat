/***********************
 * CONFIGURATION: ส่วนตั้งค่าหลัก
 ***********************/
const CONFIG = {
  SHEET_ID: "1XicHQ7p4mcYo-CJvKQFymqyXrMUOP68XaUD78PyqPe0",
  BOOKING_SHEET_ID: "19HPPuaWXnKpUTauO1C6kD0r2z4QrlRZweFvX9lruhKI",
  SHEETS: {
    FORM: "FormData",
    BOOKING: "data1",
    ACTIVITY: "Activity",
    USERS: "LineUsers",
    CHATS: "LineChats"
  },
  // เก็บ token ใน Project Settings > Script Properties ชื่อ LINE_ACCESS_TOKEN
  get LINE_ACCESS_TOKEN() {
    return PropertiesService.getScriptProperties().getProperty('LINE_ACCESS_TOKEN') || "";
  }
};

function doGet(e) {
  const mode = e && e.parameter ? e.parameter.mode : "";
  if (mode === 'activity') return handleGetActivities();
  if (mode === 'search') return handleSearch(e.parameter.phone);

  return HtmlService.createTemplateFromFile('index').evaluate()
    .addMetaTag('viewport', 'width=device-width, initial-scale=1')
    .setXFrameOptionsMode(HtmlService.XFrameOptionsMode.ALLOWALL);
}

/**
 * ฟังก์ชัน doPost ตัวหลักตัวเดียว (รวมทุกการทำงานไว้ที่เดียว ไม่ซ้ำซ้อน)
 */
function doPost(e) {
  const lock = LockService.getScriptLock();
  lock.tryLock(15000);

  try {
    const rawContents = e && e.postData ? e.postData.contents : "{}";
    const data = JSON.parse(rawContents);

    // ข้อมูลจากส่วนขยาย LINE UserID Extractor (โค้ดอยู่ในไฟล์ UserIdSync)
    if (data.token !== undefined && Array.isArray(data.items)) {
      return handleUserIdSync(data);
    }

    // 1. กรณีเป็น LINE Webhook (มี events จาก LINE)
    if (data.events && Array.isArray(data.events)) {
      handleLineWebhook(data);
      return jsonResponse({ ok: true });
    }

    // ===== คำสั่งจากไฟล์ Ticket.gs (recordTicketPickup / addToData2 / updateFormActivity) =====
    const ticketResult = handleTicketActions(data);
    if (ticketResult) return ticketResult;
    // ======================================================================================

    const action = data.action;

    // 2. กรณีส่งข้อความผ่าน LINE Push API โดยตรง
    if (action === 'sendLineMessage') {
      const ssForm = SpreadsheetApp.openById(CONFIG.SHEET_ID);
      const sheetForm = ssForm.getSheetByName(CONFIG.SHEETS.FORM);
      const res = UrlFetchApp.fetch('https://api.line.me/v2/bot/message/push', {
        method: 'post',
        contentType: 'application/json',
        headers: { 'Authorization': 'Bearer ' + CONFIG.LINE_ACCESS_TOKEN },
        payload: JSON.stringify({
          to: data.userId,
          messages: [{ type: 'text', text: data.message }]
        }),
        muteHttpExceptions: true
      });
      if (res.getResponseCode() === 200) {
        if (data.row && sheetForm) {
          sheetForm.getRange(Number(data.row), 10).setValue('ส่งข้อความแล้ว');
        }
        return jsonResponse({ ok: true });
      }
      return jsonResponse({ ok: false, error: res.getContentText() });
    }

    // 3. กรณีกด "คัดลอก & ส่งแชท" จากหน้าเว็บ -> อัปเดต FormData และบันทึกลง data1
    if (action === "updateSentStatus" || action === "syncAll") {
      const ssForm = SpreadsheetApp.openById(CONFIG.SHEET_ID);
      const sheetFormData = ssForm.getSheetByName(CONFIG.SHEETS.FORM);

      const ssBooking = SpreadsheetApp.openById(CONFIG.BOOKING_SHEET_ID);
      const sheetData1 = ssBooking.getSheetByName(CONFIG.SHEETS.BOOKING);

      const rowIndex = Number(data.row);
      const record = data.record || data.bookingData || {};

      // อัปเดตสถานะกลับไปยัง FormData (คอลัมน์ J / ลำดับที่ 10)
      if (rowIndex && rowIndex > 1 && sheetFormData) {
        sheetFormData.getRange(rowIndex, 10).setValue("ส่งข้อความแล้ว");
      }

      // บันทึกข้อมูลลงใน "data1"
      if (sheetData1) {
        const randomKey = generateRandomKey();
        const now = new Date();

        // แปลงวันที่เป็น พ.ศ. (dd/mm/yyyy)
        const day = Utilities.formatDate(now, "GMT+7", "dd");
        const month = Utilities.formatDate(now, "GMT+7", "MM");
        const yearBE = parseInt(Utilities.formatDate(now, "GMT+7", "yyyy"), 10) + 543;
        const formattedDateBE = `${day}/${month}/${yearBE}`;

        // จัดการเบอร์โทร (I) - เพิ่มเลข 0 และใช้ ' นำหน้าเพื่อป้องกัน Sheet ตัดเลข 0
        let phone = String(record.phone2 || record.phone || "").replace(/\D/g, '');
        if (phone && !phone.startsWith("0")) {
          phone = "0" + phone;
        }
        const finalPhone = phone ? "'" + phone : "";

        // เตรียมอาเรย์ข้อมูลตามโครงสร้างคอลัมน์ A-O (15 คอลัมน์)
        const newRow = new Array(15).fill("");
        newRow[0] = randomKey;                                     // A: Key
        newRow[1] = formattedDateBE;                               // B: วันที่ (พ.ศ.)
        newRow[3] = record.inputName || record.name || "-";        // D: ชื่อลูกค้า
        newRow[4] = record.activity || "-";                        // E: กิจกรรม
        newRow[6] = record.item || "-";                            // G: รายการ
        newRow[7] = 1;                                             // H: จำนวน
        newRow[8] = finalPhone;                                    // I: เบอร์โทรศัพท์
        newRow[14] = record.travelTime || record.departure || "-"; // O: เวลาเดินทาง

        sheetData1.appendRow(newRow);
      }

      return jsonResponse({ ok: true, message: "Status Updated and Saved to data1" });
    }

    // 4. กรณีส่งแบบฟอร์มลงทะเบียนใหม่
    if (data.userId || data.inputName) {
      return handleFormSubmit(data);
    }

    return jsonResponse({ ok: false, error: "Invalid Action" });
  } catch (err) {
    return jsonResponse({ ok: false, error: err.toString() });
  } finally {
    lock.releaseLock();
  }
}

// ฟังก์ชันสุ่มรหัส 8 หลัก
function generateRandomKey() {
  const chars = 'abcdef0123456789';
  let result = '';
  for (let i = 0; i < 8; i++) {
    result += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  return result;
}

function doOptions(e) {
  return ContentService.createTextOutput("").setMimeType(ContentService.MimeType.TEXT);
}

/**
 * ฟังก์ชันจัดการบันทึกแบบฟอร์ม
 */
function handleFormSubmit(data) {
  const ss = SpreadsheetApp.openById(CONFIG.SHEET_ID);

  // บันทึกลง FormData
  const shForm = getOrCreateSheet(ss, CONFIG.SHEETS.FORM);
  shForm.appendRow([
    new Date(),
    data.userId || "",
    data.displayName || "",
    data.profilename || "",
    data.inputName || "",
    data.phone ? "'" + data.phone : "",
    data.activity || "",
    data.item || "",
    data.travelTime || "",
    "รอดำเนินการ"
  ]);

  // อัปเดตข้อมูลผู้ใช้งาน (LineUsers)
  updateLineUser(ss, {
    userId: data.userId,
    displayName: data.displayName,
    pictureUrl: data.profilename || "",
    statusMessage: "Form User"
  });

  // บันทึกประวัติการส่งฟอร์ม (LineChats)
  const shChats = getOrCreateSheet(ss, CONFIG.SHEETS.CHATS);
  shChats.appendRow([
    new Date(),
    data.userId,
    data.displayName,
    "FORM",
    "ส่งแบบฟอร์ม: " + data.activity
  ]);

  return jsonResponse({ success: true, message: "บันทึกสำเร็จ" });
}

/**
 * จัดการ LINE Webhook (แชทปกติ) บันทึกลง USERS และ CHATS
 */
function handleLineWebhook(body) {
  const ss = SpreadsheetApp.openById(CONFIG.SHEET_ID);
  body.events.forEach(ev => {
    const userId = ev.source?.userId;
    if (!userId) return;

    const profile = getLineProfile(userId);
    const displayName = profile.displayName || "Unknown";
    const msgType = ev.message?.type || "event";
    const msgText = ev.message?.text || "non-text";

    const shChats = getOrCreateSheet(ss, CONFIG.SHEETS.CHATS);
    shChats.appendRow([new Date(), userId, displayName, msgType, msgText]);

    updateLineUser(ss, {
      userId: userId,
      displayName: displayName,
      pictureUrl: profile.pictureUrl,
      statusMessage: profile.statusMessage
    });
  });
}

function updateLineUser(ss, data) {
  const sheet = getOrCreateSheet(ss, CONFIG.SHEETS.USERS);
  const values = sheet.getDataRange().getValues();
  let foundRow = -1;
  for (let i = 1; i < values.length; i++) {
    if (values[i][0] === data.userId) { foundRow = i + 1; break; }
  }
  const rowData = [data.userId, data.displayName, data.pictureUrl || "", data.statusMessage || "", new Date()];
  if (foundRow > 0) {
    sheet.getRange(foundRow, 1, 1, rowData.length).setValues([rowData]);
  } else {
    sheet.appendRow(rowData);
  }
}

function getOrCreateSheet(ss, name) {
  let sheet = ss.getSheetByName(name) || ss.insertSheet(name);
  if (sheet.getLastRow() === 0) {
    if (name === CONFIG.SHEETS.FORM) {
      sheet.appendRow(['Timestamp', 'User ID', 'Display Name', 'Profile URL', 'Full Name', 'Phone', 'Activity', 'Item', 'Time', 'Status']);
    } else if (name === CONFIG.SHEETS.USERS) {
      sheet.appendRow(['userId', 'displayName', 'pictureUrl', 'statusMessage', 'lastUpdated']);
    } else if (name === CONFIG.SHEETS.CHATS) {
      sheet.appendRow(['timestamp', 'userId', 'displayName', 'type', 'message']);
    }
  }
  return sheet;
}

function getLineProfile(userId) {
  const url = "https://api.line.me/v2/bot/profile/" + userId;
  try {
    const res = UrlFetchApp.fetch(url, {
      headers: { "Authorization": "Bearer " + CONFIG.LINE_ACCESS_TOKEN },
      muteHttpExceptions: true
    });
    return res.getResponseCode() === 200 ? JSON.parse(res.getContentText()) : {};
  } catch (e) { return {}; }
}

function jsonResponse(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj)).setMimeType(ContentService.MimeType.JSON);
}
