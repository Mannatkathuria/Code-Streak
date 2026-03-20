package com.codetracker.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.codetracker.data.models.*
import com.codetracker.ui.theme.*
import com.codetracker.ui.viewmodel.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToSettings: () -> Unit,
    onNavigateToAnalysis: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val settings by viewModel.settings.collectAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(NeonCyan.copy(alpha = pulseAlpha)))
                        Spacer(Modifier.width(8.dp))
                        Text("CODE TRACKER", style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary, letterSpacing = 3.sp, fontWeight = FontWeight.Black)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refreshStats() }) {
                        Icon(Icons.Default.Refresh, "Refresh", tint = NeonCyan)
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, "Settings", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        containerColor = Background
    ) { padding ->

        if (settings.codeforcesHandle.isBlank() && settings.leetcodeUsername.isBlank()) {
            SetupPrompt(onNavigateToSettings, Modifier.padding(padding))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { DateHeader() }

            when (val state = uiState) {
                is UiState.Loading -> item { LoadingCard() }
                is UiState.Error   -> item { ErrorCard(state.message) { viewModel.refreshStats() } }
                is UiState.Success -> {
                    val data = state.data

                    item {
                        TodayChallengeCard(
                            lcCompleted = data.leetcode?.todayCompleted ?: false,
                            cfCompleted = data.codeforces?.todayCompleted ?: false,
                            hasLC = settings.leetcodeUsername.isNotBlank(),
                            hasCF = settings.codeforcesHandle.isNotBlank()
                        )
                    }

                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            data.leetcode?.let {
                                StreakCard(Modifier.weight(1f), "LeetCode", it.streak, LeetCodeOrange, "🧩")
                            }
                            data.codeforces?.let {
                                StreakCard(Modifier.weight(1f), "Codeforces", it.streak, CodeforcesBlue, "⚡")
                            }
                        }
                    }

                    data.leetcode?.let { item { LeetCodeStatsCard(it) } }
                    data.codeforces?.let { item { CodeforcesStatsCard(it) } }

                    item { AnalysisButton(onClick = onNavigateToAnalysis) }

                    item {
                        Text(
                            "Last updated: ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(state.data.lastUpdated))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun DateHeader() {
    val today = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    Column {
        Text(today.uppercase(), style = MaterialTheme.typography.labelSmall, color = NeonCyan, letterSpacing = 2.sp)
        Text("Your Coding Dashboard", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
    }
}

@Composable
fun TodayChallengeCard(lcCompleted: Boolean, cfCompleted: Boolean, hasLC: Boolean, hasCF: Boolean) {
    val allDone = (!hasLC || lcCompleted) && (!hasCF || cfCompleted)
    val borderColor = if (allDone) NeonGreen else StreakFire
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(0.3f, 0.8f,
        infiniteRepeatable(tween(1500, easing = EaseInOutSine), RepeatMode.Reverse), label = "glow")

    Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(
                if (allDone) NeonGreen.copy(0.15f) else StreakFire.copy(0.15f), Surface1)))
            .border(1.5.dp, borderColor.copy(if (!allDone) glowAlpha else 0.8f), RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Column {
                Text(if (allDone) "🎉 ALL DONE TODAY!" else "⏳ TODAY'S CHALLENGE",
                    style = MaterialTheme.typography.labelLarge, color = borderColor, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                if (hasLC) StatusChip("LeetCode", lcCompleted, LeetCodeOrange)
                if (hasLC && hasCF) Spacer(Modifier.height(4.dp))
                if (hasCF) StatusChip("Codeforces", cfCompleted, CodeforcesBlue)
            }
            Text(if (allDone) "✅" else "🔥", fontSize = 48.sp)
        }
    }
}

@Composable
fun StatusChip(label: String, done: Boolean, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(if (done) NeonGreen else color.copy(0.5f)))
        Spacer(Modifier.width(6.dp))
        Text("$label: ${if (done) "Completed ✓" else "Pending"}",
            style = MaterialTheme.typography.bodyMedium, color = if (done) NeonGreen else TextSecondary)
    }
}

@Composable
fun StreakCard(modifier: Modifier, platform: String, streak: Int, color: Color, icon: String) {
    val animatedStreak by animateIntAsState(streak, animationSpec = tween(1000), label = "streak")
    Box(
        modifier = modifier.clip(RoundedCornerShape(20.dp)).background(Surface1)
            .border(1.dp, color.copy(0.4f), RoundedCornerShape(20.dp)).padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(icon, fontSize = 28.sp)
            Spacer(Modifier.height(8.dp))
            Text("$animatedStreak", style = MaterialTheme.typography.displayMedium,
                color = color, fontWeight = FontWeight.Black)
            Text("day streak", style = MaterialTheme.typography.labelSmall, color = TextSecondary, letterSpacing = 1.sp)
            Spacer(Modifier.height(4.dp))
            Text(platform, style = MaterialTheme.typography.labelSmall, color = color.copy(0.8f))
        }
    }
}

@Composable
fun LeetCodeStatsCard(stats: LeetCodeStats) {
    GlassCard("LEETCODE", LeetCodeOrange, "🧩") {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
            StatItem("Easy",   stats.easySolved.toString(),   NeonGreen)
            Box(Modifier.height(40.dp).width(1.dp).background(Border))
            StatItem("Medium", stats.mediumSolved.toString(), LeetCodeOrange)
            Box(Modifier.height(40.dp).width(1.dp).background(Border))
            StatItem("Hard",   stats.hardSolved.toString(),   Color(0xFFFF5252))
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            InfoChip("Total Solved",  stats.totalSolved.toString(),                    NeonCyan)
            InfoChip("Acceptance",    "%.1f%%".format(stats.acceptanceRate),            NeonPurple)
            InfoChip("Ranking",       "#${formatNumber(stats.ranking)}",               LeetCodeOrange)
        }
        Spacer(Modifier.height(12.dp))
        DifficultyBar(stats.easySolved, stats.mediumSolved, stats.hardSolved)
    }
}

@Composable
fun CodeforcesStatsCard(stats: CodeforcesStats) {
    GlassCard("CODEFORCES", CodeforcesBlue, "⚡") {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Column {
                Text(stats.rating.toString(), style = MaterialTheme.typography.displayMedium,
                    color = CodeforcesBlue, fontWeight = FontWeight.Black)
                Text(stats.rank.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelLarge,
                    color = getRatingColor(stats.rating), letterSpacing = 1.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Max: ${stats.maxRating}",     style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text("Solved: ${stats.totalSolved}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text("Today: ${stats.solvedToday}", style = MaterialTheme.typography.bodySmall, color = NeonGreen)
            }
        }
        Spacer(Modifier.height(12.dp))
        RatingBadge(stats.rank, stats.rating)
        if (stats.recentSubmissions.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text("Recent Submissions", style = MaterialTheme.typography.labelLarge,
                color = TextSecondary, letterSpacing = 1.sp)
            Spacer(Modifier.height(8.dp))
            stats.recentSubmissions.take(5).forEach { SubmissionRow(it) }
        }
    }
}

@Composable
fun SubmissionRow(submission: CodeforcesSubmission) {
    val isAC = submission.verdict == "OK"
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(if (isAC) NeonGreen else Color(0xFFFF5252)))
        Spacer(Modifier.width(8.dp))
        Text(submission.problem.name, style = MaterialTheme.typography.bodySmall,
            color = TextSecondary, modifier = Modifier.weight(1f), maxLines = 1)
        submission.problem.rating?.let {
            Text(it.toString(), style = MaterialTheme.typography.labelSmall, color = getRatingColor(it))
        }
    }
}

@Composable
fun GlassCard(title: String, accentColor: Color, emoji: String, content: @Composable ColumnScope.() -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Surface1)
            .border(1.dp, accentColor.copy(0.3f), RoundedCornerShape(20.dp)).padding(20.dp)
    ) {
        Column {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = accentColor, letterSpacing = 2.sp)
                Text(emoji, fontSize = 20.sp)
            }
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
fun InfoChip(label: String, value: String, color: Color) {
    Column(
        Modifier.clip(RoundedCornerShape(12.dp)).background(color.copy(0.1f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
fun DifficultyBar(easy: Int, medium: Int, hard: Int) {
    val total = (easy + medium + hard).coerceAtLeast(1).toFloat()
    val easyF = easy / total
    val medF  = medium / total
    Column {
        Text("Difficulty Distribution", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Surface3)) {
            Row(Modifier.fillMaxSize()) {
                if (easyF > 0) Box(Modifier.fillMaxHeight().fillMaxWidth(easyF).background(NeonGreen))
                val remFrac = (1f - easyF).coerceAtLeast(0.001f)
                if (medF > 0) Box(Modifier.fillMaxHeight().fillMaxWidth(medF / remFrac).background(LeetCodeOrange))
                Box(Modifier.fillMaxHeight().weight(1f).background(Color(0xFFFF5252)))
            }
        }
    }
}

@Composable
fun RatingBadge(rank: String, rating: Int) {
    val color = getRatingColor(rating)
    Row(
        Modifier.clip(RoundedCornerShape(8.dp)).background(color.copy(0.15f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(rank.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelLarge, color = color)
    }
}

@Composable
fun AnalysisButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple.copy(0.2f), contentColor = NeonPurple),
        border = BorderStroke(1.dp, NeonPurple.copy(0.6f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Icon(Icons.Default.BarChart, "Analysis")
        Spacer(Modifier.width(8.dp))
        Text("VIEW DETAILED ANALYSIS", letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun LoadingCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")
    val shimmerAlpha by infiniteTransition.animateFloat(0.3f, 0.7f,
        infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "shimmer")
    Box(
        Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(20.dp))
            .background(Surface1.copy(shimmerAlpha)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = NeonCyan, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(12.dp))
            Text("Fetching your stats...", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun ErrorCard(message: String, onRetry: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFFF5252).copy(0.1f))
            .border(1.dp, Color(0xFFFF5252).copy(0.4f), RoundedCornerShape(20.dp)).padding(20.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("⚠️", fontSize = 32.sp)
            Spacer(Modifier.height(8.dp))
            Text(message, color = TextSecondary, textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onRetry, border = BorderStroke(1.dp, Color(0xFFFF5252))) {
                Text("Retry", color = Color(0xFFFF5252))
            }
        }
    }
}

@Composable
fun SetupPrompt(onNavigateToSettings: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🚀", fontSize = 64.sp)
            Spacer(Modifier.height(16.dp))
            Text("Get Started", style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("Add your LeetCode and Codeforces usernames to track your coding streaks",
                style = MaterialTheme.typography.bodyMedium, color = TextSecondary,
                textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onNavigateToSettings,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Background),
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)
            ) {
                Text("Setup Profile", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
    }
}

fun getRatingColor(rating: Int): Color = when {
    rating >= 3000 -> Color(0xFFFF0000)
    rating >= 2600 -> Color(0xFFFF3333)
    rating >= 2400 -> Color(0xFFFF6600)
    rating >= 2100 -> Color(0xFFFFBB55)
    rating >= 1900 -> Color(0xFFAA00AA)
    rating >= 1600 -> Color(0xFF1890FF)
    rating >= 1400 -> Color(0xFF03A89E)
    rating >= 1200 -> Color(0xFF008000)
    else           -> Color(0xFF808080)
}

fun formatNumber(n: Int): String = when {
    n >= 1_000_000 -> "%.1fM".format(n / 1_000_000.0)
    n >= 1_000     -> "%.1fK".format(n / 1_000.0)
    else           -> n.toString()
}
