package com.migvidal.materialwiki.core.storage.files

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.URI
import java.net.URL
import java.nio.channels.Channels
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively
import kotlin.io.path.toPath
import kotlin.uuid.Uuid

private const val IMAGES_DIR = "cached_images"

@Singleton
class ImageRepository @Inject constructor(context: Context) {
    private val imagesDir = File(context.filesDir, IMAGES_DIR)

    val imagesDirUri: URI = imagesDir.toURI()

    fun deleteAll() = imagesDir.deleteRecursively()
    suspend fun saveImage(webUrl: String): String? {
        val url = URL(webUrl)
        val fileNameOrNull = withContext(Dispatchers.IO) {
            imagesDir.mkdirs()
            val webChannel = Channels.newChannel(url.openStream())
            val fileName = Uuid.random().toString()
            val file = File(imagesDir, fileName)
            val byteCount = FileOutputStream(file).use {
                it.channel.transferFrom(webChannel, 0, Long.MAX_VALUE)
            }
            if (byteCount == 0L) null else fileName
        }
        return fileNameOrNull
    }
}