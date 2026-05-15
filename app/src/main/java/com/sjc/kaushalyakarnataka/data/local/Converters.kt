package com.sjc.kaushalyakarnataka.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sjc.kaushalyakarnataka.data.model.ServiceCard

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromServiceCards(cards: List<ServiceCard>): String = gson.toJson(cards)

    @TypeConverter
    fun toServiceCards(json: String): List<ServiceCard> {
        val type = object : TypeToken<List<ServiceCard>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    @TypeConverter
    fun fromStringList(list: List<String>): String = gson.toJson(list)

    @TypeConverter
    fun toStringList(json: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
}
