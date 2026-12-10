package dev.margbug.mydouyin.ui.screens

import android.content.pm.PackageInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.margbug.mydouyin.ui.theme.LocalCupertinoColors

@Composable
fun ProfileScreen(
    historyCount: Int,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val c = LocalCupertinoColors.current
    val context = LocalContext.current

    val versionLabel = remember {
        runCatching {
            val info: PackageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            "v" + info.versionName.orEmpty()
        }.getOrDefault("未知版本")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .statusBarsPadding()
    ) {
        Text(
            text = "我的",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
            color = c.label,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 12.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(c.cardBackground)
                    .padding(18.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(c.accent.copy(alpha = 0.10f))
                ) {
                    Text("🙂", fontSize = 24.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("本机用户", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.label)
                    Spacer(Modifier.height(3.dp))
                    Text("本地账号 · 免登录浏览公开内容", fontSize = 12.sp, color = c.tertiaryLabel)
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.cardBackground)
            ) {
                ProfileStat("观看", historyCount.toString(), Modifier.weight(1f))
                ProfileStat("收藏", "0", Modifier.weight(1f))
                ProfileStat("关注", "0", Modifier.weight(1f))
            }

            Spacer(Modifier.height(22.dp))
            Text("常用", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, color = c.tertiaryLabel, modifier = Modifier.padding(start = 2.dp, bottom = 8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.cardBackground)
            ) {
                ProfileRow("观看历史", Icons.Default.History, "🕘", c.accent, onOpenHistory, showDivider = true)
                ProfileRow("设置", Icons.Default.Settings, "⚙", c.secondaryLabel, onOpenSettings, showDivider = false)
            }

            Spacer(Modifier.height(22.dp))
            Text("关于", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, color = c.tertiaryLabel, modifier = Modifier.padding(start = 2.dp, bottom = 8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.cardBackground)
            ) {
                ProfileInfoRow("版本", versionLabel, Icons.Default.Info, "ⓘ")
                HorizontalSeparator()
                ProfileInfoRow("开源许可", "Apache-2.0", Icons.Default.Star, "#")
            }

            Spacer(Modifier.height(96.dp))
        }
    }
}

@Composable
private fun ProfileStat(label: String, value: String, modifier: Modifier = Modifier) {
    val c = LocalCupertinoColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(vertical = 14.dp)
    ) {
        Text(value, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = c.label)
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 11.sp, color = c.tertiaryLabel)
    }
}

@Composable
private fun ProfileRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    emoji: String,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    showDivider: Boolean
) {
    val c = LocalCupertinoColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 13.dp)
        ) {
            RowIcon(emoji, tint)
            Spacer(Modifier.width(12.dp))
            Text(label, fontSize = 15.sp, color = c.label, modifier = Modifier.weight(1f))
            Icon(icon, contentDescription = null, tint = c.tertiaryLabel, modifier = Modifier.size(16.dp))
        }
        if (showDivider) HorizontalSeparator()
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, emoji: String) {
    val c = LocalCupertinoColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 13.dp)
    ) {
        RowIcon(emoji, c.secondaryLabel)
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 15.sp, color = c.label, modifier = Modifier.weight(1f))
        Text(value, fontSize = 13.sp, color = c.tertiaryLabel)
    }
}

@Composable
private fun RowIcon(emoji: String, tint: androidx.compose.ui.graphics.Color) {
    val c = LocalCupertinoColors.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (tint == c.accent) c.accent.copy(alpha = 0.10f) else c.background.copy(alpha = 0.55f))
    ) {
        Text(emoji, fontSize = 14.sp, color = tint)
    }
}

@Composable
private fun HorizontalSeparator() {
    val c = LocalCupertinoColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 56.dp)
            .height(0.5.dp)
            .background(c.separator)
    )
}
