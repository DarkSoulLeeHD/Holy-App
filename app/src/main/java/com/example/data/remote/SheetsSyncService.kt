package com.example.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed class SyncResult {
    data class Success(val message: String, val remoteData: SheetsDataPayload) : SyncResult()
    data class Error(val errorMessage: String) : SyncResult()
}

class SheetsSyncService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun pushAndPull(
        webAppUrl: String,
        apiKey: String,
        localPayload: SheetsDataPayload
    ): SyncResult = withContext(Dispatchers.IO) {
        if (webAppUrl.isBlank()) {
            return@withContext SyncResult.Error("Bitte trage deine Google Apps Script Web-App-URL ein.")
        }

        try {
            val rootJson = JSONObject()
            rootJson.put("apiKey", apiKey)
            rootJson.put("action", "sync_all")

            val dataJson = JSONObject()

            // Ratings JSON
            val ratingsArray = JSONArray()
            localPayload.ratings?.forEach { r ->
                val rObj = JSONObject()
                rObj.put("flavorId", r.flavorId)
                rObj.put("user1Rating", r.user1Rating)
                rObj.put("user2Rating", r.user2Rating)
                rObj.put("user1Note", r.user1Note)
                rObj.put("user2Note", r.user2Note)
                rObj.put("timestamp", r.timestamp)
                ratingsArray.put(rObj)
            }
            dataJson.put("ratings", ratingsArray)

            // Inventory JSON
            val invArray = JSONArray()
            localPayload.inventory?.forEach { inv ->
                val invObj = JSONObject()
                invObj.put("flavorId", inv.flavorId)
                invObj.put("sachetCount", inv.sachetCount)
                invObj.put("lastUpdated", inv.lastUpdated)
                invArray.put(invObj)
            }
            dataJson.put("inventory", invArray)

            // Mixes JSON
            val mixesArray = JSONArray()
            localPayload.mixes?.forEach { m ->
                val mObj = JSONObject()
                mObj.put("mixName", m.mixName)
                mObj.put("flavorA", m.flavorA)
                mObj.put("flavorB", m.flavorB)
                mObj.put("ratio", m.ratio)
                mObj.put("rating", m.rating)
                mObj.put("timestamp", m.timestamp)
                mixesArray.put(mObj)
            }
            dataJson.put("mixes", mixesArray)

            // Achievements JSON
            val achArray = JSONArray()
            localPayload.achievements?.forEach { a ->
                val aObj = JSONObject()
                aObj.put("userId", a.userId)
                aObj.put("badgeId", a.badgeId)
                aObj.put("date", a.date)
                achArray.put(aObj)
            }
            dataJson.put("achievements", achArray)

            // Profiles JSON (User 1 & User 2 custom identities)
            val profArray = JSONArray()
            localPayload.profiles?.forEach { p ->
                val pObj = JSONObject()
                pObj.put("userId", p.userId)
                pObj.put("displayName", p.displayName)
                pObj.put("avatarEmoji", p.avatarEmoji)
                pObj.put("favoriteCategory", p.favoriteCategory)
                pObj.put("lastUpdated", p.lastUpdated)
                profArray.put(pObj)
            }
            dataJson.put("profiles", profArray)

            rootJson.put("data", dataJson)

            val requestBody = rootJson.toString().toRequestBody(jsonMediaType)
            val request = Request.Builder()
                .url(webAppUrl)
                .post(requestBody)
                .addHeader("Content-Type", "application/json")
                .addHeader("x-api-key", apiKey)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return@withContext SyncResult.Error("HTTP-Fehler ${response.code}: $responseBody")
            }

            val parsedResponse = parseSheetsResponse(responseBody)
            if (parsedResponse.status == "error") {
                return@withContext SyncResult.Error(parsedResponse.message ?: "Unbekannter Fehler im Script")
            }

            SyncResult.Success(
                message = parsedResponse.message ?: "Synchronisation mit Google Sheet erfolgreich!",
                remoteData = parsedResponse.data ?: SheetsDataPayload()
            )
        } catch (e: Exception) {
            Log.e("SheetsSyncService", "Sync error", e)
            SyncResult.Error("Sync fehlgeschlagen: ${e.localizedMessage ?: e.message}")
        }
    }

    suspend fun fetchOnly(
        webAppUrl: String,
        apiKey: String
    ): SyncResult = withContext(Dispatchers.IO) {
        if (webAppUrl.isBlank()) {
            return@withContext SyncResult.Error("Google Apps Script Web-App-URL fehlt.")
        }

        try {
            val urlWithKey = if (webAppUrl.contains("?")) {
                "$webAppUrl&apiKey=$apiKey"
            } else {
                "$webAppUrl?apiKey=$apiKey"
            }

            val request = Request.Builder()
                .url(urlWithKey)
                .get()
                .addHeader("x-api-key", apiKey)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return@withContext SyncResult.Error("HTTP-Fehler ${response.code}: $responseBody")
            }

            val parsedResponse = parseSheetsResponse(responseBody)
            if (parsedResponse.status == "error") {
                return@withContext SyncResult.Error(parsedResponse.message ?: "Unbekannter Fehler im Script")
            }

            SyncResult.Success(
                message = "Daten erfolgreich aus Google Sheet geladen!",
                remoteData = parsedResponse.data ?: SheetsDataPayload()
            )
        } catch (e: Exception) {
            Log.e("SheetsSyncService", "Fetch error", e)
            SyncResult.Error("Abruf fehlgeschlagen: ${e.localizedMessage ?: e.message}")
        }
    }

    private fun parseSheetsResponse(jsonStr: String): SheetsApiResponse {
        val root = JSONObject(jsonStr)
        val status = root.optString("status", "unknown")
        val message = root.optString("message", "")
        val timestamp = root.optString("timestamp", "")

        val dataObj = root.optJSONObject("data")
        val parsedPayload = if (dataObj != null) {
            val ratingsList = mutableListOf<RatingDto>()
            val rArray = dataObj.optJSONArray("ratings")
            if (rArray != null) {
                for (i in 0 until rArray.length()) {
                    val item = rArray.getJSONObject(i)
                    ratingsList.add(
                        RatingDto(
                            flavorId = item.optString("flavorId", ""),
                            user1Rating = item.optDouble("user1Rating", 0.0),
                            user2Rating = item.optDouble("user2Rating", 0.0),
                            user1Note = item.optString("user1Note", ""),
                            user2Note = item.optString("user2Note", ""),
                            timestamp = item.optString("timestamp", "")
                        )
                    )
                }
            }

            val invList = mutableListOf<InventoryDto>()
            val iArray = dataObj.optJSONArray("inventory")
            if (iArray != null) {
                for (i in 0 until iArray.length()) {
                    val item = iArray.getJSONObject(i)
                    invList.add(
                        InventoryDto(
                            flavorId = item.optString("flavorId", ""),
                            sachetCount = item.optInt("sachetCount", 0),
                            lastUpdated = item.optString("lastUpdated", "")
                        )
                    )
                }
            }

            val mixesList = mutableListOf<MixDto>()
            val mArray = dataObj.optJSONArray("mixes")
            if (mArray != null) {
                for (i in 0 until mArray.length()) {
                    val item = mArray.getJSONObject(i)
                    mixesList.add(
                        MixDto(
                            mixName = item.optString("mixName", ""),
                            flavorA = item.optString("flavorA", ""),
                            flavorB = item.optString("flavorB", ""),
                            ratio = item.optString("ratio", "50/50"),
                            rating = item.optDouble("rating", 0.0),
                            timestamp = item.optString("timestamp", "")
                        )
                    )
                }
            }

            val achList = mutableListOf<AchievementDto>()
            val aArray = dataObj.optJSONArray("achievements")
            if (aArray != null) {
                for (i in 0 until aArray.length()) {
                    val item = aArray.getJSONObject(i)
                    achList.add(
                        AchievementDto(
                            userId = item.optString("userId", ""),
                            badgeId = item.optString("badgeId", ""),
                            date = item.optString("date", "")
                        )
                    )
                }
            }

            val profList = mutableListOf<UserProfileDto>()
            val pArray = dataObj.optJSONArray("profiles")
            if (pArray != null) {
                for (i in 0 until pArray.length()) {
                    val item = pArray.getJSONObject(i)
                    profList.add(
                        UserProfileDto(
                            userId = item.optString("userId", ""),
                            displayName = item.optString("displayName", ""),
                            avatarEmoji = item.optString("avatarEmoji", ""),
                            favoriteCategory = item.optString("favoriteCategory", "All"),
                            lastUpdated = item.optString("lastUpdated", "")
                        )
                    )
                }
            }

            SheetsDataPayload(
                ratings = ratingsList,
                inventory = invList,
                mixes = mixesList,
                achievements = achList,
                profiles = profList
            )
        } else {
            SheetsDataPayload()
        }

        return SheetsApiResponse(
            status = status,
            message = message,
            timestamp = timestamp,
            data = parsedPayload
        )
    }
}
