package tv.auratv.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import tv.auratv.adb.session.RestorePoint
import tv.auratv.adb.wire.AdbKeyPair
import java.io.File

/**
 * Local app-private storage for the phone's RSA ADB identity key and saved TV restore points.
 * Nothing leaves the phone.
 */
class AppStorage(private val context: Context) {
    private val keyDir: File get() = File(context.filesDir, "adb_key").apply { mkdirs() }
    private val privFile: File get() = File(keyDir, "adb.pk8")
    private val pubFile: File get() = File(keyDir, "adb.x509")
    private val restoreFile: File get() = File(context.filesDir, "restore_points.json")

    fun loadOrCreateKeyPair(): AdbKeyPair {
        if (privFile.exists() && pubFile.exists()) {
            runCatching {
                return AdbKeyPair.fromEncoded(privFile.readBytes(), pubFile.readBytes())
            }
        }
        val kp = AdbKeyPair.generate("auratv-phone@android")
        privFile.writeBytes(kp.exportPrivateBytes())
        pubFile.writeBytes(kp.exportPublicBytes())
        return kp
    }

    fun loadRestorePoints(): List<RestorePoint> {
        if (!restoreFile.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(restoreFile.readText())
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val pkgsArr = o.optJSONArray("disabledPackages") ?: JSONArray()
                val pkgs = (0 until pkgsArr.length()).map { pkgsArr.getString(it) }
                RestorePoint(
                    id = o.getString("id"),
                    timestampMs = o.getLong("timestampMs"),
                    tvDisplayName = o.getString("tvDisplayName"),
                    tvHost = o.getString("tvHost"),
                    previousHomeComponent = o.optString("previousHomeComponent", ""),
                    disabledPackages = pkgs,
                    windowAnimScale = o.optString("windowAnimScale", "1.0"),
                    transitionAnimScale = o.optString("transitionAnimScale", "1.0"),
                    animatorDurationScale = o.optString("animatorDurationScale", "1.0"),
                    privateDnsMode = o.optString("privateDnsMode", "opportunistic"),
                    privateDnsSpecifier = o.optString("privateDnsSpecifier", ""),
                )
            }.sortedByDescending { it.timestampMs }
        }.getOrDefault(emptyList())
    }

    private fun writeAll(all: List<RestorePoint>) {
        val arr = JSONArray()
        all.take(20).forEach { rp ->
            val o = JSONObject()
                .put("id", rp.id)
                .put("timestampMs", rp.timestampMs)
                .put("tvDisplayName", rp.tvDisplayName)
                .put("tvHost", rp.tvHost)
                .put("previousHomeComponent", rp.previousHomeComponent)
                .put("disabledPackages", JSONArray(rp.disabledPackages))
                .put("windowAnimScale", rp.windowAnimScale)
                .put("transitionAnimScale", rp.transitionAnimScale)
                .put("animatorDurationScale", rp.animatorDurationScale)
                .put("privateDnsMode", rp.privateDnsMode)
                .put("privateDnsSpecifier", rp.privateDnsSpecifier)
            arr.put(o)
        }
        restoreFile.writeText(arr.toString(2))
    }

    fun saveRestorePoint(point: RestorePoint) {
        val all = listOf(point) + loadRestorePoints().filterNot { it.id == point.id }
        writeAll(all)
    }

    fun deleteRestorePoint(id: String) {
        writeAll(loadRestorePoints().filterNot { it.id == id })
    }

    /** Imports either a JSON array of RestorePoints or a single RestorePoint JSON object. */
    fun importRestorePointsJson(raw: String): Int {
        val trimmed = raw.trim()
        val arr = if (trimmed.startsWith("[")) JSONArray(trimmed) else JSONArray().put(JSONObject(trimmed))
        val parsed = (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val pkgsArr = o.optJSONArray("disabledPackages") ?: JSONArray()
            val pkgs = (0 until pkgsArr.length()).map { pkgsArr.getString(it) }
            RestorePoint(
                id = o.optString("id").ifBlank { "imp-${System.currentTimeMillis()}-$i" },
                timestampMs = o.optLong("timestampMs", System.currentTimeMillis()),
                tvDisplayName = o.optString("tvDisplayName", "Imported TV"),
                tvHost = o.optString("tvHost", ""),
                previousHomeComponent = o.optString("previousHomeComponent", ""),
                disabledPackages = pkgs,
                windowAnimScale = o.optString("windowAnimScale", "1.0"),
                transitionAnimScale = o.optString("transitionAnimScale", "1.0"),
                animatorDurationScale = o.optString("animatorDurationScale", "1.0"),
                privateDnsMode = o.optString("privateDnsMode", "opportunistic"),
                privateDnsSpecifier = o.optString("privateDnsSpecifier", ""),
            )
        }
        if (parsed.isEmpty()) return 0
        val existingIds = parsed.map { it.id }.toSet()
        writeAll((parsed + loadRestorePoints().filterNot { it.id in existingIds }).sortedByDescending { it.timestampMs })
        return parsed.size
    }
}
