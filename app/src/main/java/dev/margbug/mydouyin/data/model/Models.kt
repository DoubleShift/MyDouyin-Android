package dev.margbug.mydouyin.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorResponse(
    val error: String = ""
)

@Serializable
data class StreamPlayResponse(
    val routeId: String = "",
    val proxyUrl: String = "",
    val durationMs: Long = 0,
    val quality: String = "",
    val qualities: List<String> = emptyList(),
    val encrypted: Boolean = false
)

@Serializable
data class DanmakuItem(
    val id: String = "",
    val atMs: Long = 0,
    val mode: Int = 1,
    val color: Long = 0xFFFFFF,
    val text: String = ""
)

@Serializable
data class DanmakuResponse(
    val items: List<DanmakuItem> = emptyList(),
    val cursor: String = "",
    val hasMore: Boolean = false,
    val total: Int = 0
)

@Serializable
data class UnifiedComment(
    val id: String = "",
    val rpid: Long = 0,
    val author: String = "",
    val authorId: String = "",
    val avatar: String = "",
    val text: String = "",
    val place: String = "",
    val replyTo: String = "",
    val score: String = "",
    val likes: Long = 0,
    val replies: Long = 0,
    val createdAt: Long = 0,
    val level: Int = 0,
    val vip: Boolean = false,
    val pinned: Boolean = false,
    val pics: List<String> = emptyList()
)

@Serializable
data class CommentsResponse(
    val items: List<UnifiedComment> = emptyList(),
    val nextOffset: String = "",
    val cursor: String = "",
    val hasMore: Boolean = false,
    val total: Long = 0,
    val guestLimited: Boolean = false
)

// --- Douyin ---

@Serializable
data class DyPhoto(
    val url: String = "",
    val fallbackUrl: String = "",
    val width: Int = 0,
    val height: Int = 0,
    val liveVideoUrl: String = ""
)

@Serializable
data class DyAlbum(
    val photos: List<DyPhoto> = emptyList(),
    val musicUrl: String = "",
    val musicTitle: String = ""
)

@Serializable
data class DyLiveInfo(
    val roomId: String = "",
    val webRid: String = "",
    val hls: String = "",
    val defaultQuality: String = "",
    val viewers: String = ""
)

@Serializable
data class DyQuality(
    val name: String = "",
    val playUrl: String = "",
    val size: Long = 0
)

@Serializable
data class DyVideo(
    val id: String = "",
    val desc: String = "",
    val author: String = "",
    val authorId: String = "",
    val authorUid: String = "",
    val playUrl: String = "",
    val width: Int = 0,
    val height: Int = 0,
    val durationMs: Long = 0,
    val likes: Int = 0,
    val comments: Int = 0,
    val collects: Int = 0,
    val shares: Int = 0,
    val cover: String = "",
    val poster: String = "",
    val wideCover: String = "",
    val avatar: String = "",
    val createdAt: Long = 0,
    val isAlbum: Boolean = false,
    val album: DyAlbum? = null,
    val isLive: Boolean = false,
    val live: DyLiveInfo? = null,
    val qualities: List<DyQuality> = emptyList()
)

@Serializable
data class DyTab(
    val id: Int = 0,
    val name: String = ""
)

@Serializable
data class DyVideoListResponse(
    val items: List<DyVideo> = emptyList(),
    val tabs: List<DyTab> = emptyList()
)

@Serializable
data class DyVideoDetailResponse(
    val video: DyVideo
)

@Serializable
data class DyHotItem(
    val word: String = "",
    val value: Int = 0
)

@Serializable
data class DyHotResponse(
    val items: List<DyHotItem> = emptyList()
)

@Serializable
data class DyUser(
    val id: String = "",
    val uid: String = "",
    val name: String = "",
    val signature: String = "",
    val avatar: String = "",
    val following: Int = 0,
    val followers: Int = 0,
    val liked: Int = 0,
    val works: Int = 0
)

@Serializable
data class DySelfResponse(
    val loggedIn: Boolean = false,
    val saved: Boolean = false,
    val error: String = "",
    val user: DyUser? = null
)

@Serializable
data class DyLivePlayResponse(
    val routeId: String = "",
    val proxyUrl: String = "",
    val video: DyVideo? = null
)

// --- Hub ---

@Serializable
data class HubHistoryItem(
    val src: String = "",
    val id: String = "",
    val ep: Int = 0,
    val epId: String = "",
    val cid: Long = 0,
    val title: String = "",
    val author: String = "",
    val cover: String = "",
    val durMs: Long = 0,
    val posMs: Long = 0,
    val at: Long = 0
)

@Serializable
data class HubHistoryResponse(
    val items: List<HubHistoryItem> = emptyList()
)

@Serializable
data class HubSearchResponse(
    val douyin: List<DyVideo> = emptyList(),
    val errors: Map<String, String> = emptyMap()
)
