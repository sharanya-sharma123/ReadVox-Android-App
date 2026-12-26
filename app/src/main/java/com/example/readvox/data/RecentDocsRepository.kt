package com.example.readvox.data

import android.content.Context
import com.example.readvox.model.RecentDocument
import org.json.JSONArray
import org.json.JSONObject

object RecentDocsRepository {

    private const val PREFS_NAME = "readvox_recent_docs_prefs"
    private const val KEY_RECENTS_JSON = "recent_documents_list"

    fun getRecents(context: Context): List<RecentDocument> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonString = prefs.getString(KEY_RECENTS_JSON, null) ?: return emptyList()

        return try {
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<RecentDocument>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    RecentDocument(
                        uriString = obj.optString("uriString", ""),
                        fileName = obj.optString("fileName", "Document.pdf"),
                        fileSizeFormatted = obj.optString("fileSizeFormatted", ""),
                        pageCount = obj.optInt("pageCount", 1),
                        lastReadPageIndex = obj.optInt("lastReadPageIndex", 0),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
            list.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveOrUpdateRecent(context: Context, doc: RecentDocument) {
        val currentList = getRecents(context).toMutableList()
        currentList.removeAll { it.uriString == doc.uriString }
        currentList.add(0, doc)

        // Keep last 15 items
        val trimmedList = currentList.take(15)

        val jsonArray = JSONArray()
        for (item in trimmedList) {
            val obj = JSONObject().apply {
                put("uriString", item.uriString)
                put("fileName", item.fileName)
                put("fileSizeFormatted", item.fileSizeFormatted)
                put("pageCount", item.pageCount)
                put("lastReadPageIndex", item.lastReadPageIndex)
                put("timestamp", item.timestamp)
            }
            jsonArray.put(obj)
        }

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_RECENTS_JSON, jsonArray.toString()).apply()
    }

    fun updateLastReadPage(context: Context, uriString: String, pageIndex: Int) {
        val list = getRecents(context)
        val existing = list.find { it.uriString == uriString } ?: return
        val updated = existing.copy(
            lastReadPageIndex = pageIndex,
            timestamp = System.currentTimeMillis()
        )
        saveOrUpdateRecent(context, updated)
    }

    fun clearAll(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_RECENTS_JSON).apply()
    }
}
