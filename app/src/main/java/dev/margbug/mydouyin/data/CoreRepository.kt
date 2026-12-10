package dev.margbug.mydouyin.data

import dev.margbug.mydouyin.core.CoreManager
import dev.margbug.mydouyin.core.CoreState
import dev.margbug.mydouyin.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

class CoreRepository {
    val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun ready(): CoreState.Ready {
        return when (val s = CoreManager.state.value) {
            is CoreState.Ready -> s
            is CoreState.Error -> throw IllegalStateException(s.message)
            is CoreState.Initializing -> throw IllegalStateException("Go core is still initializing")
        }
    }

    private fun enc(v: String): String = URLEncoder.encode(v, StandardCharsets.UTF_8.name())

    private suspend inline fun <reified T> get(path: String): T = withContext(Dispatchers.IO) {
        val r = ready()
        val req = Request.Builder()
            .url("${r.baseUrl}$path")
            .header("X-Core-Token", r.token)
            .get()
            .build()
        execute(req)
    }

    private suspend inline fun <reified T> post(path: String, bodyJson: String = "{}"): T = withContext(Dispatchers.IO) {
        val r = ready()
        val req = Request.Builder()
            .url("${r.baseUrl}$path")
            .header("X-Core-Token", r.token)
            .post(bodyJson.toRequestBody(jsonMediaType))
            .build()
        execute(req)
    }

    private suspend inline fun <reified T> delete(path: String): T = withContext(Dispatchers.IO) {
        val r = ready()
        val req = Request.Builder()
            .url("${r.baseUrl}$path")
            .header("X-Core-Token", r.token)
            .delete()
            .build()
        execute(req)
    }

    private inline fun <reified T> execute(req: Request): T {
        client.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                val errMsg = runCatching {
                    json.decodeFromString<ApiErrorResponse>(raw).error
                }.getOrNull()?.takeIf { it.isNotBlank() } ?: "HTTP ${resp.code}: $raw"
                throw IllegalStateException(errMsg)
            }
            return json.decodeFromString<T>(raw)
        }
    }

    suspend fun releaseStream(routeId: String) {
        if (routeId.isBlank()) return
        runCatching {
            post<Map<String, Boolean>>("/api/stream/release", """{"routeId":${json.encodeToString(routeId)}}""")
        }
    }

    // --- Douyin ---
    suspend fun dyFeed(): List<DyVideo> = get<DyVideoListResponse>("/api/dy/feed").items

    suspend fun dyPicks(tab: Int = 0, reset: Boolean = false): DyVideoListResponse =
        get("/api/dy/picks?tab=$tab&reset=${if (reset) 1 else 0}")

    suspend fun dySearch(q: String, reset: Boolean = false): List<DyVideo> =
        get<DyVideoListResponse>("/api/dy/search?q=${enc(q)}&reset=${if (reset) 1 else 0}").items

    suspend fun dyHot(): List<DyHotItem> = get<DyHotResponse>("/api/dy/hot").items

    suspend fun dyVideo(videoId: String): DyVideo =
        get<DyVideoDetailResponse>("/api/dy/video?id=${enc(videoId)}").video

    suspend fun dyPlay(url: String, vod: Boolean = true): StreamPlayResponse =
        post("/api/dy/play", """{"url":${json.encodeToString(url)},"vod":$vod}""")

    suspend fun dyComments(videoId: String, reset: Boolean = false): CommentsResponse =
        get("/api/dy/comments?id=${enc(videoId)}&reset=${if (reset) 1 else 0}")

    suspend fun dyReplies(videoId: String, cid: String, reset: Boolean = false): CommentsResponse =
        get("/api/dy/replies?id=${enc(videoId)}&cid=${enc(cid)}&reset=${if (reset) 1 else 0}")

    suspend fun dyDanmaku(videoId: String, durationMs: Long): List<DanmakuItem> =
        get<DanmakuResponse>("/api/dy/danmaku?id=${enc(videoId)}&durationMs=$durationMs").items

    suspend fun dyLiveList(reset: Boolean = false): List<DyVideo> =
        get<DyVideoListResponse>("/api/dy/live/list?reset=${if (reset) 1 else 0}").items

    suspend fun dyLivePlay(
        webRid: String,
        hlsUrl: String = "",
        forceDirect: Boolean = false
    ): DyLivePlayResponse = post(
        "/api/dy/live/play",
        """{"webRid":${json.encodeToString(webRid)},"hlsUrl":${json.encodeToString(hlsUrl)},"forceDirect":$forceDirect}"""
    )

    suspend fun dySelf(): DySelfResponse = get("/api/dy/self")

    suspend fun dySaveCookies(cookieString: String): DySelfResponse =
        post("/api/dy/cookies", """{"cookieString":${json.encodeToString(cookieString)}}""")

    // --- Hub ---
    suspend fun hubHistory(): List<HubHistoryItem> =
        get<HubHistoryResponse>("/api/hub/history").items

    suspend fun saveHistory(item: HubHistoryItem) {
        runCatching {
            post<Map<String, Boolean>>("/api/hub/history", json.encodeToString(item))
        }
    }

    suspend fun clearHistory() {
        delete<Map<String, Boolean>>("/api/hub/history")
    }

    suspend fun hubSearch(q: String, sources: String = "douyin"): HubSearchResponse =
        get("/api/hub/search?q=${enc(q)}&sources=${enc(sources)}")
}
