package com.zjyc.cqs.core.network

// 统一结果封装 — 保留给 Repository 层使用
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: AppException) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

sealed class AppException(message: String) : Exception(message)
class NetworkException(message: String) : AppException(message)
class AuthException(message: String) : AppException(message)
class BusinessException(val code: Int, message: String) : AppException(message)
