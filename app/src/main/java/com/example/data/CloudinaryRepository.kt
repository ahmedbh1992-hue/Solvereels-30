package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.CLOUDINARY_CLOUD_NAME
import com.example.model.CLOUDINARY_UPLOAD_PRESET
import com.example.model.optimizeCloudinaryVideoUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class CloudinaryRepository(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(180, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()
) {
    suspend fun uploadMedia(
        context: Context,
        uriString: String,
        isVideo: Boolean,
        onProgress: (Float) -> Unit = {}
    ): Result<String> = withContext(Dispatchers.IO) {
        val trimmed = uriString.trim()
        if (trimmed.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Empty media URI"))
        }
        if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            return@withContext Result.success(
                if (isVideo) optimizeCloudinaryVideoUrl(trimmed) else trimmed
            )
        }

        var tempFile: File? = null
        try {
            val uri = Uri.parse(trimmed)
            val appContext = context.applicationContext
            val resolver = appContext.contentResolver
            val mimeType = resolver.getType(uri)
                ?: if (isVideo) "video/mp4" else "image/jpeg"
            val fileName = queryFileName(appContext, uri)
                ?: if (isVideo) "reel_${System.currentTimeMillis()}.mp4" else "product_${System.currentTimeMillis()}.jpg"

            tempFile = File.createTempFile("cld_upload_", "_$fileName", appContext.cacheDir)
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(
                IllegalStateException("Unable to open selected file stream")
            )

            val fileSize = tempFile.length().coerceAtLeast(1L)
            val fileBody = ProgressFileRequestBody(
                file = tempFile,
                contentType = mimeType.toMediaType(),
                totalBytes = fileSize,
                onProgress = onProgress
            )

            val multipartBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", CLOUDINARY_UPLOAD_PRESET)
                .addFormDataPart("file", fileName, fileBody)
                .build()

            val resourceType = if (isVideo) "video" else "image"
            val endpoint = "https://api.cloudinary.com/v1_1/$CLOUDINARY_CLOUD_NAME/$resourceType/upload"
            val request = Request.Builder()
                .url(endpoint)
                .post(multipartBody)
                .build()

            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val errMsg = runCatching {
                        JSONObject(rawBody).optJSONObject("error")?.optString("message")
                    }.getOrNull()?.takeIf { it.isNotBlank() }
                        ?: "Cloudinary upload failed (HTTP ${response.code})"
                    return@withContext Result.failure(IllegalStateException(errMsg))
                }
                val secureUrl = JSONObject(rawBody).optString("secure_url")
                if (secureUrl.isBlank()) {
                    return@withContext Result.failure(
                        IllegalStateException("Cloudinary response missing secure_url")
                    )
                }
                onProgress(1f)
                Result.success(if (isVideo) optimizeCloudinaryVideoUrl(secureUrl) else secureUrl)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            tempFile?.delete()
        }
    }

    private fun queryFileName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        }.getOrNull()
    }

    private class ProgressFileRequestBody(
        private val file: File,
        private val contentType: MediaType,
        private val totalBytes: Long,
        private val onProgress: (Float) -> Unit
    ) : RequestBody() {
        override fun contentType(): MediaType = contentType
        override fun contentLength(): Long = totalBytes

        override fun writeTo(sink: BufferedSink) {
            var uploaded = 0L
            file.source().use { source ->
                val buffer = okio.Buffer()
                while (true) {
                    val read = source.read(buffer, 16_384L)
                    if (read == -1L) break
                    sink.write(buffer, read)
                    uploaded += read
                    onProgress((uploaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 0.98f))
                }
            }
        }
    }
}
