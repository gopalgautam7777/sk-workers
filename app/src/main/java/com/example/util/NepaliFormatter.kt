package com.example.util

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object NepaliFormatter {

    private val df = DecimalFormat("#,##,##0.00")

    fun formatMoney(amount: Double): String {
        val formatted = df.format(amount)
        return "रु. $formatted"
    }

    fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun formatDateNepaliDisplay(dateStr: String): String {
        return try {
            val sdfInput = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdfInput.parse(dateStr)
            val sdfOutput = SimpleDateFormat("dd MMM, yyyy", Locale.ENGLISH)
            if (date != null) sdfOutput.format(date) else dateStr
        } catch (e: Exception) {
            dateStr
        }
    }
}
