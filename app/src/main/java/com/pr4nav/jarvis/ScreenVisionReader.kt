package com.pr4nav.jarvis
import android.graphics.BitmapFactory
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.android.gms.tasks.Tasks

object ScreenVisionReader {
    private const val ROOT_CAPTURE = "/data/local/tmp/jarvis-screen.png"

    fun readCurrentScreen(): String {
        val capture = Shell.root("screencap -p $ROOT_CAPTURE")
        if (capture.rc != 0) return "=== OCR SCREEN TEXT ===\nOCR unavailable: " + capture.err.ifBlank { "root screencap failed" }
        val bitmap = BitmapFactory.decodeFile(ROOT_CAPTURE)
            ?: return "=== OCR SCREEN TEXT ===\nOCR unavailable: screenshot decode failed"
        return try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            val result = Tasks.await(recognizer.process(image), 5, java.util.concurrent.TimeUnit.SECONDS)
            val sb = StringBuilder("=== OCR SCREEN TEXT & CLICKABLE COORDINATES ===\n")
            for (block in result.textBlocks) for (line in block.lines) {
                val box = line.boundingBox ?: continue
                val cx = (box.left + box.right) / 2
                val cy = (box.top + box.bottom) / 2
                val text = line.text.replace("\n", " ").trim()
                if (text.isNotEmpty()) sb.append("[OCR] \"").append(text).append("\" center=(")
                    .append(cx).append(", ").append(cy).append(") bounds=").append(box.toShortString()).append("\n")
            }
            if (sb.length == "=== OCR SCREEN TEXT & CLICKABLE COORDINATES ===\n".length) sb.append("No OCR text detected.")
            sb.toString().trim()
        } catch (e: Exception) {
            "=== OCR SCREEN TEXT ===\nOCR failed: " + e.javaClass.simpleName + ": " + (e.message ?: "unknown error")
        } finally { try { bitmap.recycle() } catch (_: Exception) {} }
    }
}