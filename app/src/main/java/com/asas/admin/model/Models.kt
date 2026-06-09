// app/src/main/java/com/asas/admin/model/Models.kt
package com.asas.admin.model

import com.google.gson.annotations.SerializedName

// ── User ─────────────────────────────────────────────────────────────────────

data class User(
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val role: String = "buyer",   // "admin" atau "buyer"
    val phone: String? = null,
    @SerializedName("avatar_url")
    val avatarUrl: String? = null
)

// ── Product ───────────────────────────────────────────────────────────────────

data class Product(
    val id: Int = 0,
    val name: String = "",
    val description: String? = null,
    val category: String = "game",          // "game" atau "app"
    val platform: String = "Android",
    @SerializedName("price_per_day")
    val pricePerDay: Double = 0.0,
    val stock: Int = 1,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    val status: String = "available",
    @SerializedName("created_by")
    val createdBy: Int? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)

// ── API Request Bodies ────────────────────────────────────────────────────────

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val phone: String = "",
    val role: String = "buyer"
)

data class ProductRequest(
    val name: String,
    val description: String,
    val category: String,
    val platform: String,
    @SerializedName("price_per_day")
    val pricePerDay: Double,
    val stock: Int,
    @SerializedName("image_url")
    val imageUrl: String = "",
    val status: String = "available",
    @SerializedName("created_by")
    val createdBy: Int = 0
)

// ── API Response Wrappers ─────────────────────────────────────────────────────

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val data: LoginData?
)

data class LoginData(
    val token: String,
    val user: User
)

data class ProductResponse(
    val success: Boolean,
    val message: String?,
    val data: Any?   // bisa List<Product> atau Product tunggal
)

data class ProductListResponse(
    val success: Boolean,
    val data: List<Product>,
    val total: Int
)

data class BaseResponse(
    val success: Boolean,
    val message: String,
    val data: Any? = null
)
