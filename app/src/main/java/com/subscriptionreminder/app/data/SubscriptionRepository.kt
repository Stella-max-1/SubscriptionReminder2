package com.subscriptionreminder.app.data

import android.content.Context
import org.json.JSONArray

class SubscriptionRepository(context: Context) {
    private val preferences = context.getSharedPreferences("subscription_reminder", Context.MODE_PRIVATE)

    fun load(): List<Subscription> {
        if (!preferences.contains(KEY_ITEMS)) return emptyList()

        val raw = preferences.getString(KEY_ITEMS, "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    add(Subscription.fromJson(array.getJSONObject(index)))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(items: List<Subscription>) {
        val array = JSONArray()
        items.forEach { array.put(it.toJson()) }
        preferences.edit().putString(KEY_ITEMS, array.toString()).apply()
    }

    private companion object {
        const val KEY_ITEMS = "subscriptions.v1"
    }
}
