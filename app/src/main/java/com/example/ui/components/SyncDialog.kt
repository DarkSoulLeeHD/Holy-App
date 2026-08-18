package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonYellow

val GOOGLE_APPS_SCRIPT_CODE = """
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
""".trimIndent()

@Composable
fun SyncDialog(
    initialUrl: String,
    initialKey: String,
    isSyncing: Boolean,
    syncMessage: String?,
    onDismiss: () -> Unit,
    onSaveConfigAndSync: (url: String, key: String) -> Unit
) {
    val context = LocalContext.current
    var url by remember { mutableStateOf(initialUrl) }
    var key by remember { mutableStateOf(initialKey) }
    var showCodeView by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, NeonGreen.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                .testTag("sync_settings_dialog"),
            colors = CardDefaults.cardColors(containerColor = DarkBackground)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeonGreen.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Google Sheets Sync",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "100% Kostenlos für immer",
                            fontSize = 12.sp,
                            color = NeonGreen
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Info Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurfaceCard)
                        .padding(12.dp)
                ) {
                    Row {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Die App speichert alle Daten lokal (Offline-First) und synchronisiert sie nahtlos mit eurem gemeinsamen Google Sheet.",
                            fontSize = 12.sp,
                            color = Color(0xFFA0A0B4),
                            lineHeight = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Web App URL Input
                Text(
                    text = "Google Apps Script Web-App URL",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    placeholder = { Text("https://script.google.com/macros/s/.../exec", fontSize = 11.sp, color = Color(0xFF6E6E85)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sync_url_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreen,
                        unfocusedBorderColor = Color(0xFF2E2E44),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = DarkSurfaceVariant,
                        unfocusedContainerColor = DarkSurfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // API Key Input
                Text(
                    text = "API Key / Shared Secret",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it },
                    placeholder = { Text("REMIX_HOLY_SECRET_2026", fontSize = 11.sp, color = Color(0xFF6E6E85)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sync_key_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreen,
                        unfocusedBorderColor = Color(0xFF2E2E44),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = DarkSurfaceVariant,
                        unfocusedContainerColor = DarkSurfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Button to toggle/copy script code
                OutlinedButton(
                    onClick = { showCodeView = !showCodeView },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("toggle_apps_script_view"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan)
                ) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (showCodeView) "Apps Script Code verbergen" else "Apps Script Code anzeigen & kopieren",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (showCodeView) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF101018))
                            .border(1.dp, Color(0xFF252535), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Google Apps Script (JavaScript)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonYellow
                                )
                                Button(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("Apps Script Code", GOOGLE_APPS_SCRIPT_CODE)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "Code in die Zwischenablage kopiert! 📋", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier
                                        .height(30.dp)
                                        .testTag("copy_script_button"),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color.Black)
                                ) {
                                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Kopieren", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = GOOGLE_APPS_SCRIPT_CODE,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF9E9EB0)
                                )
                            }
                        }
                    }
                }

                // Sync status message
                if (syncMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E2A20))
                            .border(1.dp, NeonGreen.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = syncMessage,
                            fontSize = 12.sp,
                            color = NeonGreen,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Schließen", color = Color(0xFFA0A0B4))
                    }

                    Button(
                        onClick = { onSaveConfigAndSync(url, key) },
                        enabled = !isSyncing,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(48.dp)
                            .testTag("trigger_sync_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.Black,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sync...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("JETZT SYNCHRONISIEREN", fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}
