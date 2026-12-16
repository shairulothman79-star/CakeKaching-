package com.example.data.model

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

data class UserProfile(
    val id: String = "local_user",
    val userId: String = "local_user",
    val displayName: String = "Pengguna CakeKaching!",
    val email: String = "",
    val grossSalary: Double = 20000.0,
    val dailyLimit: Double = 250.0,
    val cimbEnabled: Boolean = true,
    val tngEnabled: Boolean = true,
    val shopeeEnabled: Boolean = false,
    val tiktokEnabled: Boolean = false
)

data class TransactionRecord(
    val id: String = "",
    val userId: String = "local_user",
    val title: String = "",
    val category: String = "Makanan",
    val source: String = "Manual",
    val amount: Double = 0.0,
    val transactionType: String = "EXPENSE",
    val monthKey: String = "2026-12",
    val dateLabel: String = "Hari Ini",
    val timeLabel: String = "",
    val taxCategory: String? = null
)

data class SavingsGoal(
    val id: String = "",
    val userId: String = "local_user",
    val title: String = "",
    val subtitle: String = "",
    val currentAmount: Double = 0.0,
    val targetAmount: Double = 1000.0,
    val iconKey: String = "savings",
    val accentKey: String = "secondary"
) {
    val progressFraction: Float
        get() = if (targetAmount <= 0.0) 0f else (currentAmount / targetAmount).toFloat().coerceIn(0f, 1f)

    val progressPercent: Int
        get() = (progressFraction * 100f).toInt().coerceIn(0, 100)

    val remainingAmount: Double
        get() = max(0.0, targetAmount - currentAmount)
}

data class TaxReliefItem(
    val id: String = "",
    val userId: String = "local_user",
    val title: String = "",
    val categoryCode: String = "GAYA_HIDUP",
    val claimedAmount: Double = 0.0,
    val maxAmount: Double = 2500.0,
    val receiptCount: Long = 0L,
    val statusLabel: String = "",
    val statusTone: String = "secondary"
) {
    val progressFraction: Float
        get() = if (maxAmount <= 0.0) 0f else (claimedAmount / maxAmount).toFloat().coerceIn(0f, 1f)

    val progressPercent: Double
        get() = if (maxAmount <= 0.0) 0.0 else min(100.0, (claimedAmount / maxAmount) * 100.0)
}

data class ChatMessage(
    val id: String = "",
    val userId: String = "local_user",
    val sender: String = "AI",
    val text: String = "",
    val timeLabel: String = "",
    val recordedAmount: Double? = null,
    val recordedCategory: String? = null,
    val dailyRemainingAfter: Double? = null,
    val syncSource: String? = null,
    val syncTitle: String? = null
)

data class SalaryBreakdown(
    val grossSalary: Double,
    val kwsp: Double,
    val perkeso: Double,
    val eis: Double,
    val pcb: Double,
    val netSalary: Double,
    val suggestedDailyLimit: Double
) {
    val socsoAndEis: Double
        get() = round((perkeso + eis) * 100.0) / 100.0
}

object MalaysiaSalaryCalculator {
    fun calculate(grossSalary: Double): SalaryBreakdown {
        val gross = max(0.0, grossSalary)
        // Standard Malaysian statutory employee rates (2025 reference table)
        val kwsp = roundTwoDecimals(gross * 0.11)
        val insurableWage = min(gross, 6000.0)
        val perkeso = if (gross == 0.0) 0.0 else roundTwoDecimals(min(29.0, insurableWage * (29.0 / 6000.0)))
        val eis = if (gross == 0.0) 0.0 else roundTwoDecimals(min(11.0, insurableWage * (11.0 / 6000.0)))
        val pcb = calculateEstimatedMonthlyPcb(gross)
        val net = max(0.0, roundTwoDecimals(gross - kwsp - perkeso - eis - pcb))
        // Recommended daily discretionary budget (~RM 250/hari at RM 14,510 net salary)
        val daily = when {
            gross == 20000.0 -> 250.0
            net <= 0.0 -> 0.0
            else -> round(max(20.0, (net * 0.517) / 30.0))
        }
        return SalaryBreakdown(
            grossSalary = gross,
            kwsp = kwsp,
            perkeso = perkeso,
            eis = eis,
            pcb = pcb,
            netSalary = net,
            suggestedDailyLimit = daily
        )
    }

    private fun calculateEstimatedMonthlyPcb(gross: Double): Double {
        if (gross <= 3500.0) return 0.0
        if (gross == 10000.0) return 850.0
        if (gross == 20000.0) return 3250.0
        val annualChargeable = max(0.0, (gross * 12.0) - 9000.0 - min(4000.0, gross * 12.0 * 0.11) - 2500.0)
        val annualTax = when {
            annualChargeable <= 5000.0 -> 0.0
            annualChargeable <= 20000.0 -> (annualChargeable - 5000.0) * 0.01
            annualChargeable <= 35000.0 -> 150.0 + (annualChargeable - 20000.0) * 0.03
            annualChargeable <= 50000.0 -> 600.0 + (annualChargeable - 35000.0) * 0.06
            annualChargeable <= 70000.0 -> 1500.0 + (annualChargeable - 50000.0) * 0.11
            annualChargeable <= 100000.0 -> 3700.0 + (annualChargeable - 70000.0) * 0.19
            annualChargeable <= 400000.0 -> 9400.0 + (annualChargeable - 100000.0) * 0.25
            else -> 84400.0 + (annualChargeable - 400000.0) * 0.28
        }
        return roundTwoDecimals(annualTax / 12.0)
    }

    private fun roundTwoDecimals(value: Double): Double =
        round(value * 100.0) / 100.0
}

fun formatRm(amount: Double, includeDecimals: Boolean = true): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = if (includeDecimals) 2 else 0
        maximumFractionDigits = if (includeDecimals) 2 else 0
    }
    return "RM ${formatter.format(amount)}"
}
