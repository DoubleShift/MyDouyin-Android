package dev.margbug.mydouyin.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.margbug.mydouyin.core.CoreManager
import dev.margbug.mydouyin.core.CoreState
import dev.margbug.mydouyin.data.CoreRepository
import dev.margbug.mydouyin.data.SettingsStore
import dev.margbug.mydouyin.data.model.DyVideo
import dev.margbug.mydouyin.ui.cupertino.CupertinoTabItem
import dev.margbug.mydouyin.ui.cupertino.LocalHazeState
import dev.margbug.mydouyin.ui.cupertino.LocalLiquidGlassEnabled
import dev.margbug.mydouyin.ui.cupertino.LocalOnDarkMedia
import dev.margbug.mydouyin.ui.cupertino.PreviewFlatTabBar
import dev.margbug.mydouyin.ui.source.SourceComingSoonScreen
import dev.margbug.mydouyin.ui.source.SourceId
import dev.margbug.mydouyin.ui.source.SourceLauncherScreen
import dev.margbug.mydouyin.ui.state.AppSessionState
import dev.margbug.mydouyin.ui.state.DouyinSubTab
import dev.margbug.mydouyin.ui.theme.AppMode
import dev.margbug.mydouyin.ui.theme.LocalCupertinoColors
import dev.margbug.mydouyin.ui.theme.MyDouyinTheme
import kotlinx.coroutines.launch

private enum class RootTab(val title: String) {
    HOME("首页"),
    HISTORY("历史"),
    SETTINGS("设置"),
    MINE("我的")
}

private val RootTabs = listOf(RootTab.HOME, RootTab.HISTORY, RootTab.SETTINGS, RootTab.MINE)

private sealed interface OverlayRoute {
    data object None : OverlayRoute
    data object DouyinLogin : OverlayRoute
    data class HongguoPlayer(val seriesId: String, val episodeIndex: Int) : OverlayRoute
    data class BiliPlayer(val bvid: String, val cid: Long) : OverlayRoute
}

@Composable
fun MainShell(
    repo: CoreRepository,
    settingsStore: SettingsStore
) {
    val coreState by CoreManager.state.collectAsState()
    val settings by settingsStore.settings.collectAsState()
    val sessionState = remember { AppSessionState() }

    var activeMode by remember { mutableStateOf(AppMode.DOUYIN) }
    var rootTab by remember { mutableStateOf(RootTab.HOME) }
    var inLauncher by remember { mutableStateOf(true) }
    var currentSource by remember { mutableStateOf(SourceId.DOUYIN) }
    var overlay by remember { mutableStateOf<OverlayRoute>(OverlayRoute.None) }
    var showSearch by remember { mutableStateOf(false) }
    var hasInnerFullScreenOverlay by remember { mutableStateOf(false) }

    var dyRefreshSignal by remember { mutableIntStateOf(0) }
    var hgRefreshSignal by remember { mutableIntStateOf(0) }
    var biliRefreshSignal by remember { mutableIntStateOf(0) }

    val hazeState = remember { HazeState() }
    val scope = rememberCoroutineScope()

    fun openDouyinVideoInFeed(v: DyVideo) {
        val current = sessionState.douyin.feedVideos
        sessionState.douyin.feedVideos = listOf(v) + current.filterNot { it.id == v.id }
        sessionState.douyin.feedPageIndex = 0
        sessionState.douyin.activeTab = DouyinSubTab.RECOMMEND
        sessionState.douyin.selectedGridVideo = null
        sessionState.douyin.activeLiveRoom = null
        currentSource = SourceId.DOUYIN
        activeMode = AppMode.DOUYIN
        inLauncher = false
        rootTab = RootTab.HOME
    }

    BackHandler(enabled = showSearch || overlay != OverlayRoute.None || rootTab != RootTab.HOME || !inLauncher) {
        when {
            showSearch -> showSearch = false
            overlay != OverlayRoute.None -> overlay = OverlayRoute.None
            rootTab != RootTab.HOME -> rootTab = RootTab.HOME
            !inLauncher -> inLauncher = true
        }
    }

    LaunchedEffect(activeMode, rootTab) {
        if (rootTab != RootTab.HOME) hasInnerFullScreenOverlay = false
    }

    MyDouyinTheme(themeMode = settings.themeMode, appMode = activeMode) {
        val c = LocalCupertinoColors.current
        val isDarkMediaBackdrop = overlay != OverlayRoute.None || hasInnerFullScreenOverlay

        val view = LocalView.current
        if (!view.isInEditMode) {
            SideEffect {
                val window = (view.context as? Activity)?.window ?: return@SideEffect
                val controller = WindowCompat.getInsetsController(window, view)
                val lightBars = !c.isDark && !isDarkMediaBackdrop
                controller.isAppearanceLightStatusBars = lightBars
                controller.isAppearanceLightNavigationBars = lightBars
            }
        }

        CompositionLocalProvider(
            LocalHazeState provides hazeState,
            LocalLiquidGlassEnabled provides settings.liquidGlassEnabled,
            LocalOnDarkMedia provides isDarkMediaBackdrop
        ) {
            Surface(
                color = c.background,
                modifier = Modifier.fillMaxSize()
            ) {
                when (val cs = coreState) {
                    is CoreState.Initializing -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = c.accent)
                                Text("正在启动 Rust 核心引擎...", color = c.secondaryLabel)
                            }
                        }
                    }
                    is CoreState.Error -> {
                        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text("核心启动失败：" + cs.message, color = c.systemRed)
                        }
                    }
                    is CoreState.Ready -> {
                        when (val ov = overlay) {
                            OverlayRoute.DouyinLogin -> DouyinLoginScreen(
                                repo = repo,
                                onLoginSuccess = { overlay = OverlayRoute.None },
                                onBack = { overlay = OverlayRoute.None }
                            )
                            is OverlayRoute.HongguoPlayer -> HongguoPlayerScreen(
                                repo = repo,
                                settings = settings,
                                seriesId = ov.seriesId,
                                initialEpisodeIndex = ov.episodeIndex,
                                onBack = { overlay = OverlayRoute.None }
                            )
                            is OverlayRoute.BiliPlayer -> BiliPlayerScreen(
                                repo = repo,
                                settings = settings,
                                initialBvid = ov.bvid,
                                initialCid = ov.cid,
                                onOpenVideo = { bvid, cid -> overlay = OverlayRoute.BiliPlayer(bvid, cid) },
                                onPreferredQnChanged = { qn ->
                                    settingsStore.update { it.copy(biliPreferredQn = qn) }
                                },
                                onBack = { overlay = OverlayRoute.None }
                            )
                            OverlayRoute.None -> {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .hazeSource(state = hazeState)
                                    ) {
                                        when (rootTab) {
                                            RootTab.HOME -> {
                                                if (inLauncher) {
                                                    SourceLauncherScreen(
                                                        onOpen = { src ->
                                                            currentSource = src
                                                            inLauncher = false
                                                            src.mode?.let { activeMode = it }
                                                        }
                                                    )
                                                } else {
                                                    when (currentSource) {
                                                        SourceId.DOUYIN -> DouyinScreen(
                                                            repo = repo,
                                                            settings = settings,
                                                            state = sessionState.douyin,
                                                            refreshSignal = dyRefreshSignal,
                                                            isScreenActive = (rootTab == RootTab.HOME && !inLauncher && currentSource == SourceId.DOUYIN && overlay == OverlayRoute.None && !showSearch),
                                                            showSubTabs = true,
                                                            onFullScreenOverlayChange = { inner ->
                                                                hasInnerFullScreenOverlay = inner
                                                            }
                                                        )
                                                        SourceId.HONGGUO -> HongguoScreen(
                                                            repo = repo,
                                                            settings = settings,
                                                            state = sessionState.hongguo,
                                                            refreshSignal = hgRefreshSignal,
                                                            isScreenActive = (rootTab == RootTab.HOME && !inLauncher && currentSource == SourceId.HONGGUO && overlay == OverlayRoute.None && !showSearch),
                                                            showSubTabs = true,
                                                            onFullScreenOverlayChange = { inner ->
                                                                hasInnerFullScreenOverlay = inner
                                                            },
                                                            onOpenSeries = { sid, ep ->
                                                                overlay = OverlayRoute.HongguoPlayer(sid, ep)
                                                            }
                                                        )
                                                        SourceId.BILI -> BiliScreen(
                                                            repo = repo,
                                                            state = sessionState.bili,
                                                            refreshSignal = biliRefreshSignal,
                                                            showSubTabs = true,
                                                            onFullScreenOverlayChange = { inner ->
                                                                hasInnerFullScreenOverlay = inner
                                                            },
                                                            onOpenVideo = { bvid, cid ->
                                                                overlay = OverlayRoute.BiliPlayer(bvid, cid)
                                                            }
                                                        )
                                                        else -> SourceComingSoonScreen(currentSource)
                                                    }
                                                }
                                            }
                                            RootTab.HISTORY -> HistoryScreen(
                                                repo = repo,
                                                state = sessionState.history,
                                                onOpenItem = { item ->
                                                    when (item.src) {
                                                        "hongguo" -> {
                                                            currentSource = SourceId.HONGGUO
                                                            inLauncher = false
                                                            activeMode = AppMode.HONGGUO
                                                            overlay = OverlayRoute.HongguoPlayer(item.id, item.ep.coerceAtLeast(1))
                                                        }
                                                        "bili" -> {
                                                            currentSource = SourceId.BILI
                                                            inLauncher = false
                                                            activeMode = AppMode.BILI
                                                            overlay = OverlayRoute.BiliPlayer(item.id, item.cid)
                                                        }
                                                        else -> {
                                                            scope.launch {
                                                                val existing = sessionState.douyin.feedVideos.firstOrNull { it.id == item.id }
                                                                val target = existing ?: runCatching { repo.dyVideo(item.id) }.getOrNull()
                                                                if (target != null) {
                                                                    openDouyinVideoInFeed(target)
                                                                } else {
                                                                    currentSource = SourceId.DOUYIN
                                                                    activeMode = AppMode.DOUYIN
                                                                    inLauncher = false
                                                                    rootTab = RootTab.HOME
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            )
                                            RootTab.SETTINGS -> SettingsScreen(
                                                repo = repo,
                                                settingsStore = settingsStore,
                                                settings = settings,
                                                onOpenDouyinLogin = { overlay = OverlayRoute.DouyinLogin }
                                            )
                                            RootTab.MINE -> ProfileScreen(
                                                historyCount = sessionState.history.items.size,
                                                onOpenHistory = { rootTab = RootTab.HISTORY },
                                                onOpenSettings = { rootTab = RootTab.SETTINGS }
                                            )
                                        }
                                    }

                                    if (showSearch) {
                                        SearchScreen(
                                            repo = repo,
                                            state = sessionState.search,
                                            onBack = { showSearch = false },
                                            onOpenDouyinVideo = ::openDouyinVideoInFeed,
                                            onOpenHongguoSeries = { sid, ep ->
                                                showSearch = false
                                                currentSource = SourceId.HONGGUO
                                                inLauncher = false
                                                activeMode = AppMode.HONGGUO
                                                overlay = OverlayRoute.HongguoPlayer(sid, ep)
                                            },
                                            onOpenBiliVideo = { bvid, cid ->
                                                showSearch = false
                                                currentSource = SourceId.BILI
                                                inLauncher = false
                                                activeMode = AppMode.BILI
                                                overlay = OverlayRoute.BiliPlayer(bvid, cid)
                                            }
                                        )
                                    }

                                    AnimatedVisibility(
                                        visible = rootTab == RootTab.HOME && !inLauncher && !showSearch && !hasInnerFullScreenOverlay,
                                        enter = fadeIn() + slideInVertically { -it },
                                        exit = fadeOut() + slideOutVertically { -it },
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .statusBarsPadding()
                                                .padding(top = 6.dp, start = 16.dp, end = 16.dp)
                                                .height(46.dp)
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(currentSource.brand)
                                            ) {
                                                Icon(
                                                    imageVector = currentSource.icon,
                                                    contentDescription = currentSource.title,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = currentSource.title,
                                                color = c.label,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = currentSource.subtitle,
                                                color = c.tertiaryLabel,
                                                fontSize = 11.sp,
                                                maxLines = 1
                                            )
                                            Spacer(Modifier.weight(1f))
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(c.cardBackground)
                                                    .clickable(
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null
                                                    ) { showSearch = true }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Search,
                                                    contentDescription = "搜索",
                                                    tint = c.secondaryLabel,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    AnimatedVisibility(
                                        visible = !hasInnerFullScreenOverlay,
                                        enter = fadeIn() + slideInVertically { it },
                                        exit = fadeOut() + slideOutVertically { it },
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                    ) {
                                        PreviewFlatTabBar(
                                            tabs = listOf(
                                                CupertinoTabItem("首页", Icons.Default.Home),
                                                CupertinoTabItem("历史", Icons.Default.History),
                                                CupertinoTabItem("设置", Icons.Default.Settings),
                                                CupertinoTabItem("我的", Icons.Default.Person)
                                            ),
                                            selectedIndex = RootTabs.indexOf(rootTab),
                                            onSelect = { idx ->
                                                showSearch = false
                                                val tab = RootTabs.getOrElse(idx) { RootTab.HOME }
                                                if (tab == RootTab.HOME) inLauncher = true
                                                rootTab = tab
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
