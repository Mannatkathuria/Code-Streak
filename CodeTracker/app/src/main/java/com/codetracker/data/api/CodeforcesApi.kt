package com.codetracker.data.api

import com.codetracker.data.models.*
import retrofit2.http.GET
import retrofit2.http.Query

interface CodeforcesApi {

    @GET("user.info")
    suspend fun getUserInfo(
        @Query("handles") handles: String
    ): CodeforcesResponse<List<CodeforcesUserResponse>>

    @GET("user.status")
    suspend fun getUserSubmissions(
        @Query("handle") handle: String,
        @Query("from") from: Int = 1,
        @Query("count") count: Int = 100
    ): CodeforcesResponse<List<CodeforcesSubmissionResponse>>

    @GET("user.rating")
    suspend fun getUserRating(
        @Query("handle") handle: String
    ): CodeforcesResponse<List<Any>>
}
