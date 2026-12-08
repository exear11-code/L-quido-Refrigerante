package com.hyperboost.pro.data

import android.content.Context
import com.hyperboost.pro.model.DisplayViewMode
import com.hyperboost.pro.model.GameColorProfile
import com.hyperboost.pro.model.GameProfile
import com.hyperboost.pro.model.RenderBackend
import com.hyperboost.pro.model.SystemMode
import org.json.JSONArray
import org.json.JSONObject

class PreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("hyperboost_prefs", Context.MODE_PRIVATE)

    fun getActiveMode(): SystemMode {
        val name = prefs.getString("active_mode", SystemMode.NORMAL.name) ?: SystemMode.NORMAL.name
        return runCatching { SystemMode.valueOf(name) }.getOrDefault(SystemMode.NORMAL)
    }

    fun setActiveMode(mode: SystemMode) {
        prefs.edit().putString("active_mode", mode.name).apply()
    }

    fun getDisplayViewMode(): DisplayViewMode {
        val name = prefs.getString("display_mode", DisplayViewMode.NORMAL.name) ?: DisplayViewMode.NORMAL.name
        return runCatching { DisplayViewMode.valueOf(name) }.getOrDefault(DisplayViewMode.NORMAL)
    }

    fun setDisplayViewMode(mode: DisplayViewMode) {
        prefs.edit().putString("display_mode", mode.name).apply()
    }

    fun getSavedGames(): List<GameProfile> {
        val raw = prefs.getString("saved_games_json", "[]") ?: "[]"
        val list = mutableListOf<GameProfile>()
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            list.add(
                GameProfile(
                    packageName = obj.optString("packageName"),
                    appName = obj.optString("appName"),
                    targetFps = obj.optInt("targetFps", 120),
                    renderBackend = runCatching {
                        RenderBackend.valueOf(obj.optString("renderBackend", RenderBackend.VULKAN.name))
                    }.getOrDefault(RenderBackend.VULKAN),
                    brightnessPercent = obj.optInt("brightnessPercent", 85),
                    colorProfile = runCatching {
                        GameColorProfile.valueOf(obj.optString("colorProfile", GameColorProfile.SATURATED.name))
                    }.getOrDefault(GameColorProfile.SATURATED),
                    showFpsGauge = obj.optBoolean("showFpsGauge", true),
                    showTempGauge = obj.optBoolean("showTempGauge", true)
                )
            )
        }
        return list
    }

    fun saveGames(games: List<GameProfile>) {
        val arr = JSONArray()
        games.forEach { g ->
            arr.put(JSONObject().apply {
                put("packageName", g.packageName)
                put("appName", g.appName)
                put("targetFps", g.targetFps)
                put("renderBackend", g.renderBackend.name)
                put("brightnessPercent", g.brightnessPercent)
                put("colorProfile", g.colorProfile.name)
                put("showFpsGauge", g.showFpsGauge)
                put("showTempGauge", g.showTempGauge)
            })
        }
        prefs.edit().putString("saved_games_json", arr.toString()).apply()
    }
}
