/***********************
 * Code.gs — ไฟล์หลัก (ทำงานร่วมกับ Ticket.gs)
 * มีฟังก์ชัน doPost(e) เพียงตัวเดียวในโปรเจกต์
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

const STATUS_SENT = "ส่งข้อความแล้ว";
const STATUS_CANCELLED = "ยกเลิกแล้ว";

const APP_VERSION = "2026-12-10-c"; // ใช้เช็กว่า Web App ที่ Deploy อยู่เป็นโค้ดล่าสุดหรือยัง (เปิด ?mode=ping)

function doGet(e) {
  const mode = e && e.parameter ? e.parameter.mode : "";
  const cb = e && e.parameter ? e.parameter.callback : "";
  let out = null;

  try {
    if (mode === 'ping') out = jsonResponse({ ok: true, version: APP_VERSION });
    else if (mode === 'activity') out = handleGetActivities();
    else if (mode === 'search') out = handleSearch(e.parameter.phone);
    else if (mode === 'mybookings') out = handleGetMyBookings(e.parameter.userId, e.parameter.phone);
  } catch (err) {
    out = jsonResponse({ ok: false, error: String(err) });
  }

  // โหมดข้อมูล (mode=...) ต้องคืนค่าเสมอ ห้ามปล่อยว่าง
  if (mode && !out && mode !== 'page') {
    out = jsonResponse({ ok: false, error: "unknown mode: " + mode });
  }
  if (out) return wrapJsonp_(out, cb);

  return HtmlService.createTemplateFromFile('index').evaluate()
    .addMetaTag('viewport', 'width=device-width, initial-scale=1')
    .setXFrameOptionsMode(HtmlService.XFrameOptionsMode.ALLOWALL);
}

/** ทดสอบในตัวแก้ไข (กด Run แล้วดู Execution log) โดยไม่ต้องผ่านการ Deploy */
function testDoGet() {
  const uid = "U55af17c55752822e2b52546eec6adc94";
  const r = doGet({ parameter: { mode: "mybookings", userId: uid } });
  const text = r.getContent();
  console.log("ความยาวผลลัพธ์ " + text.length + " ตัวอักษร");
  console.log(text.slice(0, 1500));
}

// ฝั่งหน้าเว็บมีตัวสำรอง JSONP (ส่ง callback=...) ต้องห่อผลลัพธ์เป็น callback(...) ไม่งั้นโหลดไม่ได้
function wrapJsonp_(output, cb) {
  if (!cb || !/^[A-Za-z_$][\w$.]*$/.test(cb)) return output;
  return ContentService.createTextOutput(cb + "(" + output.getContent() + ")")
    .setMimeType(ContentService.MimeType.JAVASCRIPT);
}

// เบอร์โทร: เหลือแต่ตัวเลข และเติม 0 หน้าเบอร์ที่ถูกชีตตัดเลข 0 ทิ้ง (9 หลัก -> 10 หลัก)
function normalizePhone_(v) {
  let p = String(v == null ? "" : v).replace(/\D/g, "");
  if (p.length === 9) p = "0" + p;
  return p;
}

// เพิ่มแถวท้ายชีตแบบรู้แถวที่เขียนแน่นอน: หาแถวสุดท้ายจากคอลัมน์ A (ไม่ถูกสูตรคอลัมน์อื่นหลอก)
// textCols = คอลัมน์ที่ต้องเป็นข้อความล้วน (เช่น เบอร์โทร) ตั้งรูปแบบ @ ก่อนเขียน เลข 0 หน้าจึงไม่หาย
function appendRowSmart_(sheet, values, textCols) {
  const maxRows = sheet.getMaxRows();
  const colA = sheet.getRange(1, 1, maxRows, 1).getValues();
  let last = 0;
  for (let i = colA.length - 1; i >= 0; i--) {
    if (colA[i][0] !== "" && colA[i][0] !== null) { last = i + 1; break; }
  }
  const row = last + 1;
  if (row > maxRows) sheet.insertRowsAfter(maxRows, 1);
  (textCols || []).forEach(function (c) { sheet.getRange(row, c).setNumberFormat('@'); });
  sheet.getRange(row, 1, 1, values.length).setValues([values]);
  return row;
}

/**
 * ฟังก์ชัน doPost ตัวหลักตัวเดียว (เรียก handleTicketActions จาก Ticket.gs ก่อน)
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

    // ===== เรียกคำสั่งจากไฟล์ Ticket.gs (recordTicketPickup / addToData2 / updateFormActivity) =====
    if (typeof handleTicketActions === 'function') {
      const ticketResult = handleTicketActions(data);
      if (ticketResult) return ticketResult;
    }
    // ============================================================================================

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

    // 3. กรณีกด "คัดลอก & ส่งแชท" -> อัปเดต FormData (คอลัมน์ 10) และบันทึกลง data1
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

        // เตรียมอาเรย์ข้อมูลตามโครงสร้างคอลัมน์ A-O (15 คอลัมน์)
        const newRow = new Array(15).fill("");
        newRow[0] = randomKey;                                     // A: Key
        newRow[1] = formattedDateBE;                               // B: วันที่ (พ.ศ.)
        newRow[3] = record.inputName || record.name || "-";        // D: ชื่อลูกค้า
        newRow[4] = record.activity || "-";                        // E: กิจกรรม
        newRow[6] = record.item || "-";                            // G: รายการ
        newRow[7] = 1;                                             // H: จำนวน
        newRow[8] = phone;                                         // I: เบอร์โทรศัพท์
        newRow[14] = record.travelTime || record.departure || "-"; // O: เวลาเดินทาง

        appendRowSmart_(sheetData1, newRow, [9]); // I: เบอร์โทร (ข้อความล้วน)
      }

      return jsonResponse({ ok: true, message: "Status Updated and Saved to data1" });
    }


    // 3.5 กรณีกดยกเลิกรายการจากหน้า LIFF
    if (action === "cancelBooking") {
      return handleCancelBooking(data);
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



function handleFormSubmit(data) {
  const ss = SpreadsheetApp.openById(CONFIG.SHEET_ID);

  const shForm = getOrCreateSheet(ss, CONFIG.SHEETS.FORM);
  appendRowSmart_(shForm, [
    new Date(),
    data.userId || "",
    data.displayName || "",
    data.profilename || "",
    data.inputName || "",
    normalizePhone_(data.phone),
    data.activity || "",
    data.item || "",
    data.travelTime || "",
    "รอดำเนินการ"
  ], [6]); // F: เบอร์โทร (ข้อความล้วน)

  updateLineUser(ss, {
    userId: data.userId,
    displayName: data.displayName,
    pictureUrl: data.profilename || "",
    statusMessage: "Form User"
  });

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


function handleLineWebhook(body) {
  const ss = SpreadsheetApp.openById(CONFIG.SHEET_ID);
  body.events.forEach(ev => {
    const userId = ev.source?.userId;
    if (!userId) return;

    // เรียกใช้ฟังก์ชันตอบกลับอัตโนมัติจากไฟล์ AutoReply.gs (ฟรีไม่เสียโควต้า)
    if (typeof handleLiffBookingAutoReply === 'function') {
      handleLiffBookingAutoReply(ev);
    }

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




function handleGetActivities() {
  try {
    // 1. ค้นหาชีต Activity / FormActivity จากทั้ง 2 ไฟล์ (SHEET_ID และ BOOKING_SHEET_ID)
    const ssMain = SpreadsheetApp.openById(CONFIG.SHEET_ID);
    let sh = ssMain.getSheetByName(CONFIG.SHEETS.ACTIVITY) || ssMain.getSheetByName("FormActivity");

    if (!sh && CONFIG.BOOKING_SHEET_ID) {
      const ssBooking = SpreadsheetApp.openById(CONFIG.BOOKING_SHEET_ID);
      sh = ssBooking.getSheetByName(CONFIG.SHEETS.ACTIVITY) || ssBooking.getSheetByName("FormActivity");
    }

    if (!sh || sh.getLastRow() < 2) {
      return jsonResponse([]);
    }

    const values = sh.getDataRange().getValues();
    const headers = values[0].map(h => String(h || "").trim().toLowerCase());

    let actCol = headers.findIndex(h => h.includes("activity") || h.includes("กิจกรรม"));
    let itemCol = headers.findIndex(h => h.includes("item") || h.includes("รายการ") || h.includes("เดินทาง"));
    let timeCol = headers.findIndex(h => h.includes("traveltime") || h.includes("time") || h.includes("เวลา") || h.includes("รอบ"));

    if (actCol < 0) actCol = 0;
    if (itemCol < 0) itemCol = 1;
    if (timeCol < 0) timeCol = 2;

    const list = [];
    for (let i = 1; i < values.length; i++) {
      const activity = String(values[i][actCol] || "").trim();
      const item = String(values[i][itemCol] || "").trim();
      const rawTime = values[i][timeCol];

      let travelTime = "13.30 น.";
      if (rawTime instanceof Date) {
        travelTime = Utilities.formatDate(rawTime, "GMT+7", "HH:mm") + " น.";
      } else if (String(rawTime || "").trim()) {
        travelTime = String(rawTime).trim();
      }

      if (activity && item) {
        list.push({
          activity: activity,
          item: item,
          travelTime: travelTime
        });
      }
    }

    return jsonResponse(list);
  } catch (err) {
    return jsonResponse({ ok: false, error: err.toString() });
  }
}


function handleGetMyBookings(userId, phone) {
  try {
    const ss = SpreadsheetApp.openById(CONFIG.SHEET_ID);
    const shForm = ss.getSheetByName(CONFIG.SHEETS.FORM);
    if (!shForm || shForm.getLastRow() < 2) {
      return jsonResponse({ items: [], matched: 0, hiddenSent: 0, hiddenCancelled: 0 });
    }

    const cleanPhone = normalizePhone_(phone);
    const targetUserId = String(userId || "").trim().toLowerCase();
    const values = shForm.getDataRange().getValues();
    const results = [];
    let matched = 0, hiddenSent = 0, hiddenCancelled = 0;

    // ค้นหาจากแถวล่าสุดขึ้นไปบนสุด (โครงสร้างคอลัมน์ FormData: 0=Time, 1=userId, 2=displayName, 3=pic, 4=inputName, 5=phone, 6=activity, 7=item, 8=travelTime, 9=status)
    for (let i = values.length - 1; i >= 1; i--) {
      const rowUserId = String(values[i][1] || "").trim();
      const rowPhone = normalizePhone_(values[i][5]);
      const status = String(values[i][9] || "").trim();

      // ถ้ากรอกเบอร์โทรค้นหาให้เทียบจากเบอร์โทร ถ้าไม่กรอกให้ดึงทั้งหมดของ userId นั้น
      const isMatch = cleanPhone
        ? (rowPhone === cleanPhone)
        : (targetUserId && rowUserId.toLowerCase() === targetUserId);
      if (!isMatch) continue;
      matched++;

      // เอาเฉพาะรายการที่ยังไม่ "ส่งข้อความแล้ว" และยังไม่ "ยกเลิกแล้ว"
      if (status === STATUS_CANCELLED) { hiddenCancelled++; continue; }
      if (status === STATUS_SENT) { hiddenSent++; continue; }

      results.push({
        row: i + 1,
        userId: rowUserId,
        inputName: String(values[i][4] || "").trim(),
        phone: rowPhone,
        activity: String(values[i][6] || "").trim(),
        item: String(values[i][7] || "").trim(),
        travelTime: String(values[i][8] || "-").trim(),
        status: status || "รอดำเนินการ"
      });
    }

    return jsonResponse({ items: results, matched: matched, hiddenSent: hiddenSent, hiddenCancelled: hiddenCancelled });
  } catch (err) {
    return jsonResponse({ ok: false, error: err.toString() });
  }
}

/**
 * รันครั้งเดียวด้วยมือ (Run) เพื่อซ่อมเบอร์โทรเก่าที่เลข 0 หาย:
 * FormData คอลัมน์ F และ data1 คอลัมน์ I (เฉพาะค่าที่เป็น 9 หลัก -> เติม 0 หน้า และตั้งเป็นข้อความ)
 */
function fixPhoneZeros() {
  const targets = [
    { id: CONFIG.SHEET_ID, sheet: CONFIG.SHEETS.FORM, col: 6 },
    { id: CONFIG.BOOKING_SHEET_ID, sheet: CONFIG.SHEETS.BOOKING, col: 9 }
  ];
  targets.forEach(function (t) {
    const sh = SpreadsheetApp.openById(t.id).getSheetByName(t.sheet);
    if (!sh || sh.getLastRow() < 2) return;
    const rng = sh.getRange(2, t.col, sh.getLastRow() - 1, 1);
    const vals = rng.getValues();
    let fixed = 0;
    const out = vals.map(function (r) {
      const raw = String(r[0] == null ? "" : r[0]).trim();
      const digits = raw.replace(/\D/g, "");
      if (digits.length === 9) { fixed++; return ["0" + digits]; }
      return [raw];
    });
    rng.setNumberFormat('@').setValues(out);
    console.log(t.sheet + ": เติม 0 ให้ " + fixed + " แถว");
  });
}

function handleCancelBooking(data) {
  try {
    const ss = SpreadsheetApp.openById(CONFIG.SHEET_ID);
    const shForm = ss.getSheetByName(CONFIG.SHEETS.FORM);
    const rowIdx = Number(data.row);

    // 1. อัปเดตสถานะในชีต FormData คอลัมน์ J (คอลัมน์ 10) เป็น "ยกเลิกแล้ว"
    if (shForm && rowIdx >= 2 && rowIdx <= shForm.getLastRow()) {
      shForm.getRange(rowIdx, 10).setValue("ยกเลิกแล้ว");
    }

    // 2. อัปเดตสถานะในชีต data1 (ถ้ามีการซิงก์ข้อมูลเข้าไปแล้ว)
    if (CONFIG.BOOKING_SHEET_ID) {
      const ssBooking = SpreadsheetApp.openById(CONFIG.BOOKING_SHEET_ID);
      const sheetData1 = ssBooking.getSheetByName(CONFIG.SHEETS.BOOKING);
      if (sheetData1 && sheetData1.getLastRow() >= 2) {
        const d1Values = sheetData1.getDataRange().getValues();
        const targetName = String(data.inputName || "").trim();
        const targetAct = String(data.activity || "").trim();
        const targetItem = String(data.item || "").trim();

        for (let r = d1Values.length - 1; r >= 1; r--) {
          const dName = String(d1Values[r][3] || "").trim(); // D: ชื่อลูกค้า
          const dAct = String(d1Values[r][4] || "").trim();  // E: กิจกรรม
          const dItem = String(d1Values[r][6] || "").trim(); // G: รายการ
          if (dName === targetName && dAct === targetAct && dItem === targetItem) {
            sheetData1.getRange(r + 1, 11).setValue("ยกเลิกแล้ว"); // K: สถานะ
            break;
          }
        }
      }
    }

    // 3. บันทึก Log การยกเลิกใน LineChats
    const shChats = getOrCreateSheet(ss, CONFIG.SHEETS.CHATS);
    shChats.appendRow([
      new Date(),
      data.userId || "",
      data.displayName || "",
      "CANCEL",
      `ยกเลิก: ${data.inputName} (${data.activity} - ${data.item})`
    ]);

    return jsonResponse({ ok: true, message: "ยกเลิกรายการสำเร็จ" });
  } catch (err) {
    return jsonResponse({ ok: false, error: err.toString() });
  }
}

/**
 * ตัวช่วยตรวจหาสาเหตุ: เปิด Apps Script เลือกฟังก์ชัน debugFindUserId แล้วกด Run
 * จากนั้นดูผลที่ Execution log — จะบอกว่า userId นี้อยู่ในชีตไหน/แถวไหน/คอลัมน์ไหน
 * และถ้าค้นด้วย handleGetMyBookings จะได้ผลลัพธ์อะไร
 */
function debugFindUserId() {
  const uid = "U55af17c55752822e2b52546eec6adc94"; // เปลี่ยนเป็น userId ที่ต้องการตรวจได้
  const needle = uid.toLowerCase();
  const ids = [CONFIG.SHEET_ID, CONFIG.BOOKING_SHEET_ID];
  let found = 0;

  ids.forEach(function (id) {
    const ss = SpreadsheetApp.openById(id);
    ss.getSheets().forEach(function (sh) {
      const lastRow = sh.getLastRow(), lastCol = sh.getLastColumn();
      if (lastRow < 1 || lastCol < 1) return;
      const vals = sh.getRange(1, 1, lastRow, lastCol).getValues();
      for (let r = 0; r < vals.length; r++) {
        for (let c = 0; c < lastCol; c++) {
          if (String(vals[r][c]).toLowerCase().indexOf(needle) >= 0) {
            found++;
            console.log("พบใน [" + ss.getName() + "] ชีต '" + sh.getName() + "' แถว " + (r + 1) +
              " คอลัมน์ " + (c + 1) + " | ค่าในเซลล์ยาว " + String(vals[r][c]).length + " ตัวอักษร" +
              " | ทั้งแถว: " + JSON.stringify(vals[r].map(function (v) { return String(v).slice(0, 40); })));
          }
        }
      }
    });
  });
  if (!found) console.log("ไม่พบ userId นี้ในทุกชีตของทั้งสองไฟล์ (SHEET_ID และ BOOKING_SHEET_ID)");

  const res = JSON.parse(handleGetMyBookings(uid, "").getContent());
  console.log("handleGetMyBookings => matched=" + res.matched + ", แสดงได้=" + (res.items || []).length +
    ", ส่งข้อความแล้ว=" + res.hiddenSent + ", ยกเลิกแล้ว=" + res.hiddenCancelled);
}