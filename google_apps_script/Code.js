/**
 * =========================================================================
 * REMIX HOLY - Google Apps Script REST API Backend
 * =========================================================================
 * Free, serverless backend for the REMIX HOLY Android App.
 * Handles Dual-User Ratings, Sachet Inventory, Mixology Recipes,
 * Achievements, and User Profiles (5 sheets).
 *
 * HOW TO DEPLOY:
 * 1. Create a new Google Sheet at https://sheets.new
 * 2. In Google Sheets, click "Extensions" -> "Apps Script" (Erweiterungen -> Apps Script).
 * 3. Replace all code in Code.gs with this entire script.
 * 4. (Optional) Set a custom key via Script Properties ("API_KEY").
 *    Otherwise the DEFAULT_API_KEY below is used.
 * 5. Click "Deploy" -> "New deployment" (Bereitstellen -> Neue Bereitstellung).
 * 6. Select type: "Web app" (Web-App).
 * 7. Set "Execute as": "Me" (Ich).
 * 8. Set "Who has access": "Anyone" (Jeder).
 * 9. Click "Deploy" and copy the Web App URL into the REMIX HOLY Android App!
 *
 * NOTE: This file is the canonical backend. The copy shown inside the app
 * (SyncDialog GOOGLE_APPS_SCRIPT_CODE) is generated from this file.
 * =========================================================================
 */

// Simple shared secret key for basic validation.
// Override via Script Properties -> "API_KEY" for a personal secret.
const DEFAULT_API_KEY = "REMIX_HOLY_SECRET_2026";

// Sheet tab names (5 sheets incl. profiles)
const SHEETS = {
  RATINGS: "ratings",
  INVENTORY: "inventory",
  MIXES: "mixes",
  ACHIEVEMENTS: "achievements",
  PROFILES: "profiles"
};

// Sheet headers definition
const HEADERS = {
  [SHEETS.RATINGS]: ["flavorId", "user1Rating", "user2Rating", "user1Note", "user2Note", "timestamp"],
  [SHEETS.INVENTORY]: ["flavorId", "sachetCount", "lastUpdated"],
  [SHEETS.MIXES]: ["mixName", "flavorA", "flavorB", "ratio", "rating", "timestamp"],
  [SHEETS.ACHIEVEMENTS]: ["userId", "badgeId", "date"],
  [SHEETS.PROFILES]: ["userId", "displayName", "avatarEmoji", "favoriteCategory", "lastUpdated"]
};

/**
 * Initializes all required sheets with headers if they don't exist.
 */
function ensureSheetsExist(ss) {
  Object.keys(HEADERS).forEach(function (sheetName) {
    let sheet = ss.getSheetByName(sheetName);
    if (!sheet) {
      sheet = ss.insertSheet(sheetName);
      sheet.appendRow(HEADERS[sheetName]);
      sheet.setFrozenRows(1);
      sheet.getRange(1, 1, 1, HEADERS[sheetName].length)
        .setFontWeight("bold").setBackground("#1E1E2E").setFontColor("#00FF88");
    }
  });
}

/**
 * Validates the API key from query params or JSON body against the
 * configured key (Script Property "API_KEY", falls back to DEFAULT_API_KEY).
 * NOTE: If a custom key is configured, the default key no longer works.
 */
function validateApiKey(e, payload) {
  const configuredKey = PropertiesService.getScriptProperties().getProperty("API_KEY") || DEFAULT_API_KEY;
  const paramKey = e && e.parameter && e.parameter.apiKey;
  const bodyKey = payload && payload.apiKey;

  if (paramKey && paramKey === configuredKey) return true;
  if (bodyKey && bodyKey === configuredKey) return true;
  return false;
}

/**
 * Creates a standardized JSON response.
 * NOTE: Apps Script TextOutput does NOT support HTTP status codes,
 * so errors are signaled via the JSON "status" field (checked by the app).
 */
function jsonResponse(data) {
  return ContentService.createTextOutput(JSON.stringify(data))
    .setMimeType(ContentService.MimeType.JSON);
}

/**
 * Returns all five datasets (used by doGet and as doPost response).
 */
function readAllData(ss) {
  return {
    ratings: readSheetData(ss, SHEETS.RATINGS),
    inventory: readSheetData(ss, SHEETS.INVENTORY),
    mixes: readSheetData(ss, SHEETS.MIXES),
    achievements: readSheetData(ss, SHEETS.ACHIEVEMENTS),
    profiles: readSheetData(ss, SHEETS.PROFILES)
  };
}

/**
 * Handles GET requests: Fetches the full sync dataset.
 */
function doGet(e) {
  try {
    const ss = SpreadsheetApp.getActiveSpreadsheet();
    ensureSheetsExist(ss);

    if (!validateApiKey(e, null)) {
      return jsonResponse({
        status: "error",
        message: "Invalid or missing API key. Please configure apiKey in query or body."
      });
    }

    return jsonResponse({
      status: "success",
      timestamp: new Date().toISOString(),
      data: readAllData(ss)
    });
  } catch (err) {
    return jsonResponse({
      status: "error",
      message: err.toString(),
      stack: err.stack
    });
  }
}

/**
 * Reads all rows of a sheet into an array of objects matching the header columns.
 */
function readSheetData(ss, sheetName) {
  const sheet = ss.getSheetByName(sheetName);
  if (!sheet) return [];
  const rows = sheet.getDataRange().getValues();
  if (rows.length <= 1) return [];

  const headers = rows[0];
  const items = [];
  for (let i = 1; i < rows.length; i++) {
    const row = rows[i];
    // Skip empty rows
    if (!row[0] && row[0] !== 0) continue;
    const item = {};
    headers.forEach(function (header, index) {
      item[header] = row[index];
    });
    items.push(item);
  }
  return items;
}

/**
 * Handles POST requests: Accepts batch sync and individual updates.
 */
function doPost(e) {
  try {
    const ss = SpreadsheetApp.getActiveSpreadsheet();
    ensureSheetsExist(ss);

    let payload = {};
    if (e.postData && e.postData.contents) {
      payload = JSON.parse(e.postData.contents);
    }

    if (!validateApiKey(e, payload)) {
      return jsonResponse({
        status: "error",
        message: "Invalid or missing API key."
      });
    }

    const action = payload.action || "sync_all";
    const data = payload.data || {};

    if (action === "sync_all") {
      if (Array.isArray(data.ratings)) upsertRatings(ss, data.ratings);
      if (Array.isArray(data.inventory)) upsertInventory(ss, data.inventory);
      if (Array.isArray(data.mixes)) upsertMixes(ss, data.mixes);
      if (Array.isArray(data.achievements)) upsertAchievements(ss, data.achievements);
      if (Array.isArray(data.profiles)) upsertProfiles(ss, data.profiles);
    } else if (action === "update_rating") {
      upsertRatings(ss, [data]);
    } else if (action === "update_inventory") {
      upsertInventory(ss, [data]);
    } else if (action === "save_mix") {
      upsertMixes(ss, [data]);
    } else if (action === "unlock_achievement") {
      upsertAchievements(ss, [data]);
    } else if (action === "update_profiles") {
      upsertProfiles(ss, [data]);
    }

    // Return the updated full state back to the app
    return jsonResponse({
      status: "success",
      message: "Action '" + action + "' processed successfully.",
      timestamp: new Date().toISOString(),
      data: readAllData(ss)
    });
  } catch (err) {
    return jsonResponse({
      status: "error",
      message: err.toString(),
      stack: err.stack
    });
  }
}

/**
 * Upserts rating rows by flavorId
 */
function upsertRatings(ss, ratingsList) {
  const sheet = ss.getSheetByName(SHEETS.RATINGS);
  const rows = sheet.getDataRange().getValues();
  const headers = rows[0];
  const flavorIndex = headers.indexOf("flavorId");

  const existingMap = {};
  for (let i = 1; i < rows.length; i++) {
    const fId = String(rows[i][flavorIndex]);
    existingMap[fId] = i + 1; // 1-indexed row number
  }

  ratingsList.forEach(function (r) {
    if (!r.flavorId) return;
    const rowData = [
      r.flavorId,
      r.user1Rating !== undefined ? Number(r.user1Rating) : 0,
      r.user2Rating !== undefined ? Number(r.user2Rating) : 0,
      r.user1Note || "",
      r.user2Note || "",
      r.timestamp || new Date().toISOString()
    ];

    const existingRow = existingMap[String(r.flavorId)];
    if (existingRow) {
      sheet.getRange(existingRow, 1, 1, rowData.length).setValues([rowData]);
    } else {
      sheet.appendRow(rowData);
      existingMap[String(r.flavorId)] = sheet.getLastRow();
    }
  });
}

/**
 * Upserts inventory rows by flavorId
 */
function upsertInventory(ss, inventoryList) {
  const sheet = ss.getSheetByName(SHEETS.INVENTORY);
  const rows = sheet.getDataRange().getValues();
  const headers = rows[0];
  const flavorIndex = headers.indexOf("flavorId");

  const existingMap = {};
  for (let i = 1; i < rows.length; i++) {
    const fId = String(rows[i][flavorIndex]);
    existingMap[fId] = i + 1;
  }

  inventoryList.forEach(function (inv) {
    if (!inv.flavorId) return;
    const rowData = [
      inv.flavorId,
      inv.sachetCount !== undefined ? Number(inv.sachetCount) : 0,
      inv.lastUpdated || new Date().toISOString()
    ];

    const existingRow = existingMap[String(inv.flavorId)];
    if (existingRow) {
      sheet.getRange(existingRow, 1, 1, rowData.length).setValues([rowData]);
    } else {
      sheet.appendRow(rowData);
      existingMap[String(inv.flavorId)] = sheet.getLastRow();
    }
  });
}

/**
 * Upserts mixes by mixName
 */
function upsertMixes(ss, mixList) {
  const sheet = ss.getSheetByName(SHEETS.MIXES);
  const rows = sheet.getDataRange().getValues();
  const headers = rows[0];
  const nameIndex = headers.indexOf("mixName");

  const existingMap = {};
  for (let i = 1; i < rows.length; i++) {
    const name = String(rows[i][nameIndex]);
    existingMap[name] = i + 1;
  }

  mixList.forEach(function (m) {
    if (!m.mixName) return;
    const rowData = [
      m.mixName,
      m.flavorA || "",
      m.flavorB || "",
      m.ratio || "50/50",
      m.rating !== undefined ? Number(m.rating) : 0,
      m.timestamp || new Date().toISOString()
    ];

    const existingRow = existingMap[String(m.mixName)];
    if (existingRow) {
      sheet.getRange(existingRow, 1, 1, rowData.length).setValues([rowData]);
    } else {
      sheet.appendRow(rowData);
      existingMap[String(m.mixName)] = sheet.getLastRow();
    }
  });
}

/**
 * Upserts achievements by userId + badgeId
 */
function upsertAchievements(ss, achievementList) {
  const sheet = ss.getSheetByName(SHEETS.ACHIEVEMENTS);
  const rows = sheet.getDataRange().getValues();
  const headers = rows[0];
  const userIdx = headers.indexOf("userId");
  const badgeIdx = headers.indexOf("badgeId");

  const existingMap = {};
  for (let i = 1; i < rows.length; i++) {
    const key = String(rows[i][userIdx]) + "_" + String(rows[i][badgeIdx]);
    existingMap[key] = i + 1;
  }

  achievementList.forEach(function (a) {
    if (!a.userId || !a.badgeId) return;
    const rowData = [
      a.userId,
      a.badgeId,
      a.date || new Date().toISOString()
    ];

    const key = String(a.userId) + "_" + String(a.badgeId);
    const existingRow = existingMap[key];
    if (existingRow) {
      sheet.getRange(existingRow, 1, 1, rowData.length).setValues([rowData]);
    } else {
      sheet.appendRow(rowData);
      existingMap[key] = sheet.getLastRow();
    }
  });
}

/**
 * Upserts user profiles by userId
 */
function upsertProfiles(ss, profileList) {
  const sheet = ss.getSheetByName(SHEETS.PROFILES);
  const rows = sheet.getDataRange().getValues();
  const headers = rows[0];
  const userIndex = headers.indexOf("userId");

  const existingMap = {};
  for (let i = 1; i < rows.length; i++) {
    const userId = String(rows[i][userIndex]);
    existingMap[userId] = i + 1;
  }

  profileList.forEach(function (p) {
    if (!p.userId) return;
    const rowData = [
      p.userId,
      p.displayName || "",
      p.avatarEmoji || "",
      p.favoriteCategory || "All",
      p.lastUpdated || new Date().toISOString()
    ];

    const existingRow = existingMap[String(p.userId)];
    if (existingRow) {
      sheet.getRange(existingRow, 1, 1, rowData.length).setValues([rowData]);
    } else {
      sheet.appendRow(rowData);
      existingMap[String(p.userId)] = sheet.getLastRow();
    }
  });
}
