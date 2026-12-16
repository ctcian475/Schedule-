package com.roz.habits

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WaterStore {
    private fun prefs(c: Context) =
        c.getSharedPreferences("roz_water", Context.MODE_PRIVATE)

    private fun today(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun sync(c: Context, date: String, total: Int, goal: Int) {
        prefs(c).edit()
            .putString("date", date)
            .putInt("total", total)
            .putInt("goal", goal)
            .apply()
        WaterWidget.refresh(c)
    }

    fun snapshot(c: Context): Pair<Int, Int> {
        val p = prefs(c)
        val goal = p.getInt("goal", 2500)
        val total = if (p.getString("date", "") == today()) p.getInt("total", 0) else 0
        return Pair(total, goal)
    }

    fun add(c: Context, ml: Int) {
        val p = prefs(c)
        val t = today()
        var total = if (p.getString("date", "") == t) p.getInt("total", 0) else 0
        total += ml
        val arr = try {
            JSONArray(p.getString("pending", "[]"))
        } catch (e: Exception) {
            JSONArray()
        }
        val o = JSONObject()
        o.put("d", t)
        o.put("ml", ml)
        o.put("t", SimpleDateFormat("HH:mm", Locale.US).format(Date()))
        arr.put(o)
        p.edit()
            .putString("date", t)
            .putInt("total", total)
            .putString("pending", arr.toString())
            .apply()
    }

    fun takePending(c: Context): String {
        val p = prefs(c)
        val s = p.getString("pending", "[]") ?: "[]"
        p.edit().putString("pending", "[]").apply()
        return s
    }
}
