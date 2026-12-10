package dev.margbug.mydouyin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import dev.margbug.mydouyin.core.CoreManager
import dev.margbug.mydouyin.data.CoreRepository
import dev.margbug.mydouyin.data.model.HubHistoryItem
import dev.margbug.mydouyin.ui.components.formatDuration
import dev.margbug.mydouyin.ui.components.formatRelativeDate
import dev.margbug.mydouyin.ui.cupertino.cupertinoPressScale
import dev.margbug.mydouyin.ui.state.HistorySessionState
import dev.margbug.mydouyin.ui.theme.LocalCupertinoColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HistoryScreen(
    repo: CoreRepository,
    state: HistorySessionState,
    onOpenItem: (HubHistoryItem) -> Unit
) {
    val c = LocalCupertinoColors.current
    val scope = rememberCoroutineScope()

    // 乐观清空 + 5 秒内可撤销，超时才真正落库
    var pendingClear by remember { mutableStateOf<List<HubHistoryItem>?>(null) }
    var showToast by remember { mutableStateOf(false) }

    fun refreshHistory(showSpinner: Boolean = true) {
        scope.launch {
            if (showSpinner && state.items.isEmpty()) state.loading = true
            runCatching { repo.hubHistory() }.onSuccess {
                state.items = it
                state.loaded = true
            }
            state.loading = false
        }
    }

    LaunchedEffect(Unit) { refreshHistory(showSpinner = !state.loaded) }

    LaunchedEffect(pendingClear) {
        val backup = pendingClear ?: return@LaunchedEffect
        delay(5000)
        if (pendingClear === backup) {
            runCatching { repo.clearHistory() }
            pendingClear = null
            showToast = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .statusBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 12.dp)
        ) {
            Text(
                text = "观看历史",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                color = c.label
            )
            Spacer(Modifier.weight(1f))
            if (state.items.isNotEmpty()) {
                Text(
                    text = "清空全部",
                    color = c.accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            pendingClear = state.items
                            state.items = emptyList()
                            showToast = true
                        }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                )
            }
        }

        when {
            state.loading && state.items.isEmpty() -> Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = c.accent)
            }
            state.items.isEmpty() -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(bottom = 80.dp),
                ) {
                    Spacer(Modifier.weight(1f))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(c.cardBackground)
                    ) {
                        Text("🕘", fontSize = 24.sp)
                    }
                    Text("还没有观看记录", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.secondaryLabel)
                    Text("看过的视频会出现在这里，方便随时接着看", fontSize = 13.sp, color = c.tertiaryLabel)
                    Spacer(Modifier.weight(1f))
                }
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(state.items, key = { item -> item.src + "_" + item.id + "_" + item.at }) { item ->
                    HistoryCard(item = item, onClick = { onOpenItem(item) })
                }
            }
        }
    }

    if (showToast && pendingClear != null) {
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, bottom = 88.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1C1C1E))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text("已清空观看历史", color = Color.White, fontSize = 13.sp)
                Spacer(Modifier.weight(1f))
                Text(
                    text = "撤销",
                    color = Color(0xFFFF6B8A),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            pendingClear?.let { state.items = it }
                            pendingClear = null
                            showToast = false
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun HistoryCard(item: HubHistoryItem, onClick: () -> Unit) {
    val c = LocalCupertinoColors.current
    val imgSrc = when (item.src) {
        "hongguo" -> "hg"
        "bili" -> "bili"
        else -> "dy"
    }
    val srcLabel = when (item.src) {
        "hongguo" -> "红果"
        "bili" -> "B站"
        else -> "抖音"
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .cupertinoPressScale(0.985f)
            .clip(RoundedCornerShape(10.dp))
            .background(c.cardBackground)
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        Box(modifier = Modifier.size(width = 80.dp, height = 107.dp)) {
            AsyncImage(
                model = CoreManager.imageUrl(imgSrc, item.cover),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
            )
            if (item.durMs > 0) {
                Text(
                    text = formatDuration(item.durMs),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = item.title.ifBlank { item.id },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = c.label
            )
            val epLabel = if (item.ep > 0) " · 第" + item.ep + "集" else ""
            val who = item.author.ifBlank { srcLabel }
            Text(
                text = who + epLabel + " · " + formatRelativeDate(item.at),
                fontSize = 12.sp,
                color = c.tertiaryLabel
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = c.tertiaryLabel,
            modifier = Modifier.size(18.dp)
        )
    }
}
