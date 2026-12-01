package com.example.core.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.annotation.Keep
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

@Keep
@IgnoreExtraProperties
data class AppUpdateInfo(
    val latestVersionCode: Long = 0L,
    val versionName: String = "",
    val apkUrl: String = "",
    val releaseNotes: String = ""
)

sealed interface AppUpdateUiState {
    data object Hidden : AppUpdateUiState
    data class Available(val info: AppUpdateInfo) : AppUpdateUiState
    data class Downloading(
        val info: AppUpdateInfo,
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : AppUpdateUiState
    data class ReadyToInstall(
        val info: AppUpdateInfo,
        val apkFile: File,
        val launchError: String? = null
    ) : AppUpdateUiState
    data class Error(
        val info: AppUpdateInfo,
        val message: String
    ) : AppUpdateUiState
}

sealed interface ApkDownloadProgress {
    data class InProgress(
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : ApkDownloadProgress

    data class Completed(val apkFile: File) : ApkDownloadProgress
}

class AppUpdateManager(
    private val appContext: Context,
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    suspend fun checkForUpdate(): AppUpdateInfo? {
        if (auth.currentUser == null) return null
        val docRef = db.collection(COLLECTION_APP_CONFIG).document(DOCUMENT_UPDATE)
        return try {
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) return null

            val latestVersionCode = (snapshot.get("latestVersionCode") as? Number)?.toLong() ?: 0L
            val versionName = (snapshot.getString("versionName") ?: "").trim()
            val apkUrl = (snapshot.getString("apkUrl") ?: "").trim()
            val releaseNotes = (snapshot.getString("releaseNotes") ?: "").trim()

            if (latestVersionCode <= BuildConfig.VERSION_CODE.toLong()) {
                return null
            }
            if (!apkUrl.startsWith("https://", ignoreCase = true)) {
                Log.w(TAG, "Ignoring update with non-HTTPS apkUrl")
                return null
            }
            val resolvedVersionName = versionName.ifBlank { "v$latestVersionCode" }
            val resolvedNotes = releaseNotes.ifBlank {
                "Performance improvements, stability fixes, and the latest StudyVerse features."
            }
            AppUpdateInfo(
                latestVersionCode = latestVersionCode,
                versionName = resolvedVersionName,
                apkUrl = apkUrl,
                releaseNotes = resolvedNotes
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val fsError = generateSequence<Throwable>(e) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                fsError?.code == FirebaseFirestoreException.Code.UNAVAILABLE
            ) {
                Log.d(TAG, "Skipping optional update check: ${fsError.code}")
            } else {
                handleFirestoreError(e, OperationType.GET, docRef.path)
            }
            null
        }
    }

    fun downloadApk(apkUrl: String, versionCode: Long): Flow<ApkDownloadProgress> = flow {
        require(apkUrl.startsWith("https://", ignoreCase = true)) {
            "Update download URL must use HTTPS."
        }

        cleanupStaleApkFiles()

        val targetFile = File(appContext.cacheDir, "studyverse_update_${versionCode}.apk")
        val partFile = File(appContext.cacheDir, "studyverse_update_${versionCode}.apk.part")
        if (partFile.exists()) {
            partFile.delete()
        }
        if (targetFile.exists()) {
            targetFile.delete()
        }

        val request = Request.Builder()
            .url(apkUrl)
            .header("Accept", "application/vnd.android.package-archive, application/octet-stream, */*")
            .build()

        emit(ApkDownloadProgress.InProgress(progressPercent = 0, downloadedBytes = 0L, totalBytes = -1L))

        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Download failed (HTTP ${response.code}).")
            }
            val body = response.body ?: throw IllegalStateException("Empty APK response body.")
            val totalBytes = body.contentLength()
            var downloadedBytes = 0L
            var lastEmittedPercent = -1
            var lastEmitTimeMs = 0L

            body.byteStream().use { input ->
                FileOutputStream(partFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloadedBytes += read

                        val percent = if (totalBytes > 0L) {
                            ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 99)
                        } else {
                            -1
                        }
                        val now = System.currentTimeMillis()
                        val shouldEmit = (percent >= 0 && percent != lastEmittedPercent) ||
                            (now - lastEmitTimeMs >= 200L)
                        if (shouldEmit) {
                            lastEmittedPercent = percent
                            lastEmitTimeMs = now
                            emit(
                                ApkDownloadProgress.InProgress(
                                    progressPercent = percent.coerceAtLeast(0),
                                    downloadedBytes = downloadedBytes,
                                    totalBytes = totalBytes
                                )
                            )
                        }
                    }
                    output.flush()
                }
            }

            if (!partFile.exists() || partFile.length() <= 0L) {
                throw IllegalStateException("Downloaded APK file is empty.")
            }
            if (!partFile.renameTo(targetFile)) {
                partFile.copyTo(targetFile, overwrite = true)
                partFile.delete()
            }

            emit(
                ApkDownloadProgress.InProgress(
                    progressPercent = 100,
                    downloadedBytes = targetFile.length(),
                    totalBytes = targetFile.length()
                )
            )
            emit(ApkDownloadProgress.Completed(targetFile))
        }
    }.flowOn(Dispatchers.IO)

    fun canRequestPackageInstalls(context: Context = appContext): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(true)
        } else {
            true
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Result<Unit> {
        return runCatching {
            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, APK_MIME_TYPE)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
        }
    }

    fun openInstallUnknownAppsSettings(context: Context): Result<Unit> {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        }
    }

    private fun cleanupStaleApkFiles() {
        runCatching {
            appContext.cacheDir.listFiles()?.forEach { file ->
                if (file.name.startsWith("studyverse_update_") &&
                    (file.name.endsWith(".apk") || file.name.endsWith(".apk.part"))
                ) {
                    file.delete()
                }
            }
        }
    }

    companion object {
        private const val TAG = "AppUpdateManager"
        private const val COLLECTION_APP_CONFIG = "app_config"
        private const val DOCUMENT_UPDATE = "update"
        private const val APK_MIME_TYPE = "application/vnd.android.package-archive"
    }
}
