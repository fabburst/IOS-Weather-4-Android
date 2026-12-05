package com.example

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * Mises à jour depuis syncmyapps : version.json (version, SHA-256, taille) puis APK.
 * Vérifie au lancement, télécharge, contrôle taille et SHA-256, confie à PackageInstaller.
 */
class Updates(private val context: Context, private val slug: String, private val scope: CoroutineScope) {
  private val prefs = context.getSharedPreferences("updates", Context.MODE_PRIVATE)
  val installedName: String =
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "0"
  val installedCode: Long = runCatching {
    val i = context.packageManager.getPackageInfo(context.packageName, 0)
    if (Build.VERSION.SDK_INT >= 28) i.longVersionCode else @Suppress("DEPRECATION") i.versionCode.toLong()
  }.getOrDefault(0)
  private val enabled = BuildConfig.UPDATE_KEY.isNotBlank() && BuildConfig.UPDATE_URL.isNotBlank()

  private class Info(
    val code: Long,
    val name: String,
    val sha: String,
    val size: Long,
    val notes: String,
    val fichier: String,
  )

  private var info: Info? = prefs.getString("info", null)?.let { parse(it) }

  /** Nom de version distante si plus récente que celle installée. */
  var available by mutableStateOf(info?.takeIf { UpdateVerify.isNewer(it.code, installedCode) }?.name)
    private set
  var notes by mutableStateOf(info?.takeIf { UpdateVerify.isNewer(it.code, installedCode) }?.notes ?: "")
    private set
  /** Message d'avancement lisible (null = rien en cours). */
  var status by mutableStateOf<String?>(null)
    private set
  var busy by mutableStateOf(false)
    private set

  /** Au plus toutes les heures, sauf [force] (bouton « Rechercher une mise à jour »). */
  fun check(force: Boolean = false) {
    if (!enabled) {
      if (force) status = "Mises à jour non configurées"
      return
    }
    val now = System.currentTimeMillis()
    if (!force && now - prefs.getLong("checkedAt", 0) < CHECK_EVERY_MS) return
    if (force) status = "Recherche…"
    scope.launch(Dispatchers.IO) {
      runCatching {
        val c = open("$base/update/version.json")
        try {
          if (c.responseCode == 404) {
            if (force) status = "Aucune version publiée."
            return@runCatching
          }
          check(c.responseCode == 200) { "HTTP ${c.responseCode}" }
          val got = parse(c.inputStream.bufferedReader().readText()) ?: error("version.json invalide")
          check(got.sha.length == 64 && got.size in 1..MAX_APK) { "version.json invalide" }
          info = got
          prefs.edit()
            .putString(
              "info",
              JSONObject()
                .put("versionCode", got.code)
                .put("versionName", got.name)
                .put("sha256", got.sha)
                .put("size", got.size)
                .put("notes", got.notes)
                .put("fichier", got.fichier)
                .toString(),
            )
            .putLong("checkedAt", now)
            .apply()
          val newer = UpdateVerify.isNewer(got.code, installedCode)
          available = if (newer) got.name else null
          notes = if (newer) got.notes else ""
          if (force) {
            status = if (newer) "Nouvelle version ${got.name} disponible" else "À jour"
          }
        } finally {
          c.disconnect()
        }
      }.onFailure {
        Log.w(TAG, "vérification échouée : $it")
        if (force) status = "Erreur : ${it.message?.take(60)}"
      }
    }
  }

  /** Télécharge l'APK, le contrôle et lance l'installeur Android. */
  fun install() {
    val target = info?.takeIf { UpdateVerify.isNewer(it.code, installedCode) } ?: return
    if (busy) return
    if (Build.VERSION.SDK_INT >= 26 && !context.packageManager.canRequestPackageInstalls()) {
      status = "Autorise d'abord l'installation d'applis (sources inconnues), puis réessaie."
      runCatching {
        context.startActivity(
          Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
      }
      return
    }
    busy = true
    status = "Téléchargement… 0 %"
    scope.launch(Dispatchers.IO) {
      val apk = File(context.cacheDir, "update.apk")
      runCatching {
        download(target, apk)
        status = "Installation… confirme dans la fenêtre Android."
        commit(apk)
      }.onFailure {
        Log.w(TAG, "installation échouée : $it")
        apk.delete()
        busy = false
        status = "Erreur : ${it.message?.take(80) ?: it.javaClass.simpleName}"
      }
    }
  }

  private val base get() = "${BuildConfig.UPDATE_URL}/$slug"

  private fun open(url: String): HttpURLConnection =
    (URL(url).openConnection() as HttpURLConnection).apply {
      connectTimeout = 10_000
      readTimeout = 30_000
      setRequestProperty("Authorization", "Bearer ${BuildConfig.UPDATE_KEY}")
    }

  private fun download(target: Info, dest: File) {
    val c = open("$base/update/${target.fichier}")
    try {
      check(c.responseCode == 200) { "HTTP ${c.responseCode}" }
      val md = MessageDigest.getInstance("SHA-256")
      var done = 0L
      c.inputStream.use { input ->
        dest.outputStream().use { out ->
          val buf = ByteArray(64 * 1024)
          while (true) {
            val n = input.read(buf)
            if (n < 0) break
            done += n
            check(done <= target.size) { "APK plus gros qu'annoncé" }
            out.write(buf, 0, n)
            md.update(buf, 0, n)
            status = "Téléchargement… ${(done * 100 / target.size)} %"
          }
        }
      }
      val digest = md.digest().joinToString("") { "%02x".format(it) }
      UpdateVerify.verifySizeAndSha256(done, target.size, digest, target.sha)
    } finally {
      c.disconnect()
    }
  }

  private fun commit(apk: File) {
    val installer = context.packageManager.packageInstaller
    val action = "${context.packageName}.UPDATE_RESULT"
    val receiver = object : BroadcastReceiver() {
      override fun onReceive(c: Context, i: Intent) {
        when (val code = i.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
          PackageInstaller.STATUS_PENDING_USER_ACTION -> {
            @Suppress("DEPRECATION")
            val confirm = i.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
            confirm?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)?.let { runCatching { c.startActivity(it) } }
          }
          PackageInstaller.STATUS_SUCCESS -> {
            runCatching { c.unregisterReceiver(this) }
            apk.delete()
          }
          else -> {
            runCatching { c.unregisterReceiver(this) }
            apk.delete()
            busy = false
            status = if (code == PackageInstaller.STATUS_FAILURE_ABORTED) {
              null
            } else {
              "Erreur : ${i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)?.take(80) ?: "code $code"}"
            }
          }
        }
      }
    }
    if (Build.VERSION.SDK_INT >= 33) {
      context.registerReceiver(receiver, IntentFilter(action), Context.RECEIVER_NOT_EXPORTED)
    } else {
      @Suppress("UnspecifiedRegisterReceiverFlag")
      context.registerReceiver(receiver, IntentFilter(action))
    }
    val id = installer.createSession(PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL))
    installer.openSession(id).use { session ->
      apk.inputStream().use { input ->
        session.openWrite("ios-weather.apk", 0, apk.length()).use { out ->
          input.copyTo(out)
          session.fsync(out)
        }
      }
      val flags = PendingIntent.FLAG_UPDATE_CURRENT or
        (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
      val pending = PendingIntent.getBroadcast(
        context,
        id,
        Intent(action).setPackage(context.packageName),
        flags,
      )
      session.commit(pending.intentSender)
    }
  }

  companion object {
    const val TAG = "Weather.Updates"
    private const val CHECK_EVERY_MS = 3_600_000L
    private const val MAX_APK = 300L * 1024 * 1024
    private const val DEFAULT_FICHIER = "ios-weather.apk"

    private fun parse(text: String): Info? = runCatching {
      val o = JSONObject(text)
      val fichier = o.optString("fichier").ifBlank { DEFAULT_FICHIER }
      Info(
        o.getLong("versionCode"),
        o.getString("versionName"),
        o.getString("sha256"),
        o.getLong("size"),
        o.optString("notes"),
        fichier,
      )
    }.getOrNull()
  }
}

/** Comparaison de versions et contrôle taille / SHA-256 (fonctions pures, testables en JVM). */
object UpdateVerify {
  fun isNewer(remoteVersionCode: Long, installedVersionCode: Long): Boolean =
    remoteVersionCode > installedVersionCode

  fun verifySizeAndSha256(actualSize: Long, expectedSize: Long, actualSha256: String, expectedSha256: String) {
    check(actualSize == expectedSize) { "APK incomplet" }
    check(actualSha256.lowercase() == expectedSha256.lowercase()) { "somme de contrôle différente" }
  }

  fun matchesSizeAndSha256(actualSize: Long, expectedSize: Long, actualSha256: String, expectedSha256: String): Boolean =
    runCatching { verifySizeAndSha256(actualSize, expectedSize, actualSha256, expectedSha256) }.isSuccess
}
