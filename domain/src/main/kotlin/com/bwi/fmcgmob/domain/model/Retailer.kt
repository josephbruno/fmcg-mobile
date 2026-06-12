package com.bwi.fmcgmob.domain.model

data class Retailer(
    val id: Long,
    val name: String,
    val phone: String?,
    val visitStatus: VisitStatus = VisitStatus.PENDING,
)

enum class VisitStatus(val apiValue: String) {
    PENDING("pending"),
    VISITED("visited"),
    MISSED("missed"),
    ;

    companion object {
        fun fromApi(value: String?): VisitStatus = entries.find { it.apiValue == value } ?: PENDING
    }
}
