package com.bwi.fmcgmob.data.remote

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.data.remote.dto.ApiResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.HttpException
import java.io.IOException

suspend fun <T> safeApiCall(block: suspend () -> ApiResponse<T>): AppResult<T> {
    return try {
        val response = block()
        if (response.success && response.data != null) {
            AppResult.Success(response.data)
        } else {
            AppResult.Error(response.message ?: "Request failed")
        }
    } catch (e: HttpException) {
        val message = e.response()?.errorBody()?.string()?.let { parseErrorMessage(it) }
            ?: e.message()
            ?: "HTTP ${e.code()}"
        AppResult.Error(message, e.code())
    } catch (e: IOException) {
        AppResult.Error("Network error. Check your connection and API URL.")
    } catch (e: Exception) {
        AppResult.Error(e.message ?: "Unexpected error")
    }
}

private val errorMoshi: Moshi by lazy {
    Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
}

private val errorAdapter by lazy {
    val type = Types.newParameterizedType(ApiResponse::class.java, Any::class.java)
    errorMoshi.adapter<ApiResponse<Any>>(type)
}

private fun parseErrorMessage(body: String): String {
    return try {
        errorAdapter.fromJson(body)?.message ?: body.take(120)
    } catch (e: Exception) {
        body.take(120)
    }
}
