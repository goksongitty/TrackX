package com.goksongitty.trackx.domain.model

data class Category(
    val id: Long = 0,
    val name: String,
    val iconKey: String? = null,
    val isArchived: Boolean = false,
    val createdAt: Long,
)
