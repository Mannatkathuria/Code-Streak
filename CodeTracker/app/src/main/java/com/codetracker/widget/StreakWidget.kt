package com.codetracker.widget

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.*
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import com.codetracker.MainActivity
import com.codetracker.data.repository.TrackerRepository
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first

class StreakWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // Fetch data
        var lcStreak = 0
        var cfStreak = 0
        var lcDone = false
        var cfDone = false
        var lcUser = ""
        var cfHandle = ""

        try {
            val repo = getRepository(context)
            val settings = repo.userSettings.first()
            lcUser = settings.leetcodeUsername
            cfHandle = settings.codeforcesHandle

            if (settings.leetcodeUsername.isNotBlank()) {
                repo.fetchLeetCodeStats(settings.leetcodeUsername).onSuccess {
                    lcStreak = it.streak
                    lcDone = it.todayCompleted
                }
            }
            if (settings.codeforcesHandle.isNotBlank()) {
                repo.fetchCodeforcesStats(settings.codeforcesHandle).onSuccess {
                    cfStreak = it.streak
                    cfDone = it.todayCompleted
                }
            }
        } catch (_: Exception) {}

        provideContent {
            GlanceTheme {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(Color(0xFF0F1629))
                        .cornerRadius(20)
                        .appWidgetBackground()
                        .clickable(actionStartActivity<MainActivity>()),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = GlanceModifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Title
                        Text(
                            "🔥 STREAKS",
                            style = TextStyle(
                                color = ColorProvider(Color(0xFF00E5FF)),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(GlanceModifier.height(12.dp))

                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // LeetCode streak
                            if (lcUser.isNotBlank()) {
                                Column(
                                    modifier = GlanceModifier.defaultWeight(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "$lcStreak",
                                        style = TextStyle(
                                            color = ColorProvider(Color(0xFFFFA116)),
                                            fontSize = 36.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        "LeetCode",
                                        style = TextStyle(
                                            color = ColorProvider(Color(0xFF8899BB)),
                                            fontSize = 10.sp
                                        )
                                    )
                                    Text(
                                        if (lcDone) "✅" else "⏳",
                                        style = TextStyle(fontSize = 14.sp)
                                    )
                                }
                            }

                            // Divider
                            if (lcUser.isNotBlank() && cfHandle.isNotBlank()) {
                                Box(
                                    GlanceModifier
                                        .width(1.dp)
                                        .height(60.dp)
                                        .background(Color(0xFF1E2D4A))
                                )
                            }

                            // Codeforces streak
                            if (cfHandle.isNotBlank()) {
                                Column(
                                    modifier = GlanceModifier.defaultWeight(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "$cfStreak",
                                        style = TextStyle(
                                            color = ColorProvider(Color(0xFF1890FF)),
                                            fontSize = 36.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        "Codeforces",
                                        style = TextStyle(
                                            color = ColorProvider(Color(0xFF8899BB)),
                                            fontSize = 10.sp
                                        )
                                    )
                                    Text(
                                        if (cfDone) "✅" else "⏳",
                                        style = TextStyle(fontSize = 14.sp)
                                    )
                                }
                            }
                        }

                        Spacer(GlanceModifier.height(8.dp))
                        Text(
                            "days",
                            style = TextStyle(
                                color = ColorProvider(Color(0xFF445577)),
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }
    }

    private fun getRepository(context: Context): TrackerRepository {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )
        return entryPoint.trackerRepository()
    }
}
