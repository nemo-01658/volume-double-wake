package com.nemo.volumedoublewake

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import java.util.regex.Pattern

object UpdateChecker {
    private const val LATEST_RELEASE_API = "https://api.github.com/repos/nemo-01658/volume-double-wake/releases/latest"
    private val CURRENT_VERSION: String = BuildConfig.VERSION_NAME
    private val executor = Executors.newSingleThreadExecutor()

    data class Result(val version: String, val downloadUrl: String)

    fun check(onResult: (Result?) -> Unit) {
        executor.execute {
            val result = runCatching {
                val connection = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "Nemox/$CURRENT_VERSION")
                }
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val tag = Pattern.compile("\"tag_name\"\\s*:\\s*\"([^\"]+)\"").matcher(body)
                val apk = Pattern.compile("\"browser_download_url\"\\s*:\\s*\"([^\"]+\\.apk)\"").matcher(body)
                if (!tag.find() || !apk.find()) null else {
                    val latest = tag.group(1).removePrefix("v")
                    if (isNewer(latest, CURRENT_VERSION)) Result(latest, apk.group(1)) else null
                }
            }.getOrNull()
            onResult(result)
        }
    }

    fun openDownload(context: Context, url: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    private fun isNewer(remote: String, local: String): Boolean {
        val r = remote.split(".").mapNotNull { it.toIntOrNull() }
        val l = local.split(".").mapNotNull { it.toIntOrNull() }
        for (i in 0 until maxOf(r.size, l.size)) {
            val rv = r.getOrElse(i) { 0 }
            val lv = l.getOrElse(i) { 0 }
            if (rv != lv) return rv > lv
        }
        return false
    }
}
