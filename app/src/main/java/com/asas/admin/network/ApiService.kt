package com.asas.admin.network

import com.asas.admin.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("api/login.php")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/register.php")
    suspend fun register(@Body request: RegisterRequest): Response<BaseResponse>

    @GET("api/products.php")
    suspend fun getProducts(
        @Query("search") search: String = "",
        @Query("category") category: String = ""
    ): Response<ProductListResponse>

    @GET("api/products.php")
    suspend fun getProductById(@Query("id") id: Int): Response<ProductResponse>

    @POST("api/products.php")
    suspend fun createProduct(@Body request: ProductRequest): Response<BaseResponse>

    @PUT("api/products.php")
    suspend fun updateProduct(
        @Query("id") id: Int,
        @Body request: ProductRequest
    ): Response<BaseResponse>

    @DELETE("api/products.php")
    suspend fun deleteProduct(@Query("id") id: Int): Response<BaseResponse>
}
