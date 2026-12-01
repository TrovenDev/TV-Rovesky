package com.rovesky.camera

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Verifica a última release do GitHub e, se houver versão mais nova,
 * pergunta ao usuário, baixa o APK e abre o instalador do Android.
 * O Android sempre exige a confirmação do usuário para instalar.
 * Se o repositório for privado ou não houver internet, não faz nada.
 */
object Updater {
    private const val API = "https://api.github.com/repos/TrovenDev/TV-Rovesky/releases/latest"

    fun check(activity: AppCompatActivity) {
        Thread {
            try {
                val conn = (URL(API).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("Accept", "application/vnd.github+json")
                }
                if (conn.responseCode != 200) return@Thread
                val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                val tag = json.getString("tag_name")
                val assets = json.getJSONArray("assets")
                var apkUrl: String? = null
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    if (asset.getString("name").endsWith(".apk")) {
                        apkUrl = asset.getString("browser_download_url")
                        break
                    }
                }
                val current = activity.packageManager
                    .getPackageInfo(activity.packageName, 0).versionName.orEmpty()
                if (apkUrl != null && isNewer(tag, current)) {
                    activity.runOnUiThread {
                        if (!activity.isFinishing) askUpdate(activity, tag, apkUrl)
                    }
                }
            } catch (_: Exception) {
                // Sem internet, repositório privado ou resposta inesperada: ignora.
            }
        }.start()
    }

    private fun parts(version: String): List<Int> =
        version.removePrefix("v").split(Regex("[^0-9]+")).filter { it.isNotEmpty() }.map { it.toInt() }

    internal fun isNewer(tag: String, current: String): Boolean {
        val a = parts(tag)
        val b = parts(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    private fun askUpdate(activity: AppCompatActivity, tag: String, url: String) {
        AlertDialog.Builder(activity)
            .setTitle(R.string.update_title)
            .setMessage(activity.getString(R.string.update_message, tag))
            .setPositiveButton(R.string.update_yes) { _, _ -> download(activity, url) }
            .setNegativeButton(R.string.update_later, null)
            .show()
    }

    private fun download(activity: AppCompatActivity, url: String) {
        Toast.makeText(activity, R.string.update_downloading, Toast.LENGTH_LONG).show()
        Thread {
            try {
                val dir = File(activity.cacheDir, "updates").apply { mkdirs() }
                val file = File(dir, "update.apk")
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 30000
                }
                conn.inputStream.use { input -> file.outputStream().use { input.copyTo(it) } }
                activity.runOnUiThread { install(activity, file) }
            } catch (_: Exception) {
                activity.runOnUiThread {
                    Toast.makeText(activity, R.string.update_failed, Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun install(activity: AppCompatActivity, file: File) {
        if (Build.VERSION.SDK_INT >= 26 && !activity.packageManager.canRequestPackageInstalls()) {
            Toast.makeText(activity, R.string.update_permission, Toast.LENGTH_LONG).show()
            activity.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${activity.packageName}"))
            )
            return
        }
        val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        activity.startActivity(intent)
    }
}
