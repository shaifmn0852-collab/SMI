package com.example

import com.example.util.DateUtils
import com.example.util.Formatters
import com.example.util.WhatsAppHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun indianRupeeFormatting_usesIndianNumbering() {
    assertEquals("₹0", Formatters.formatInr(0.0))
    assertEquals("₹2,500", Formatters.formatInr(2500.0))
    assertEquals("₹1,25,000", Formatters.formatInr(125000.0))
  }

  @Test
  fun whatsappHelper_normalizesPhoneAndBuildsHindiReminder() {
    assertEquals("919820112233", WhatsAppHelper.normalizeIndianPhone("98201 12233"))
    assertEquals("919820112233", WhatsAppHelper.normalizeIndianPhone("09820112233"))
    val feeMsg = WhatsAppHelper.buildFeeReminderMessage(
      studentName = "Aarav Sharma",
      batchName = "Class 10th Science",
      pendingMonthsList = "September, October, November 2026",
      totalPendingAmount = 7500.0,
      instituteName = "VidyaSagar Coaching Academy",
      phonePeNumber = "9820144510",
    )
    assertTrue(feeMsg.contains("नमस्ते अभिभावक जी"))
    assertTrue(feeMsg.contains("Aarav Sharma"))
    assertTrue(feeMsg.contains("September, October, November 2026"))
    assertTrue(feeMsg.contains("₹7,500"))
    assertTrue(feeMsg.contains("9820144510"))
    assertTrue(feeMsg.contains("PhonePe / Google Pay"))

    val absMsg = WhatsAppHelper.buildAbsentAlertMessage(
      studentName = "Diya Patel",
      batchName = "Class 10th Science",
      dateDisplay = "25 Nov 2026",
      instituteName = "VidyaSagar Coaching Academy",
    )
    assertTrue(absMsg.contains("Diya Patel"))
    assertTrue(absMsg.contains("Absent"))

    val testFeeMsg = WhatsAppHelper.buildTestFeeReminderMessage(
      studentName = "Sneha Iyer",
      batchName = "Class 10th Science",
      testName = "Weekly Science Test",
      testDateDisplay = "26 Nov 2026",
      testFeeAmount = 20.0,
      instituteName = "VidyaSagar Coaching Academy",
      phonePeNumber = "9820144510",
    )
    assertTrue(testFeeMsg.contains("नमस्ते अभिभावक जी"))
    assertTrue(testFeeMsg.contains("बकाया टेस्ट फीस (Pending Test Fee)"))
    assertTrue(testFeeMsg.contains("Sneha Iyer"))
    assertTrue(testFeeMsg.contains("Weekly Science Test (26 Nov 2026)"))
    assertTrue(testFeeMsg.contains("₹20"))
    assertTrue(testFeeMsg.contains("9820144510"))
    assertTrue(testFeeMsg.contains("PhonePe / Google Pay"))
  }

  @Test
  fun dateUtils_shiftsAndFormatsMonthRangesCorrectly() {
    assertEquals("2026-10", DateUtils.shiftMonthKey("2026-11", -1))
    assertEquals("2027-01", DateUtils.shiftMonthKey("2026-11", 2))
    assertEquals(6, DateUtils.recentMonthKeys(6, "2026-11").size)
    val range = DateUtils.monthsBetween("2026-09", "2026-11")
    assertEquals(listOf("2026-09", "2026-10", "2026-11"), range)
    assertEquals("September, October, November 2026", DateUtils.formatMonthsList(range))
  }
}
