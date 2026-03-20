package com.codetracker.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.codetracker.data.api.CodeforcesApi
import com.codetracker.data.api.LeetCodeApi
import com.codetracker.data.models.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class TrackerRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val codeforcesApi: CodeforcesApi,
    private val leetCodeApi: LeetCodeApi
) {
    private object Keys {
        val CF_HANDLE = stringPreferencesKey("cf_handle")
        val LC_USERNAME = stringPreferencesKey("lc_username")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val NOTIFY_START = intPreferencesKey("notify_start")
        val NOTIFY_END = intPreferencesKey("notify_end")
    }

    val userSettings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            codeforcesHandle = prefs[Keys.CF_HANDLE] ?: "",
            leetcodeUsername = prefs[Keys.LC_USERNAME] ?: "",
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            notifyHourStart = prefs[Keys.NOTIFY_START] ?: 8,
            notifyHourEnd = prefs[Keys.NOTIFY_END] ?: 23
        )
    }

    suspend fun saveSettings(settings: UserSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CF_HANDLE] = settings.codeforcesHandle
            prefs[Keys.LC_USERNAME] = settings.leetcodeUsername
            prefs[Keys.NOTIFICATIONS_ENABLED] = settings.notificationsEnabled
            prefs[Keys.NOTIFY_START] = settings.notifyHourStart
            prefs[Keys.NOTIFY_END] = settings.notifyHourEnd
        }
    }

    suspend fun fetchCodeforcesStats(handle: String): Result<CodeforcesStats> {
        return try {
            val userResponse = codeforcesApi.getUserInfo(handle)
            if (userResponse.status != "OK" || userResponse.result.isNullOrEmpty()) {
                return Result.failure(Exception("User not found: $handle"))
            }
            val user = userResponse.result[0]

            val submissionsResponse = codeforcesApi.getUserSubmissions(handle, count = 200)
            val submissions = submissionsResponse.result ?: emptyList()

            val today = Calendar.getInstance()
            val todayStart = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }.timeInMillis / 1000

            val todayAC = submissions.filter { sub ->
                sub.creationTimeSeconds >= todayStart && sub.verdict == "OK"
            }

            val todayCompleted = todayAC.isNotEmpty()
            val solvedToday = todayAC.map { "${it.problem.contestId}${it.problem.index}" }.distinct().size

            // Calculate streak
            val acByDay = submissions.filter { it.verdict == "OK" }
                .groupBy { sub ->
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = sub.creationTimeSeconds * 1000
                    Triple(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
                }.keys.sortedDescending()

            var streak = 0
            val checkCal = Calendar.getInstance()
            if (!todayCompleted) checkCal.add(Calendar.DAY_OF_YEAR, -1)

            for (day in acByDay) {
                val (y, m, d) = day
                if (checkCal.get(Calendar.YEAR) == y &&
                    checkCal.get(Calendar.MONTH) == m &&
                    checkCal.get(Calendar.DAY_OF_MONTH) == d) {
                    streak++
                    checkCal.add(Calendar.DAY_OF_YEAR, -1)
                } else break
            }

            val totalSolved = submissions.filter { it.verdict == "OK" }
                .map { "${it.problem.contestId}${it.problem.index}" }.distinct().size

            Result.success(
                CodeforcesStats(
                    handle = user.handle,
                    rating = user.rating,
                    maxRating = user.maxRating,
                    rank = user.rank,
                    solvedToday = solvedToday,
                    totalSolved = totalSolved,
                    streak = streak,
                    todayCompleted = todayCompleted,
                    recentSubmissions = submissions.take(20).map { sub ->
                        CodeforcesSubmission(
                            id = sub.id,
                            contestId = sub.contestId,
                            problem = CodeforcesProblem(
                                contestId = sub.problem.contestId,
                                index = sub.problem.index,
                                name = sub.problem.name,
                                rating = sub.problem.rating
                            ),
                            verdict = sub.verdict ?: "UNKNOWN",
                            creationTimeSeconds = sub.creationTimeSeconds
                        )
                    }
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchLeetCodeStats(username: String): Result<LeetCodeStats> {
        return try {
            val query = mapOf(
                "query" to """
                    query getUserProfile(${'$'}username: String!) {
                        matchedUser(username: ${'$'}username) {
                            username
                            submitStats: submitStatsGlobal {
                                acSubmissionNum {
                                    difficulty
                                    count
                                    submissions
                                }
                            }
                            profile { ranking }
                            userCalendar(year: ${Calendar.getInstance().get(Calendar.YEAR)}) {
                                streak
                                totalActiveDays
                                submissionCalendar
                            }
                        }
                    }
                """.trimIndent(),
                "variables" to mapOf("username" to username)
            )

            val response = leetCodeApi.getUserStats(query)
            val user = response.data?.matchedUser
                ?: return Result.failure(Exception("User not found: $username"))

            val stats = user.submitStats?.acSubmissionNum ?: emptyList()
            val total = stats.find { it.difficulty == "All" }?.count ?: 0
            val easy = stats.find { it.difficulty == "Easy" }?.count ?: 0
            val medium = stats.find { it.difficulty == "Medium" }?.count ?: 0
            val hard = stats.find { it.difficulty == "Hard" }?.count ?: 0

            val totalSubs = stats.find { it.difficulty == "All" }?.submissions ?: 1
            val acceptanceRate = if (totalSubs > 0) total.toDouble() / totalSubs * 100 else 0.0

            // Check today's submission from calendar
            val cal = user.userCalendar
            val todayKey = (System.currentTimeMillis() / 1000 / 86400 * 86400).toString()
            val todayCompleted = try {
                cal?.submissionCalendar?.let { calStr ->
                    val cleanJson = calStr.trim().removeSurrounding("\"").replace("\\\"", "\"")
                    cleanJson.contains("\"$todayKey\"") || cleanJson.contains(todayKey)
                } ?: false
            } catch (e: Exception) { false }

            Result.success(
                LeetCodeStats(
                    username = user.username,
                    totalSolved = total,
                    easySolved = easy,
                    mediumSolved = medium,
                    hardSolved = hard,
                    acceptanceRate = acceptanceRate,
                    ranking = user.profile?.ranking ?: 0,
                    streak = cal?.streak ?: 0,
                    todayCompleted = todayCompleted
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
