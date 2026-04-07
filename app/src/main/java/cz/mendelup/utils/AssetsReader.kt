package cz.mendelup.utils

import android.content.Context
import kotlinx.serialization.json.Json

object AssetsReader {
    
    @PublishedApi
    internal val json = Json { 
        ignoreUnknownKeys = true 
        isLenient = true
    }
    
    fun readJsonFromAssets(context: Context, fileName: String): String {
        return context.assets.open(fileName).bufferedReader().use { it.readText() }
    }
    
    inline fun <reified T> parseJson(jsonString: String): T {
        return json.decodeFromString(jsonString)
    }
}
