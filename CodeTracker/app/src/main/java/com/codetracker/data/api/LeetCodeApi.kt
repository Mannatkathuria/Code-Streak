package com.codetracker.data.api

import com.codetracker.data.models.LeetCodeGraphQLResponse
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface LeetCodeApi {

    @Headers("Content-Type: application/json")
    @POST("graphql")
    suspend fun getUserStats(@Body query: Map<String, Any>): LeetCodeGraphQLResponse
}
