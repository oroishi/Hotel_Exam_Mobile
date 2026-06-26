package com.example.hotel_exam.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class TripRepository(context: Context) {

    private val file: File = File(context.filesDir, FILE_NAME)

    fun loadAll(): List<Trip> {
        if (!file.exists()) return emptyList()
        return try {
            val text = file.readText(Charsets.UTF_8)
            if (text.isBlank()) return emptyList()
            val arr = JSONArray(text)
            val list = mutableListOf<Trip>()
            for (i in 0 until arr.length()) {
                list.add(Trip.fromJson(arr.getJSONObject(i)))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveAll(trips: List<Trip>) {
        val arr = JSONArray()
        trips.forEach { arr.put(it.toJson()) }
        file.writeText(arr.toString(2), Charsets.UTF_8)
    }

    fun loadSettings(context: Context): AppSettings {
        val sf = File(context.filesDir, SETTINGS_FILE)
        if (!sf.exists()) return AppSettings()
        return try {
            val obj = JSONObject(sf.readText(Charsets.UTF_8))
            AppSettings(
                darkTheme = obj.optBoolean("darkTheme", false),
                currency = obj.optString("currency", "₽")
            )
        } catch (e: Exception) {
            AppSettings()
        }
    }

    fun saveSettings(context: Context, settings: AppSettings) {
        val sf = File(context.filesDir, SETTINGS_FILE)
        val obj = JSONObject().apply {
            put("darkTheme", settings.darkTheme)
            put("currency", settings.currency)
        }
        sf.writeText(obj.toString(), Charsets.UTF_8)
    }

    companion object {
        private const val FILE_NAME = "trips.json"
        private const val SETTINGS_FILE = "settings.json"
    }
}

data class AppSettings(
    val darkTheme: Boolean = false,
    val currency: String = "₽"
)
