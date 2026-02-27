package com.rohan.expensetracker.util

import android.content.Context
import android.net.Uri
import com.rohan.expensetracker.data.local.entity.ExpenseEntity
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.*

object CsvHelper {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    /**
     * Export expenses to CSV format string.
     */
    fun exportToCsv(expenses: List<ExpenseEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("Title,Amount,Category ID,Date,Notes,Payment Method,Is Recurring,Recurring Type")
        expenses.forEach { e ->
            sb.appendLine(
                "${escapeCsv(e.title)},${e.amount},${e.categoryId ?: ""},${dateFormat.format(Date(e.date))},${escapeCsv(e.notes ?: "")},${e.paymentMethod},${e.isRecurring},${e.recurringType ?: ""}"
            )
        }
        return sb.toString()
    }

    /**
     * Import expenses from CSV content.
     * Expects header row: Title,Amount,Category ID,Date,Notes,Payment Method,Is Recurring,Recurring Type
     */
    fun importFromCsv(context: Context, uri: Uri): List<ExpenseEntity> {
        val expenses = mutableListOf<ExpenseEntity>()
        val inputStream = context.contentResolver.openInputStream(uri) ?: return emptyList()
        val reader = BufferedReader(InputStreamReader(inputStream))

        // Skip header
        reader.readLine()

        reader.forEachLine { line ->
            try {
                val fields = parseCsvLine(line)
                if (fields.size >= 2) {
                    val title = fields[0]
                    val amount = fields[1].toDoubleOrNull() ?: return@forEachLine
                    val categoryId = fields.getOrNull(2)?.toLongOrNull()
                    val date = try {
                        fields.getOrNull(3)?.let { dateFormat.parse(it)?.time } ?: System.currentTimeMillis()
                    } catch (_: Exception) { System.currentTimeMillis() }
                    val notes = fields.getOrNull(4)?.takeIf { it.isNotBlank() }
                    val paymentMethod = fields.getOrNull(5)?.takeIf { it.isNotBlank() } ?: "CASH"
                    val isRecurring = fields.getOrNull(6)?.toBooleanStrictOrNull() ?: false
                    val recurringType = fields.getOrNull(7)?.takeIf { it.isNotBlank() }

                    expenses.add(
                        ExpenseEntity(
                            title = title,
                            amount = amount,
                            categoryId = categoryId,
                            date = date,
                            notes = notes,
                            paymentMethod = paymentMethod,
                            isRecurring = isRecurring,
                            recurringType = recurringType
                        )
                    )
                }
            } catch (_: Exception) { /* skip malformed rows */ }
        }

        reader.close()
        return expenses
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"${value.replace("\"", "\"\"")}\""
        } else value
    }

    private fun parseCsvLine(line: String): List<String> {
        val fields = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        for (char in line) {
            when {
                char == '"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    fields.add(sb.toString().trim())
                    sb.clear()
                }
                else -> sb.append(char)
            }
        }
        fields.add(sb.toString().trim())
        return fields
    }
}
