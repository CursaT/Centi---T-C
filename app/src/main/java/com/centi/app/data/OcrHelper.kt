package com.centi.app.data

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

/** Reads text out of a photo or screenshot, entirely on the device. */
object OcrHelper {

    fun recognize(context: Context, uri: Uri, onDone: (String) -> Unit, onFail: (String) -> Unit) {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val image = InputImage.fromFilePath(context, uri)
            recognizer.process(image)
                .addOnSuccessListener { result ->
                    recognizer.close()
                    onDone(result.text)
                }
                .addOnFailureListener {
                    recognizer.close()
                    onFail("Couldn't read that photo. Try a clearer one.")
                }
        } catch (e: Exception) {
            recognizer.close()
            onFail("Couldn't open that photo.")
        }
    }
}
