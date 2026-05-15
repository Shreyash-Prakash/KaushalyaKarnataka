package com.sjc.kaushalyakarnataka.data.model

data class WorkerProfile(
    val id: String = "",
    val name: String = "",
    val trade: TradeCategory = TradeCategory.OTHER,
    val location: String = "",
    val phone: String = "",
    val photoUri: String = "",
    val bio: String = "",
    val genAiBio: String = "",
    val serviceCards: List<ServiceCard> = emptyList(),
    val portfolioPhotos: List<String> = emptyList(),
    val isVerified: Boolean = false,
    val averageRating: Double = 0.0,
    val reviewCount: Int = 0,
    val ownerUid: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun displayRating(): String =
        if (reviewCount == 0) "New" else String.format("%.1f ★ (%d)", averageRating, reviewCount)
}
