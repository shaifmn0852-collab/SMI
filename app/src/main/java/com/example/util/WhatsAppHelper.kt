package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.net.URLEncoder

object WhatsAppHelper {

    fun normalizeIndianPhone(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        return when {
            digits.length == 10 -> "91$digits"
            digits.startsWith("0") && digits.length == 11 -> "91${digits.drop(1)}"
            else -> digits
        }
    }

    fun buildFeeReminderMessage(
        studentName: String,
        batchName: String,
        pendingMonthsList: String,
        totalPendingAmount: Double,
        instituteName: String,
        phonePeNumber: String,
    ): String {
        val amountStr = Formatters.formatInr(totalPendingAmount)
        val payNumber = phonePeNumber.trim().ifEmpty { "उपलब्ध नहीं" }
        return buildString {
            append("नमस्ते अभिभावक जी 🙏,\n\n")
            append("*$instituteName* की ओर से यह आपके बच्चे की कुल बकाया फीस (Total Pending Fee) की विनम्र सूचना है:\n\n")
            append("👨🎓 *विद्यार्थी का नाम:* $studentName\n")
            append("📚 *बैच (Batch):* $batchName\n")
            append("📅 *बकाया माह (Pending Months):* $pendingMonthsList\n")
            append("💰 *कुल बकाया फीस (Total Dues):* *$amountStr*\n\n")
            append("आपसे अनुरोध है कि कृपया शीघ्र ही कुल बकाया फीस जमा करने का कष्ट करें। आप नीचे दिए गए नंबर पर ऑनलाइन *PhonePe / Google Pay* से भी फीस भेज सकते हैं:\n\n")
            append("📲 *PhonePe / GPay नंबर:* $payNumber\n")
            append("_(पेमेंट करने के बाद कृपया स्क्रीनशॉट इसी नंबर पर भेज दें।)_\n\n")
            append("धन्यवाद,\n")
            append("*$instituteName*")
        }
    }

    fun buildTestFeeReminderMessage(
        studentName: String,
        batchName: String,
        testName: String,
        testDateDisplay: String,
        testFeeAmount: Double,
        instituteName: String,
        phonePeNumber: String,
    ): String {
        val amountStr = Formatters.formatInr(testFeeAmount)
        val payNumber = phonePeNumber.trim().ifEmpty { "उपलब्ध नहीं" }
        return buildString {
            append("नमस्ते अभिभावक जी 🙏,\n\n")
            append("*$instituteName* की ओर से यह आपके बच्चे की बकाया टेस्ट फीस (Pending Test Fee) की विनम्र सूचना है:\n\n")
            append("👨‍🎓 *विद्यार्थी का नाम:* $studentName\n")
            append("📚 *बैच (Batch):* $batchName\n")
            append("📝 *टेस्ट का नाम:* $testName ($testDateDisplay)\n")
            append("💰 *बकाया टेस्ट फीस:* *$amountStr*\n\n")
            append("आपसे अनुरोध है कि कृपया यह बकाया राशि शीघ्र जमा करा दें। आप नीचे दिए गए नंबर पर ऑनलाइन *PhonePe / Google Pay* से भी भेज सकते हैं:\n\n")
            append("📲 *PhonePe / GPay नंबर:* $payNumber\n")
            append("_(पेमेंट करने के बाद कृपया स्क्रीनशॉट इसी नंबर पर भेज दें।)_\n\n")
            append("धन्यवाद,\n")
            append("*$instituteName*")
        }
    }

    fun buildAbsentAlertMessage(
        studentName: String,
        batchName: String,
        dateDisplay: String,
        instituteName: String,
    ): String {
        return buildString {
            append("Namaste,\n\n")
            append("Attendance Update from *$instituteName*:\n")
            append("Your ward *$studentName* ($batchName) was marked *Absent* today ($dateDisplay).\n\n")
            append("Please let us know in case of any leave or concern.\n\n")
            append("Regards,\n$instituteName")
        }
    }

    fun openWhatsApp(context: Context, phone: String, message: String) {
        val normalized = normalizeIndianPhone(phone)
        if (normalized.length < 10) {
            Toast.makeText(context, "Invalid WhatsApp phone number", Toast.LENGTH_SHORT).show()
            return
        }
        val encoded = URLEncoder.encode(message, "UTF-8")
        val uri = Uri.parse("https://wa.me/$normalized?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Could not open WhatsApp or browser on this device",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
