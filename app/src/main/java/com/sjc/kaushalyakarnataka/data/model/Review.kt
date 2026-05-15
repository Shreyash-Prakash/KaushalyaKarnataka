package com.sjc.kaushalyakarnataka.data.model

data class Review(
    val id: String = "",
    val workerId: String = "",
    val customerName: String = "",
    val rating: Int = 5,
    val comment: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
