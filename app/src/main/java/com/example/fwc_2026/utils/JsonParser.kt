package com.example.fwc_2026.utils

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.BufferedReader
import java.io.InputStreamReader

object JsonParser {
    inline fun <reified T> parseAsset(context: Context, fileName: String): T {
        val jsonString = context.assets.open(fileName).use { inputStream ->
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
        }
        return Gson().fromJson(jsonString, object : TypeToken<T>() {}.type)
    }
}
