package org.example.project

import android.content.Context
import android.media.MediaPlayer
import android.util.Base64
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.json.JSONObject
import java.io.*
import java.util.zip.ZipInputStream

object TokenHandler {
    fun handleTokenResponse(jsonBody: String, context: Context): File? {
      return try {
            val jsonResponse = JSONObject(jsonBody)
            val base64Data = jsonResponse.getString("data")

            // 1. Base64 -> byte array (ZIP)
            val zipBytes = Base64.decode(base64Data, Base64.DEFAULT)

            // 2. Shrani ZIP v začasno datoteko
            val zipFile = File(context.cacheDir, "token.zip")
            zipFile.writeBytes(zipBytes)

           extractWavFromZip(zipFile,context.cacheDir)

      } catch (e: Exception) {
            e.printStackTrace()
            null
      }
    }

    private fun extractWavFromZip(zipFile: File, outputDir: File): File? {
        var wavFile: File? = null

        ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (entry.name.endsWith(".wav", ignoreCase = true)) {
                    wavFile = File(outputDir, entry.name)
                    FileOutputStream(wavFile!!).use { fos ->
                        zis.copyTo(fos)
                    }
                    break
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        return wavFile
    }

    fun playWav(
        wavFile: File,
        //pocaka do konca predvajanja in vpr če se je paketnik odprl al ne
        onFinished: (()->Unit)?= null) {
        println("Trying to play: ${wavFile.absolutePath}")
        val mediaPlayer = MediaPlayer()
        try {
            mediaPlayer.setDataSource(wavFile.absolutePath)
            mediaPlayer.prepare()
            mediaPlayer.start()
            mediaPlayer.setOnCompletionListener {
                it.release()
                onFinished?.invoke()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            mediaPlayer.release()
        }
    }
}