package com.migvidal.materialwiki.core.data.storage.files

import android.content.Context
import android.util.Log
import com.migvidal.materialwiki.core.getImageNameFromUrl
import com.migvidal.materialwiki.core.system.USER_AGENT_KEY
import com.migvidal.materialwiki.core.system.getUserAgent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.nio.channels.Channels
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.uuid.Uuid

private const val IMAGES_DIR = "cached_images"

@Singleton
class ImageFilesRepository @Inject constructor(private val context: Context) {
    private val imagesDir = File(context.filesDir, IMAGES_DIR)

    val imagesDirUri: URI = imagesDir.toURI()

    fun deleteAll() = imagesDir.deleteRecursively()

    fun deleteFile(imageName: String): Boolean {
        val file = File(imagesDir, imageName)
        return file.delete()
    }

    suspend fun saveImage(webUrl: String): String? {
        val url = URL(webUrl)
        val fileNameOrNull = withContext(Dispatchers.IO) {
            imagesDir.mkdirs()
            val connection = url.openConnection().also {
                it.setRequestProperty(USER_AGENT_KEY, getUserAgent(context))
            }
            try {
                val webChannel = Channels.newChannel(connection.getInputStream())
                val fileName = getImageNameFromUrl(webUrl)
                val file = File(imagesDir, fileName)
                val byteCount = FileOutputStream(file).use {
                    it.channel.transferFrom(webChannel, 0, Long.MAX_VALUE)
                }
                if (byteCount == 0L) null else fileName
            } catch (e: Exception) {
                val response = (connection as? HttpURLConnection)?.responseCode
                Log.d("ImageFilesRepository", "Code: $response")
                Log.e("ImageFilesRepository", "Error saving file", e)
                null
            }
        }
        return fileNameOrNull
    }
}