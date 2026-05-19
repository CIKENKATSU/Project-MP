package com.kelompok.healthtrack.data.api

import com.kelompok.healthtrack.data.model.*
import retrofit2.http.*

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @GET("profile")
    suspend fun getProfile(@Header("Authorization") token: String): UserProfile

    @PUT("profile")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body profile: UserProfile
    ): UserProfile

    @GET("activities")
    suspend fun getActivities(@Header("Authorization") token: String): List<Activity>

    @POST("activities")
    suspend fun addActivity(
        @Header("Authorization") token: String,
        @Body activity: Activity
    ): Activity

    @DELETE("activities/{id}")
    suspend fun deleteActivity(
        @Header("Authorization") token: String,
        @Path("id") id: String
    )

    @GET("nutrition")
    suspend fun getNutrition(@Header("Authorization") token: String): List<Nutrition>

    @POST("nutrition")
    suspend fun addNutrition(
        @Header("Authorization") token: String,
        @Body nutrition: Nutrition
    ): Nutrition

    @DELETE("nutrition/{id}")
    suspend fun deleteNutrition(
        @Header("Authorization") token: String,
        @Path("id") id: String
    )

    @GET("sleep")
    suspend fun getSleep(@Header("Authorization") token: String): List<SleepRecord>

    @POST("sleep")
    suspend fun addSleep(
        @Header("Authorization") token: String,
        @Body sleep: SleepRecord
    ): SleepRecord
}
