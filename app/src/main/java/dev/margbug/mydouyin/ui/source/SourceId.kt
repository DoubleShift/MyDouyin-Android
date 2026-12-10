package dev.margbug.mydouyin.ui.source

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Tv
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import dev.margbug.mydouyin.ui.theme.AppMode

/**
 * 源导航的唯一事实来源：8 个视频源，3 个已接入。
 * 未接入源只展示骨架页，不伪造内容。
 */
enum class SourceId(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val brand: Color,
    val available: Boolean,
    val mode: AppMode?
) {
    DOUYIN("抖音", "推荐", Icons.Default.MusicNote, Color(0xFF000000), true, AppMode.DOUYIN),
    HONGGUO("红果短剧", "推荐", Icons.Default.PlayCircle, Color(0xFFFF5E3A), true, AppMode.HONGGUO),
    TIKTOK("TikTok", "推荐", Icons.Default.MusicNote, Color(0xFF111111), false, null),
    BILI("哔哩哔哩", "推荐", Icons.Default.LiveTv, Color(0xFFFB7299), true, AppMode.BILI),
    YOUTUBE("YouTube", "订阅", Icons.Default.PlayArrow, Color(0xFFFF0033), false, null),
    RENREN("人人视频", "推荐", Icons.Default.Movie, Color(0xFF17181C), false, null),
    TVBOX("TVBox", "影视", Icons.Default.Tv, Color(0xFF6C5CE7), false, null),
    LIVE("聚合直播", "直播", Icons.Default.GridView, Color(0xFF1C1C1E), false, null)
}
