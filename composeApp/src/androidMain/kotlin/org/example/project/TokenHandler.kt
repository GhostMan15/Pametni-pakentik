package org.example.project

import android.content.Context
import android.media.MediaPlayer
import android.util.Base64
import org.json.JSONObject
import java.io.*
import java.util.zip.ZipInputStream

object TokenHandler {

    fun handleTokenResponse(jsonBody: String, context: Context, onResult: (String?) -> Unit) {
        try {
            val jsonResponse = JSONObject(jsonBody)
            val base64Data = jsonResponse.getString("data")

            // 1. Base64 -> byte array (ZIP)
            val zipBytes = Base64.decode(base64Data, Base64.DEFAULT)

            // 2. Shrani ZIP v začasno datoteko
            val zipFile = File(context.cacheDir, "token.zip")
            zipFile.writeBytes(zipBytes)

            // 3. Unpacki ZIP in poišči .wav datoteko
            val wavFile = extractWavFromZip(zipFile, context.cacheDir)

            if (wavFile != null) {
                // 4. Predvajaj WAV žeton
                playWav(wavFile)
                onResult("Token predvajan: ${wavFile.name}")
            } else {
                onResult("WAV datoteka ni bila najdena v ZIP-u.")
            }

        } catch (e: Exception) {
            e.printStackTrace()
            onResult(null)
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

    private fun playWav(
        wavFile: File,
        //pocaka do konca predvajanja in vpr če se je paketnik odprl al ne
        onFinished: (()->Unit)?= null) {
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