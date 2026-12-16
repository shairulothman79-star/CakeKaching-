package com.example

import com.example.data.model.MalaysiaSalaryCalculator
import com.example.data.repository.LocalAdvisorService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun salaryCalculator_matchesRm20000Breakdown() {
        val breakdown = MalaysiaSalaryCalculator.calculate(20000.0)
        assertEquals(2200.0, breakdown.kwsp, 0.01)
        assertEquals(40.0, breakdown.socsoAndEis, 0.01)
        assertEquals(3250.0, breakdown.pcb, 0.01)
        assertEquals(14510.0, breakdown.netSalary, 0.01)
        assertEquals(250.0, breakdown.suggestedDailyLimit, 0.01)
    }

    @Test
    fun localAdvisor_parsesExpenseAndAdviceOffline() {
        val advisor = LocalAdvisorService()
        val expense = advisor.processUserMessage("Grab ke KL Sentral RM 15.50", null)
        assertTrue(expense.recordedExpense)
        assertEquals(15.50, expense.expenseAmount ?: 0.0, 0.01)
        assertEquals("Pengangkutan", expense.expenseCategory)

        val advice = advisor.processUserMessage("Berapa baki cukai LHDN saya?", null)
        assertFalse(advice.recordedExpense)
        assertTrue(advice.reply.contains("LHDN"))
    }
}
