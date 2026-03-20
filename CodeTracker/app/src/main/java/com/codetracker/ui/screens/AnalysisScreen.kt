package com.codetracker.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("ANALYSIS", style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary, letterSpacing = 3.sp, fontWeight = FontWeight.Black)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        containerColor = Background
    ) { padding ->
        when (val state = uiState) {
            is UiState.Success -> {
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    state.data.leetcode?.let { lc ->
                        LeetCodeAnalysisSection(lc)
                    }
                    state.data.codeforces?.let { cf ->
                        CodeforcesAnalysisSection(cf)
                    }
                    CombinedInsightsSection(state.data)
                    Spacer(Modifier.height(16.dp))
                }
            }
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NeonCyan)
                }
            }
            else -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text("No data available. Please set up your profile first.",
                        color = TextSecondary, textAlign = TextAlign.Center,
                        modifier = Modifier.padding(32.dp))
                }
            }
        }
    }
}

@Composable
fun LeetCodeAnalysisSection(stats: LeetCodeStats) {
    SectionHeader("LEETCODE ANALYSIS", LeetCodeOrange, "🧩")

    // Donut chart style difficulty breakdown
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DifficultyAnalysisCard(Modifier.weight(1f), "Easy", stats.easySolved, NeonGreen, "🟢")
        DifficultyAnalysisCard(Modifier.weight(1f), "Medium", stats.mediumSolved, LeetCodeOrange, "🟡")
        DifficultyAnalysisCard(Modifier.weight(1f), "Hard", stats.hardSolved, Color(0xFFFF5252), "🔴")
    }

    Spacer(Modifier.height(12.dp))

    // Stats grid
    AnalysisGrid(
        items = listOf(
            AnalysisItem("Total Solved", stats.totalSolved.toString(), NeonCyan),
            AnalysisItem("Acceptance", "%.1f%%".format(stats.acceptanceRate), NeonGreen),
            AnalysisItem("Global Rank", "#${formatNumber(stats.ranking)}", LeetCodeOrange),
            AnalysisItem("Current Streak", "${stats.streak} days", StreakFire),
            AnalysisItem("Today", if (stats.todayCompleted) "✅ Done" else "⏳ Pending",
                if (stats.todayCompleted) NeonGreen else StreakFire),
            AnalysisItem("Difficulty Ratio", run {
                val t = (stats.easySolved + stats.mediumSolved + stats.hardSolved).coerceAtLeast(1)
                "${(stats.hardSolved * 100 / t)}% Hard"
            }, NeonPurple)
        )
    )

    Spacer(Modifier.height(12.dp))

    // Progress towards milestones
    MilestoneSection(
        title = "Solved Milestones",
        current = stats.totalSolved,
        milestones = listOf(50, 100, 200, 300, 500, 1000, 1500, 2000),
        color = LeetCodeOrange
    )
}

@Composable
fun CodeforcesAnalysisSection(stats: CodeforcesStats) {
    SectionHeader("CODEFORCES ANALYSIS", CodeforcesBlue, "⚡")

    // Rating visualization
    RatingProgressCard(stats)

    Spacer(Modifier.height(12.dp))

    AnalysisGrid(
        items = listOf(
            AnalysisItem("Current Rating", stats.rating.toString(), getRatingColor(stats.rating)),
            AnalysisItem("Max Rating", stats.maxRating.toString(), NeonCyan),
            AnalysisItem("Current Rank", stats.rank.replaceFirstChar { it.uppercase() }, getRatingColor(stats.rating)),
            AnalysisItem("Max Rank", stats.maxRank.replaceFirstChar { it.uppercase() }, NeonPurple),
            AnalysisItem("Total Solved", stats.totalSolved.toString(), NeonGreen),
            AnalysisItem("Today Solved", "${stats.solvedToday} problems",
                if (stats.todayCompleted) NeonGreen else LeetCodeOrange)
        )
    )

    Spacer(Modifier.height(12.dp))

    MilestoneSection(
        title = "Rating Milestones",
        current = stats.rating,
        milestones = listOf(1200, 1400, 1600, 1900, 2100, 2400, 2600, 3000),
        color = CodeforcesBlue,
        labels = listOf("Pupil", "Spec.", "Expert", "Master", "C.M.", "I.M.", "G.M.", "LGM")
    )
}

@Composable
fun RatingProgressCard(stats: CodeforcesStats) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface1)
            .border(1.dp, CodeforcesBlue.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(20.dp)
    ) {
        Column {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Current Rating", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(
                        stats.rating.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        color = getRatingColor(stats.rating),
                        fontWeight = FontWeight.Black
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Peak Rating", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(
                        stats.maxRating.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        color = NeonCyan
                    )
                    val diff = stats.maxRating - stats.rating
                    if (diff > 0) {
                        Text(
                            "-$diff from peak",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFF5252)
                        )
                    } else {
                        Text("At peak! 🎉", style = MaterialTheme.typography.labelSmall, color = NeonGreen)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            // Next rank progress
            val (nextRating, nextRank) = getNextRank(stats.rating)
            val prevRating = getPrevRankRating(stats.rating)
            val progress = if (nextRating > prevRating)
                (stats.rating - prevRating).toFloat() / (nextRating - prevRating)
            else 1f
            Text(
                "Progress to ${nextRank.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = progress.coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = getRatingColor(nextRating),
                trackColor = Surface3
            )
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${stats.rating}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text("$nextRating needed", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}

@Composable
fun CombinedInsightsSection(data: CombinedStats) {
    SectionHeader("INSIGHTS & TIPS", NeonPurple, "💡")

    val insights = buildInsights(data)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        insights.forEach { insight ->
            InsightCard(insight)
        }
    }
}

data class Insight(val emoji: String, val title: String, val body: String, val color: Color)

fun buildInsights(data: CombinedStats): List<Insight> {
    val list = mutableListOf<Insight>()
    val lc = data.leetcode
    val cf = data.codeforces

    if (lc != null) {
        val hardPct = if (lc.totalSolved > 0) lc.hardSolved * 100 / lc.totalSolved else 0
        if (hardPct < 10) list.add(Insight("📈", "Challenge Yourself",
            "Only $hardPct% of your solves are Hard problems. Push your limits!", LeetCodeOrange))
        if (lc.streak > 7) list.add(Insight("🔥", "Hot Streak!",
            "${lc.streak}-day streak on LeetCode. Keep the momentum going!", StreakFire))
        if (lc.acceptanceRate < 50) list.add(Insight("🎯", "Improve Acceptance Rate",
            "Your acceptance rate is %.1f%%. Try solving problems on paper first.".format(lc.acceptanceRate), NeonPurple))
    }

    if (cf != null) {
        if (cf.rating < 1200) list.add(Insight("🌱", "Just Getting Started",
            "Focus on solving Div.2 A and B problems consistently to reach Pupil.", CodeforcesBlue))
        if (cf.rating in 1200..1599) list.add(Insight("⚡", "Rising Fast",
            "At ${cf.rating}, aim for Div.2 C problems and virtual contests.", CodeforcesBlue))
        if (cf.rating >= 1900) list.add(Insight("🏆", "High Performer",
            "Impressive ${cf.rating} rating! Study editorial approaches for higher-div problems.", NeonGreen))
        val diff = cf.maxRating - cf.rating
        if (diff > 200) list.add(Insight("🔽", "Below Peak",
            "You're $diff points below your peak of ${cf.maxRating}. Time for a comeback!", NeonPink))
    }

    if (lc != null && cf != null) {
        list.add(Insight("⚖️", "Balanced Grind",
            "You're active on both platforms. LeetCode builds interview skills, Codeforces builds competitive edge!", NeonCyan))
    }

    if (list.isEmpty()) {
        list.add(Insight("✨", "Keep Coding",
            "Consistent daily practice is the key to improvement. You're on the right track!", NeonGreen))
    }

    return list
}

@Composable
fun InsightCard(insight: Insight) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(insight.color.copy(alpha = 0.08f))
            .border(1.dp, insight.color.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(insight.emoji, fontSize = 22.sp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(insight.title, style = MaterialTheme.typography.titleMedium,
                color = insight.color, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(insight.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
fun SectionHeader(title: String, color: Color, emoji: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, fontSize = 20.sp)
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.labelLarge, color = color, letterSpacing = 2.sp)
    }
    Spacer(Modifier.height(8.dp))
}

data class AnalysisItem(val label: String, val value: String, val color: Color)

@Composable
fun AnalysisGrid(items: List<AnalysisItem>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { item ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Surface1)
                            .border(1.dp, item.color.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(item.value, style = MaterialTheme.typography.titleLarge,
                                color = item.color, fontWeight = FontWeight.Bold)
                            Text(item.label, style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun DifficultyAnalysisCard(modifier: Modifier, label: String, count: Int, color: Color, emoji: String) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.08f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 20.sp)
        Spacer(Modifier.height(6.dp))
        Text(count.toString(), style = MaterialTheme.typography.headlineMedium,
            color = color, fontWeight = FontWeight.Black)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
fun MilestoneSection(
    title: String,
    current: Int,
    milestones: List<Int>,
    color: Color,
    labels: List<String>? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface1)
            .border(1.dp, color.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = color, letterSpacing = 1.sp)
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            milestones.forEachIndexed { i, m ->
                val reached = current >= m
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (reached) color else Surface3)
                            .border(1.dp, if (reached) color else Border, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (reached) Text("✓", fontSize = 12.sp, color = Background)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        labels?.getOrNull(i) ?: m.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = if (reached) color else TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

fun getNextRank(rating: Int): Pair<Int, String> = when {
    rating < 1200 -> Pair(1200, "Pupil")
    rating < 1400 -> Pair(1400, "Specialist")
    rating < 1600 -> Pair(1600, "Expert")
    rating < 1900 -> Pair(1900, "Candidate Master")
    rating < 2100 -> Pair(2100, "Master")
    rating < 2400 -> Pair(2400, "International Master")
    rating < 2600 -> Pair(2600, "Grandmaster")
    else -> Pair(3000, "LGM")
}

fun getPrevRankRating(rating: Int): Int = when {
    rating < 1200 -> 0
    rating < 1400 -> 1200
    rating < 1600 -> 1400
    rating < 1900 -> 1600
    rating < 2100 -> 1900
    rating < 2400 -> 2100
    rating < 2600 -> 2400
    else -> 2600
}
