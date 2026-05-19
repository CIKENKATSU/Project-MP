package com.kelompok.healthtrack.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("age") val age: Int?,
    @SerializedName("weight") val weight: Float?,
    @SerializedName("height") val height: Float?,
    @SerializedName("goal") val goal: String?
)

data class AuthResponse(
    @SerializedName("_id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("token") val token: String
)

data class UserProfile(
    @SerializedName("_id") val id: String? = null,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("age") val age: Int? = null,
    @SerializedName("weight") val weight: Float? = null,
    @SerializedName("height") val height: Float? = null,
    @SerializedName("goal") val goal: String? = null
)

data class Activity(
    @SerializedName("_id") val id: String? = null,
    @SerializedName("type") val type: String,
    @SerializedName("duration") val duration: Int,
    @SerializedName("calories") val calories: Int,
    @SerializedName("steps") val steps: Int? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("date") val date: String? = null,
    @SerializedName("user") val user: String? = null
)

data class Nutrition(
    @SerializedName("_id") val id: String? = null,
    @SerializedName("foodName") val foodName: String,
    @SerializedName("calories") val calories: Int,
    @SerializedName("protein") val protein: Float? = null,
    @SerializedName("carbs") val carbs: Float? = null,
    @SerializedName("fat") val fat: Float? = null,
    @SerializedName("mealType") val mealType: String, // Breakfast, Lunch, Dinner, Snack
    @SerializedName("imageUrl") val imageUrl: String? = null,
    @SerializedName("date") val date: String? = null,
    @SerializedName("user") val user: String? = null
)

data class SleepRecord(
    @SerializedName("_id") val id: String? = null,
    @SerializedName("bedtime") val bedtime: String,
    @SerializedName("wakeTime") val wakeTime: String,
    @SerializedName("duration") val duration: Float, // in hours
    @SerializedName("quality") val quality: Int, // 1-5
    @SerializedName("date") val date: String? = null,
    @SerializedName("user") val user: String? = null
)
