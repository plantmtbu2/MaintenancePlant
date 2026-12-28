package com.pama.plant2.mechanics.data.remote

import com.pama.plant2.mechanics.data.local.prefs.SecureSessionManager
import com.pama.plant2.mechanics.data.local.vault.PhotoVaultManager
import com.pama.plant2.mechanics.domain.model.AddActivityItem
import com.pama.plant2.mechanics.domain.model.BAPRecord
import com.pama.plant2.mechanics.domain.model.BUSReportRecord
import com.pama.plant2.mechanics.domain.model.BacklogItem
import com.pama.plant2.mechanics.domain.model.CodeUnit
import com.pama.plant2.mechanics.domain.model.DailyCheckArtic
import com.pama.plant2.mechanics.domain.model.DailyCheckRigid
import com.pama.plant2.mechanics.domain.model.MOLRecord
import com.pama.plant2.mechanics.domain.model.MidlifeItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class WebAppResponse(
    val status: String? = null,
    val message: String? = null,
    val sheetTitle: String? = null,
    val spreadsheetId: String? = null,
    val timestamp: String? = null,
    val data: JsonObject? = null
)

interface Plant2WebAppRetrofitApi {
    @GET
    suspend fun ping(@Url url: String, @Query("action") action: String = "ping"): Response<WebAppResponse>

    @GET
    suspend fun pullAll(@Url url: String, @Query("action") action: String = "pullAll"): Response<WebAppResponse>

    @POST
    suspend fun pushAll(@Url url: String, @Body body: RequestBody): Response<WebAppResponse>

    @GET
    suspend fun fetchRaw(@Url url: String): Response<ResponseBody>
}

data class SheetConnectionStatus(
    val success: Boolean,
    val message: String,
    val sheetTitle: String? = null,
    val method: String = "NONE" // WEB_APP, GVIZ, NONE
)

@Singleton
class GoogleSheetsApiService @Inject constructor(
    private val api: Plant2WebAppRetrofitApi,
    private val okHttpClient: OkHttpClient,
    private val sessionManager: SecureSessionManager,
    private val photoVaultManager: PhotoVaultManager
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun testConnection(
        overrideSheetId: String? = null,
        overrideWebAppUrl: String? = null,
        overrideSheetName: String? = null
    ): SheetConnectionStatus = withContext(Dispatchers.IO) {
        val cfg = sessionManager.sheetsConfig.value
        val webAppUrl = (overrideWebAppUrl ?: cfg.webAppUrl).orEmpty().trim()
        val sheetId = (overrideSheetId ?: cfg.spreadsheetId).trim()
        val sheetName = (overrideSheetName ?: cfg.spreadsheetName).trim().ifBlank { "Google Sheet" }

        if (webAppUrl.isEmpty() && sheetId.isEmpty()) {
            return@withContext SheetConnectionStatus(
                success = false,
                message = "Belum ada Google Sheet atau Web App URL yang ditautkan.",
                method = "NONE"
            )
        }

        if (webAppUrl.isNotEmpty()) {
            val res = runCatching { api.ping(webAppUrl) }.getOrNull()
            if (res != null && res.isSuccessful) {
                val body = res.body()
                if (body?.status == "success" || !body?.sheetTitle.isNullOrBlank()) {
                    return@withContext SheetConnectionStatus(
                        success = true,
                        sheetTitle = body?.sheetTitle ?: sheetName,
                        message = "Terhubung melalui Web App Google Sheet (Aktif 24/7)",
                        method = "WEB_APP"
                    )
                }
            }
        }

        if (sheetId.isNotEmpty()) {
            val gvizUrl = "https://docs.google.com/spreadsheets/d/$sheetId/gviz/tq?tqx=out:json&sheet=CODE_UNIT"
            val req = Request.Builder().url(gvizUrl).build()
            val ok = runCatching { okHttpClient.newCall(req).execute().use { it.isSuccessful } }.getOrDefault(false)
            if (ok) {
                return@withContext SheetConnectionStatus(
                    success = true,
                    sheetTitle = sheetName,
                    message = "Terhubung melalui Tautan Google Spreadsheet (GViz)",
                    method = "GVIZ"
                )
            }
        }

        SheetConnectionStatus(
            success = false,
            message = "Tidak dapat menghubungi Google Sheet. Periksa koneksi internet atau URL Web App.",
            method = "NONE"
        )
    }

    suspend fun pullAll(): Result<PulledSheetsBundle> = withContext(Dispatchers.IO) {
        runCatching {
            val cfg = sessionManager.sheetsConfig.value
            val webAppUrl = cfg.webAppUrl?.trim().orEmpty()
            val sheetId = cfg.spreadsheetId.trim()

            if (webAppUrl.isEmpty() && sheetId.isEmpty()) {
                error("Google Sheet belum dihubungkan.")
            }

            if (webAppUrl.isNotEmpty()) {
                val webAppRes = runCatching { api.pullAll(webAppUrl) }.getOrNull()
                val body = webAppRes?.body()
                if (webAppRes != null && webAppRes.isSuccessful && body?.status == "success" && body.data != null) {
                    val dataObj = body.data
                    val codeUnits = SheetMappers.parseCodeUnitRows(extractMatrix(dataObj["CODE_UNIT"]))
                    val bapList = SheetMappers.parseBapRows(extractMatrix(dataObj["BAP"]))
                    val rigidList = SheetMappers.parseRigidRows(extractMatrix(dataObj["DAILY_CHECK_RIGID"]))
                    val articList = SheetMappers.parseArticRows(extractMatrix(dataObj["DAILY_CHECK_ARTIC"]))
                    val backlogs = SheetMappers.parseBacklogRows(extractMatrix(dataObj["BACKLOG"]))
                    val activities = SheetMappers.parseActivityRows(extractMatrix(dataObj["ADD_ACTIVITIES"]))
                    val molList = if (dataObj.containsKey("MOL")) {
                        SheetMappers.parseMolRows(extractMatrix(dataObj["MOL"]))
                    } else {
                        SheetMappers.parseMolRows(fetchGvizRows(sheetId, "MOL"))
                    }
                    val busList = if (dataObj.containsKey("BUS")) {
                        SheetMappers.parseBusRows(extractMatrix(dataObj["BUS"]))
                    } else {
                        SheetMappers.parseBusRows(fetchGvizRows(sheetId, "BUS"))
                    }
                    val midlifeEl = dataObj["Midlife"] ?: dataObj["MIDLIFE"]
                    val midlifeList = if (midlifeEl != null) {
                        SheetMappers.parseMidlifeRows(extractMatrix(midlifeEl))
                    } else {
                        SheetMappers.parseMidlifeRows(fetchGvizRows(sheetId, "Midlife"))
                    }

                    sessionManager.updateLastSyncedAt(java.time.Instant.now().toString())
                    return@runCatching PulledSheetsBundle(
                        codeUnits = codeUnits,
                        bapList = bapList,
                        dailyRigidList = rigidList,
                        dailyArticList = articList,
                        backlogs = backlogs,
                        activities = activities,
                        molList = molList,
                        busList = busList,
                        midlifeList = midlifeList
                    )
                }
            }

            if (sheetId.isEmpty()) {
                error("Gagal menarik data via Web App dan ID Spreadsheet kosong.")
            }

            val bundle = PulledSheetsBundle(
                codeUnits = SheetMappers.parseCodeUnitRows(fetchGvizRows(sheetId, "CODE_UNIT")),
                bapList = SheetMappers.parseBapRows(fetchGvizRows(sheetId, "BAP")),
                dailyRigidList = SheetMappers.parseRigidRows(fetchGvizRows(sheetId, "DAILY_CHECK_RIGID")),
                dailyArticList = SheetMappers.parseArticRows(fetchGvizRows(sheetId, "DAILY_CHECK_ARTIC")),
                backlogs = SheetMappers.parseBacklogRows(fetchGvizRows(sheetId, "BACKLOG")),
                activities = SheetMappers.parseActivityRows(fetchGvizRows(sheetId, "ADD_ACTIVITIES")),
                molList = SheetMappers.parseMolRows(fetchGvizRows(sheetId, "MOL")),
                busList = SheetMappers.parseBusRows(fetchGvizRows(sheetId, "BUS")),
                midlifeList = SheetMappers.parseMidlifeRows(fetchGvizRows(sheetId, "Midlife"))
            )
            sessionManager.updateLastSyncedAt(java.time.Instant.now().toString())
            bundle
        }
    }

    suspend fun pushAll(
        codeUnits: List<CodeUnit>,
        bapList: List<BAPRecord>,
        dailyRigidList: List<DailyCheckRigid>,
        dailyArticList: List<DailyCheckArtic>,
        backlogs: List<BacklogItem>,
        activities: List<AddActivityItem>,
        molList: List<MOLRecord>,
        busList: List<BUSReportRecord>,
        midlifeList: List<MidlifeItem> = emptyList()
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        runCatching {
            val cfg = sessionManager.sheetsConfig.value
            val webAppUrl = cfg.webAppUrl?.trim().orEmpty()
            if (webAppUrl.isEmpty()) {
                error("Web App URL belum dikonfigurasi untuk Push data.")
            }

            val dataJson = JsonObject(
                mapOf(
                    "codeUnits" to JsonArray(codeUnits.map { SheetMappers.buildCodeUnitRow(it, photoVaultManager) }),
                    "bapList" to JsonArray(bapList.map { SheetMappers.buildBapRow(it, photoVaultManager) }),
                    "dailyRigidList" to JsonArray(dailyRigidList.map { SheetMappers.buildRigidRow(it) }),
                    "dailyArticList" to JsonArray(dailyArticList.map { SheetMappers.buildArticRow(it) }),
                    "backlogs" to JsonArray(backlogs.map { SheetMappers.buildBacklogRow(it, photoVaultManager) }),
                    "activities" to JsonArray(activities.map { SheetMappers.buildActivityRow(it, photoVaultManager) }),
                    "molList" to JsonArray(molList.map { SheetMappers.buildMolRow(it, photoVaultManager) }),
                    "busList" to JsonArray(busList.map { SheetMappers.buildBusRow(it, photoVaultManager) }),
                    "midlifeList" to JsonArray(midlifeList.map { SheetMappers.buildMidlifeRow(it, photoVaultManager) })
                )
            )
            val payload = JsonObject(
                mapOf(
                    "action" to JsonPrimitive("pushAll"),
                    "data" to dataJson
                )
            )

            val reqBody = payload.toString().toRequestBody("text/plain; charset=utf-8".toMediaType())
            val res = api.pushAll(webAppUrl, reqBody)
            if (!res.isSuccessful) {
                error("HTTP ${res.code()}: Gagal mengirim data ke Apps Script Web App.")
            }
            val body = res.body()
            if (body?.status == "error") {
                error(body.message ?: "Apps Script mengembalikan error saat pushAll.")
            }
            sessionManager.updateLastSyncedAt(java.time.Instant.now().toString())
            true
        }
    }

    private fun extractMatrix(el: JsonElement?): List<List<JsonElement>> {
        if (el == null || el !is JsonArray) return emptyList()
        return el.mapNotNull { row ->
            (row as? JsonArray)?.toList()
        }
    }

    private suspend fun fetchGvizRows(sheetId: String, tabName: String): List<List<JsonElement>> {
        if (sheetId.isBlank()) return emptyList()
        val encoded = URLEncoder.encode(tabName, "UTF-8")
        val url = "https://docs.google.com/spreadsheets/d/$sheetId/gviz/tq?tqx=out:json&sheet=$encoded"
        val res = runCatching { api.fetchRaw(url) }.getOrNull() ?: return emptyList()
        if (!res.isSuccessful) return emptyList()
        val text = res.body()?.string() ?: return emptyList()
        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        if (start == -1 || end <= start) return emptyList()
        val parsed = runCatching { json.parseToJsonElement(text.substring(start, end + 1)).jsonObject }.getOrNull()
            ?: return emptyList()
        if (parsed["status"]?.jsonPrimitive?.content != "ok") return emptyList()
        val rows = parsed["table"]?.jsonObject?.get("rows")?.jsonArray ?: return emptyList()
        return rows.map { rowEl ->
            val cells = rowEl.jsonObject["c"]?.jsonArray ?: JsonArray(emptyList())
            cells.map { cell ->
                if (cell is JsonObject) cell["v"] ?: JsonPrimitive("") else JsonPrimitive("")
            }
        }
    }
}
