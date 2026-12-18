package com.example.puzzle.data

import android.content.Context
import android.os.Build
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

object PlayHubHeartbeat {
    private const val ENDPOINT = "https://tkvckbcbpdseperbhflp.supabase.co/functions/v1/play-hub-heartbeat"
    private const val PREFS = "play_hub_heartbeat_prefs"
    private const val KEY_SID = "session_id"

    private val scheduler = Executors.newSingleThreadScheduledExecutor { r ->
        Thread(r, "PlayHubHeartbeat").apply { isDaemon = true }
    }
    @Volatile private var task: ScheduledFuture<*>? = null

    fun start(context: Context, screen: String = "MainActivity") {
        val appCtx = context.applicationContext
        synchronized(this) {
            if (task?.isCancelled == false && task?.isDone == false) return
            task = scheduler.scheduleWithFixedDelay(
                { send(appCtx, screen, "heartbeat") },
                0L,
                45L,
                TimeUnit.SECONDS
            )
        }
    }

    fun stop(context: Context, screen: String = "MainActivity") {
        val appCtx = context.applicationContext
        synchronized(this) {
            task?.cancel(false)
            task = null
        }
        scheduler.execute { send(appCtx, screen, "disconnect") }
    }

    private fun getSessionId(context: Context): String {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val existing = sp.getString(KEY_SID, null)
        if (!existing.isNullOrBlank()) return existing
        val created = UUID.randomUUID().toString()
        sp.edit().putString(KEY_SID, created).apply()
        return created
    }

    private fun send(context: Context, screen: String, event: String) {
        runCatching {
            val pm = context.packageManager
            val pInfo = pm.getPackageInfo(context.packageName, 0)
            val versionName = pInfo.versionName ?: "1.0"
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode.toLong()
            }
            val swDp = context.resources.configuration.smallestScreenWidthDp
            val deviceType = if (swDp >= 600) "tablet" else "phone"
            val model = "${Build.MANUFACTURER} ${Build.MODEL}".trim()

            val payload = JSONObject()
                .put("package_name", "com.edgefirst.puzzle")
                .put("session_id", getSessionId(context))
                .put("app_version", versionName)
                .put("version_code", versionCode)
                .put("os_version", "Android ${Build.VERSION.RELEASE}")
                .put("device_model", model)
                .put("device_type", deviceType)
                .put("country_code", Locale.getDefault().country)
                .put("current_screen", screen)
                .put("event", event)
                .toString()

            val conn = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 6000
                readTimeout = 6000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
            try {
                conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                conn.responseCode
            } finally {
                conn.disconnect()
            }
        }
    }
}
