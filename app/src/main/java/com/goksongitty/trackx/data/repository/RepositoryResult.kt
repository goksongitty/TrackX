package com.goksongitty.trackx.data.repository

sealed interface RepositoryResult<out T> {
    data class Success<T>(val value: T) : RepositoryResult<T>
    data class Error(val message: String) : RepositoryResult<Nothing>
}
