package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Versioned atomic JSON persistence with backup recovery and strict validation.
 * Guarantees currency never becomes negative and corrupted files recover gracefully.
 */
class SaveManager(private val context: Context) {

    private val saveFile: File
        get() = File(context.filesDir, "cube_racer_save_v1.json")

    private val backupFile: File
        get() = File(context.filesDir, "cube_racer_save_v1.bak")

    fun load(): PlayerSaveData {
        return tryLoad(saveFile)
            ?: tryLoad(backupFile)
            ?: PlayerSaveData()
    }

    fun save(data: PlayerSaveData) {
        val sanitized = sanitize(data)
        try {
            val json = serialize(sanitized).toString()
            val tempFile = File(context.filesDir, "cube_racer_save_v1.tmp")
            tempFile.writeText(json, Charsets.UTF_8)
            if (saveFile.exists()) {
                saveFile.copyTo(backupFile, overwrite = true)
            }
            if (!tempFile.renameTo(saveFile)) {
                saveFile.writeText(json, Charsets.UTF_8)
                tempFile.delete()
            }
        } catch (_: Exception) {
            // Keep gameplay uninterrupted if storage is temporarily unavailable
        }
    }

    fun reset(): PlayerSaveData {
        val fresh = PlayerSaveData(settings = load().settings)
        save(fresh)
        return fresh
    }

    private fun tryLoad(file: File): PlayerSaveData? {
        if (!file.exists()) return null
        return try {
            val root = JSONObject(file.readText(Charsets.UTF_8))
            deserialize(root)
        } catch (_: Exception) {
            null
        }
    }

    private fun sanitize(data: PlayerSaveData): PlayerSaveData {
        val validSkins = ALL_CUBE_SKINS.map { it.id }.toSet()
        val unlocked = (data.unlockedSkinIds.filter { it in validSkins } + "neon_blue").toSet()
        val selected = if (data.selectedSkinId in unlocked) data.selectedSkinId else "neon_blue"
        val upgrades = data.upgradeLevels.mapValues { (k, v) ->
            val maxLvl = UpgradeType.entries.find { it.id == k }?.maxLevel ?: 5
            v.coerceIn(0, maxLvl)
        }
        return data.copy(
            coins = data.coins.coerceAtLeast(0),
            gems = data.gems.coerceAtLeast(0),
            selectedSkinId = selected,
            unlockedSkinIds = unlocked,
            upgradeLevels = upgrades,
            highestUnlockedLevel = data.highestUnlockedLevel.coerceIn(1, ALL_LEVELS.size),
            bestScore = data.bestScore.coerceAtLeast(0),
            totalDistance = data.totalDistance.coerceAtLeast(0L),
            totalCoinsEarned = data.totalCoinsEarned.coerceAtLeast(0L),
            totalRuns = data.totalRuns.coerceAtLeast(0),
            totalPowerUps = data.totalPowerUps.coerceAtLeast(0),
            totalJumps = data.totalJumps.coerceAtLeast(0),
            claimedDailyDay = data.claimedDailyDay.coerceIn(0, 7)
        )
    }

    companion object {
        fun serialize(data: PlayerSaveData): JSONObject {
            val unlockedArr = JSONArray()
            data.unlockedSkinIds.forEach { unlockedArr.put(it) }

            val upgradesObj = JSONObject()
            data.upgradeLevels.forEach { (k, v) -> upgradesObj.put(k, v) }

            val starsObj = JSONObject()
            data.levelStars.forEach { (k, v) -> starsObj.put(k.toString(), v.coerceIn(0, 3)) }

            val missionProgObj = JSONObject()
            data.missionProgress.forEach { (k, v) -> missionProgObj.put(k, v.coerceAtLeast(0)) }

            val missionClaimedArr = JSONArray()
            data.missionClaimed.forEach { missionClaimedArr.put(it) }

            val achArr = JSONArray()
            data.unlockedAchievements.forEach { achArr.put(it) }

            val settingsObj = JSONObject().apply {
                put("musicVolume", data.settings.musicVolume.toDouble())
                put("sfxVolume", data.settings.sfxVolume.toDouble())
                put("vibrationEnabled", data.settings.vibrationEnabled)
                put("graphicsQuality", data.settings.graphicsQuality.name)
                put("controlSensitivity", data.settings.controlSensitivity.toDouble())
                put("language", data.settings.language.code)
                put("adsPersonalized", data.settings.adsPersonalized)
            }

            return JSONObject().apply {
                put("schemaVersion", data.schemaVersion)
                put("coins", data.coins)
                put("gems", data.gems)
                put("selectedSkinId", data.selectedSkinId)
                put("unlockedSkinIds", unlockedArr)
                put("upgradeLevels", upgradesObj)
                put("highestUnlockedLevel", data.highestUnlockedLevel)
                put("levelStars", starsObj)
                put("bestScore", data.bestScore)
                put("totalDistance", data.totalDistance)
                put("totalCoinsEarned", data.totalCoinsEarned)
                put("totalRuns", data.totalRuns)
                put("totalPowerUps", data.totalPowerUps)
                put("totalJumps", data.totalJumps)
                put("claimedDailyDay", data.claimedDailyDay)
                put("lastDailyClaimEpochDay", data.lastDailyClaimEpochDay)
                put("missionProgress", missionProgObj)
                put("missionClaimed", missionClaimedArr)
                put("lastMissionEpochDay", data.lastMissionEpochDay)
                put("unlockedAchievements", achArr)
                put("settings", settingsObj)
            }
        }

        fun deserialize(root: JSONObject): PlayerSaveData {
            val unlocked = mutableSetOf("neon_blue")
            val unlockedArr = root.optJSONArray("unlockedSkinIds")
            if (unlockedArr != null) {
                for (i in 0 until unlockedArr.length()) {
                    unlocked.add(unlockedArr.optString(i))
                }
            }

            val upgrades = mutableMapOf<String, Int>()
            val upgradesObj = root.optJSONObject("upgradeLevels")
            if (upgradesObj != null) {
                val keys = upgradesObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    upgrades[k] = upgradesObj.optInt(k, 0).coerceAtLeast(0)
                }
            }

            val stars = mutableMapOf<Int, Int>()
            val starsObj = root.optJSONObject("levelStars")
            if (starsObj != null) {
                val keys = starsObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    k.toIntOrNull()?.let { lvl ->
                        stars[lvl] = starsObj.optInt(k, 0).coerceIn(0, 3)
                    }
                }
            }

            val missionProg = mutableMapOf<String, Int>()
            val mProgObj = root.optJSONObject("missionProgress")
            if (mProgObj != null) {
                val keys = mProgObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    missionProg[k] = mProgObj.optInt(k, 0).coerceAtLeast(0)
                }
            }

            val missionClaimed = mutableSetOf<String>()
            val mClaimArr = root.optJSONArray("missionClaimed")
            if (mClaimArr != null) {
                for (i in 0 until mClaimArr.length()) {
                    missionClaimed.add(mClaimArr.optString(i))
                }
            }

            val achs = mutableSetOf<String>()
            val achArr = root.optJSONArray("unlockedAchievements")
            if (achArr != null) {
                for (i in 0 until achArr.length()) {
                    achs.add(achArr.optString(i))
                }
            }

            val sObj = root.optJSONObject("settings")
            val settings = if (sObj != null) {
                val qName = sObj.optString("graphicsQuality", GraphicsQuality.HIGH.name)
                val q = GraphicsQuality.entries.find { it.name == qName } ?: GraphicsQuality.HIGH
                val lCode = sObj.optString("language", LanguageOption.EN.code)
                val lang = LanguageOption.entries.find { it.code == lCode } ?: LanguageOption.EN
                GameSettings(
                    musicVolume = sObj.optDouble("musicVolume", 0.65).toFloat().coerceIn(0f, 1f),
                    sfxVolume = sObj.optDouble("sfxVolume", 0.85).toFloat().coerceIn(0f, 1f),
                    vibrationEnabled = sObj.optBoolean("vibrationEnabled", true),
                    graphicsQuality = q,
                    controlSensitivity = sObj.optDouble("controlSensitivity", 0.65).toFloat().coerceIn(0.2f, 1f),
                    language = lang,
                    adsPersonalized = sObj.optBoolean("adsPersonalized", true)
                )
            } else {
                GameSettings()
            }

            return PlayerSaveData(
                schemaVersion = root.optInt("schemaVersion", 1),
                coins = root.optInt("coins", 1250).coerceAtLeast(0),
                gems = root.optInt("gems", 25).coerceAtLeast(0),
                selectedSkinId = root.optString("selectedSkinId", "neon_blue"),
                unlockedSkinIds = unlocked,
                upgradeLevels = upgrades,
                highestUnlockedLevel = root.optInt("highestUnlockedLevel", 1).coerceIn(1, ALL_LEVELS.size),
                levelStars = stars,
                bestScore = root.optInt("bestScore", 0).coerceAtLeast(0),
                totalDistance = root.optLong("totalDistance", 0L).coerceAtLeast(0L),
                totalCoinsEarned = root.optLong("totalCoinsEarned", 0L).coerceAtLeast(0L),
                totalRuns = root.optInt("totalRuns", 0).coerceAtLeast(0),
                totalPowerUps = root.optInt("totalPowerUps", 0).coerceAtLeast(0),
                totalJumps = root.optInt("totalJumps", 0).coerceAtLeast(0),
                claimedDailyDay = root.optInt("claimedDailyDay", 0).coerceIn(0, 7),
                lastDailyClaimEpochDay = root.optLong("lastDailyClaimEpochDay", -1L),
                missionProgress = missionProg,
                missionClaimed = missionClaimed,
                lastMissionEpochDay = root.optLong("lastMissionEpochDay", -1L),
                unlockedAchievements = achs,
                settings = settings
            )
        }
    }
}
