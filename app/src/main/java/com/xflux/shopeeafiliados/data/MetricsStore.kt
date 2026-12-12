package com.xflux.shopeeafiliados.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class MetricsStore(context: Context) {
    private val prefs = context.getSharedPreferences("xflux_metrics", Context.MODE_PRIVATE)

    fun load(): List<DailyMetric> {
        val array = JSONArray(prefs.getString("daily", "[]"))
        return (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            DailyMetric(o.optString("date"), o.optInt("clicks"), o.optInt("orders"),
                o.optInt("items"), o.optDouble("sales"), o.optDouble("commission"),
                o.optInt("newBuyers"))
        }
    }

    fun save(rows: List<DailyMetric>) {
        val array = JSONArray()
        rows.forEach { r ->
            array.put(JSONObject().put("date", r.date).put("clicks", r.clicks)
                .put("orders", r.orders).put("items", r.items)
                .put("sales", r.sales).put("commission", r.commission)
                .put("newBuyers", r.newBuyers))
        }
        prefs.edit().putString("daily", array.toString()).apply()
    }
}
