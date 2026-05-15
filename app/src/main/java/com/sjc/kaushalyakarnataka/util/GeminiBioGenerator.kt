package com.sjc.kaushalyakarnataka.util

import com.google.ai.client.generativeai.GenerativeModel
import com.sjc.kaushalyakarnataka.BuildConfig
import com.sjc.kaushalyakarnataka.data.model.WorkerProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiBioGenerator {
    suspend fun generateBio(profile: WorkerProfile): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            return@withContext fallbackBio(profile)
        }
        runCatching {
            val services = profile.serviceCards.joinToString { "${it.title} (${it.priceLabel})" }
            val model = GenerativeModel(
                modelName = "gemini-1.5-flash",
                apiKey = apiKey
            )
            val prompt = """
                Write a friendly 3-sentence skill summary bio for a local blue-collar worker in Karnataka, India.
                Name: ${profile.name}
                Trade: ${profile.trade.displayName}
                Location: ${profile.location}
                Services: $services
                Existing note: ${profile.bio}
                Keep it simple, trustworthy, and under 80 words. No bullet points.
            """.trimIndent()
            model.generateContent(prompt).text?.trim().orEmpty().ifBlank { fallbackBio(profile) }
        }.getOrElse { fallbackBio(profile) }
    }

    private fun fallbackBio(profile: WorkerProfile): String {
        val services = profile.serviceCards.take(2).joinToString(", ") { it.title }
        return buildString {
            append("${profile.name} is a trusted ${profile.trade.displayName.lowercase()} serving ${profile.location}. ")
            if (services.isNotBlank()) append("Offers $services and more at fair local rates. ")
            append("Contact directly for quick, reliable service in your neighbourhood.")
        }
    }
}
