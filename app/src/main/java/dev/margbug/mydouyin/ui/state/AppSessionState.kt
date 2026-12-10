package dev.margbug.mydouyin.ui.state

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.margbug.mydouyin.data.model.DyTab
import dev.margbug.mydouyin.data.model.DyVideo
import dev.margbug.mydouyin.data.model.HubHistoryItem
import dev.margbug.mydouyin.data.model.HubSearchResponse

enum class DouyinSubTab(val label: String) {
    RECOMMEND("推荐"),
    PICKS("精选"),
    LIVE("直播")
}

@Stable
class DouyinSessionState {
    var lastRefreshSignal by mutableIntStateOf(0)
    var activeTab by mutableStateOf(DouyinSubTab.RECOMMEND)
    var feedVideos by mutableStateOf<List<DyVideo>>(emptyList())
    var feedPageIndex by mutableIntStateOf(0)
    var feedLoading by mutableStateOf(false)
    var feedError by mutableStateOf<String?>(null)

    var picksTabs by mutableStateOf<List<DyTab>>(emptyList())
    var selectedPicksTab by mutableIntStateOf(0)
    var loadedPicksTab by mutableIntStateOf(-1)
    var picksVideos by mutableStateOf<List<DyVideo>>(emptyList())
    var picksLoading by mutableStateOf(false)
    val picksGridState = LazyGridState()

    var liveRooms by mutableStateOf<List<DyVideo>>(emptyList())
    var liveLoaded by mutableStateOf(false)
    var liveLoading by mutableStateOf(false)
    var liveError by mutableStateOf<String?>(null)
    val liveGridState = LazyGridState()

    var selectedGridVideo by mutableStateOf<DyVideo?>(null)
    var activeLiveRoom by mutableStateOf<DyVideo?>(null)
    val savedPositions = mutableMapOf<String, Long>()
}

@Stable
class SearchSessionState {
    var query by mutableStateOf("")
    var selectedIdx by mutableIntStateOf(0)
    var loading by mutableStateOf(false)
    var result by mutableStateOf<HubSearchResponse?>(null)
    var hotDy by mutableStateOf<List<String>>(emptyList())
    var hotDyValues by mutableStateOf<List<Int>>(emptyList())
    var searchHistory by mutableStateOf<List<String>>(emptyList())
    val listState = LazyListState()
}

@Stable
class HistorySessionState {
    var items by mutableStateOf<List<HubHistoryItem>>(emptyList())
    var loaded by mutableStateOf(false)
    var loading by mutableStateOf(false)
    val listState = LazyListState()
}

@Stable
class AppSessionState {
    val douyin = DouyinSessionState()
    val search = SearchSessionState()
    val history = HistorySessionState()
}
