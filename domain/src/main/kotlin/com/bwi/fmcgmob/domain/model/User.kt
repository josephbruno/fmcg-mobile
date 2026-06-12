package com.bwi.fmcgmob.domain.model

data class User(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String?,
    val role: String,
)
