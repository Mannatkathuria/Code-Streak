package com.codetracker.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceId
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import com.codetracker.MainActivity
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first

class StatsWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        var lcSolved = 0
        var cfSolved = 0
        var lcDone = false
        var cfDone = false
        var lcUser = ""
        var cfHandle = ""
        var lcStreak = 0
        var cfStreak = 0

        try {
            val repo = getRepository(context)
            val settings = repo.userSettings.first()
            lcUser = settings.leetcodeUsername
            cfHandle = settings.codeforcesHandle

            if (settings.leetcodeUsername.isNotBlank()) {
                repo.fetchLeetCodeStats(settings.leetcodeUsername).onSuccess {
                    lcSolved = it.totalSolved
                    lcDone = it.todayCompleted
                    lcStreak = it.streak
                }
            }
            if (settings.codeforcesHandle.isNotBlank()) {
                repo.fetchCodeforcesStats(settings.codeforcesHandle).onSuccess {
                    cfSolved = it.totalSolved
                    cfDone = it.todayCompleted
                    cfStreak = it.streak
                }
            }
        } catch (_: Exception) {}

        val allDone = (!lcUser.isNotBlank() || lcDone) && (!cfHandle.isNotBlank() || cfDone)
        val statusColor = if (allDone) Color(0xFF00E676) else Color(0xFFFF6D00)

        // Snapshot for use in composable lambda
        val lcUserSnap = lcUser
        val cfHandleSnap = cfHandle
        val lcSolvedSnap = lcSolved
        val cfSolvedSnap = cfSolved
        val lcDoneSnap = lcDone
        val cfDoneSnap = cfDone
        val lcStreakSnap = lcStreak
        val cfStreakSnap = cfStreak

        provideContent {
            GlanceTheme {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(Color(0xFF090E1A))
                        .cornerRadius(20)
                        .appWidgetBackground()
                        .clickable(actionStartActivity<MainActivity>())
                ) {
                    Column(
                        modifier = GlanceModifier.fillMaxSize().padding(14.dp)
                    ) {
                        // Header row
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "CODE TRACKER",
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFF00E5FF)),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(GlanceModifier.defaultWeight())
                            Text(
                                if (allDone) "ALL DONE ✅" else "IN PROGRESS",
                                style = TextStyle(
                                    color = ColorProvider(statusColor),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Spacer(GlanceModifier.height(10.dp))

                        // LeetCode row
                        if (lcUserSnap.isNotBlank()) {
                            Row(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF0F1629))
                                    .cornerRadius(10)
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🧩", style = TextStyle(fontSize = 16.sp))
                                Spacer(GlanceModifier.width(8.dp))
                                Column(modifier = GlanceModifier.defaultWeight()) {
                                    Text(
                                        "LeetCode",
                                        style = TextStyle(
                                            color = ColorProvider(Color(0xFFFFA116)),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        "$lcSolvedSnap solved · 🔥$lcStreakSnap",
                                        style = TextStyle(
                                            color = ColorProvider(Color(0xFF8899BB)),
                                            fontSize = 9.sp
                                        )
                                    )
                                }
                                Text(
                                    if (lcDoneSnap) "✅" else "⏳",
                                    style = TextStyle(fontSize = 16.sp)
                                )
                            }
                            Spacer(GlanceModifier.height(8.dp))
                        }

                        // Codeforces row
                        if (cfHandleSnap.isNotBlank()) {
                            Row(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF0F1629))
                                    .cornerRadius(10)
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("⚡", style = TextStyle(fontSize = 16.sp))
                                Spacer(GlanceModifier.width(8.dp))
                                Column(modifier = GlanceModifier.defaultWeight()) {
                                    Text(
                                        "Codeforces",
                                        style = TextStyle(
                                            color = ColorProvider(Color(0xFF1890FF)),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        "$cfSolvedSnap solved · 🔥$cfStreakSnap",
                                        style = TextStyle(
                                            color = ColorProvider(Color(0xFF8899BB)),
                                            fontSize = 9.sp
                                        )
                                    )
                                }
                                Text(
                                    if (cfDoneSnap) "✅" else "⏳",
                                    style = TextStyle(fontSize = 16.sp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun getRepository(context: Context): com.codetracker.data.repository.TrackerRepository {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )
        return entryPoint.trackerRepository()
    }
}
