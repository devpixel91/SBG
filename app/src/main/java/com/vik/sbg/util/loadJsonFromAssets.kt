package com.vik.sbg.util

import android.content.Context
import com.google.gson.Gson
import java.lang.reflect.Type


fun <T> loadJsonFromAssets(context: Context, fileName: String, type: Type): T {
    val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
    return Gson().fromJson(json, type)
}
