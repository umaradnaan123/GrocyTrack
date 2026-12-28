package com.example.grocytrack.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.grocytrack.domain.model.PurchaseItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileWriter

object CsvExporter {

    suspend fun exportPurchasesToCsv(
        context: Context,
        monthLabel: String,
        purchases: List<PurchaseItem>
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply {
            if (!exists()) mkdirs()
        }
        val safeMonthLabel = monthLabel.replace(" ", "_").replace("/", "-")
        val csvFile = File(exportDir, "grocery_log_${safeMonthLabel}.csv")

        FileWriter(csvFile, false).use { writer ->
            // CSV Header
            writer.append("ID,Date,Item Name,Category,Quantity,Unit,Price,Quality,Notes,Photo Available\n")

            for (item in purchases) {
                val hasPhoto = if (!item.photoUri.isNullOrBlank()) "Yes" else "No"
                val escapedName = escapeCsv(item.name)
                val escapedCategory = escapeCsv(item.category)
                val escapedUnit = escapeCsv(item.unit)
                val escapedQuality = escapeCsv(item.quality)
                val escapedNotes = escapeCsv(item.notes ?: "")

                writer.append("${item.id},")
                writer.append("${item.date},")
                writer.append("$escapedName,")
                writer.append("$escapedCategory,")
                writer.append("${item.quantity},")
                writer.append("$escapedUnit,")
                writer.append("${item.price},")
                writer.append("$escapedQuality,")
                writer.append("$escapedNotes,")
                writer.append("$hasPhoto\n")
            }
            writer.flush()
        }

        csvFile
    }

    fun shareCsvFile(context: Context, file: File, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(intent, "Export $title")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }
}
