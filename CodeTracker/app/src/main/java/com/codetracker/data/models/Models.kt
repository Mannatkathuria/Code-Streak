package com.codetracker.data.models

data class UserSettings(
    val codeforcesHandle: String = "",
    val leetcodeUsername: String = "",
    val notificationsEnabled: Boolean = true,
    val notifyHourStart: Int = 8,
    val notifyHourEnd: Int = 23
)

data class CodeforcesUser(
    val handle: String,
    val rating: Int,
    val maxRating: Int,
    val rank: String,
    val maxRank: String,
    val contribution: Int,
    val friendOfCount: Int
)

data class CodeforcesSubmission(
    val id: Long,
    val contestId: Int?,
    val problem: CodeforcesProblem,
    val verdict: String,
    val creationTimeSeconds: Long
)

data class CodeforcesProblem(
    val contestId: Int?,
    val index: String,
    val name: String,
    val rating: Int?
)

data class LeetCodeStats(
    val username: String,
    val totalSolved: Int,
    val easySolved: Int,
    val mediumSolved: Int,
    val hardSolved: Int,
    val acceptanceRate: Double,
    val ranking: Int,
    val streak: Int,
    val todayCompleted: Boolean
)

data class CodeforcesStats(
    val handle: String,
    val rating: Int,
    val maxRating: Int,
    val rank: String,
    val solvedToday: Int,
    val totalSolved: Int,
    val streak: Int,
    val todayCompleted: Boolean,
    val recentSubmissions: List<CodeforcesSubmission> = emptyList()
)

data class CombinedStats(
    val leetcode: LeetCodeStats?,
    val codeforces: CodeforcesStats?,
    val lastUpdated: Long = System.currentTimeMillis()
)

// API Response wrappers
data class CodeforcesResponse<T>(
    val status: String,
    val result: T?
)

data class CodeforcesUserResponse(
    val handle: String,
    val rating: Int = 0,
    val maxRating: Int = 0,
    val rank: String = "newbie",
    val maxRank: String = "newbie",
    val contribution: Int = 0,
    val friendOfCount: Int = 0
)

data class CodeforcesSubmissionResponse(
    val id: Long,
    val contestId: Int?,
    val problem: CodeforcesProblemResponse,
    val verdict: String?,
    val creationTimeSeconds: Long
)

data class CodeforcesProblemResponse(
    val contestId: Int?,
    val index: String,
    val name: String,
    val rating: Int?
)

// LeetCode GraphQL response models
data class LeetCodeGraphQLResponse(
    val data: LeetCodeData?
)

data class LeetCodeData(
    val matchedUser: MatchedUser?
)

data class MatchedUser(
    val username: String,
    val submitStats: SubmitStats?,
    val profile: UserProfile?,
    val userCalendar: UserCalendar?
)

data class SubmitStats(
    val acSubmissionNum: List<SubmissionCount>?
)

data class SubmissionCount(
    val difficulty: String,
    val count: Int,
    val submissions: Int
)

data class UserProfile(
    val ranking: Int
)

data class UserCalendar(
    val streak: Int,
    val totalActiveDays: Int,
    val submissionCalendar: String
)
