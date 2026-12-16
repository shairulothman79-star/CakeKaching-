package com.example.data.repository

import com.example.data.model.formatRm
import com.example.ui.viewmodel.CakeKachingDashboardData
import kotlin.math.max

data class AdvisorParsedReply(
    val reply: String,
    val recordedExpense: Boolean,
    val expenseTitle: String?,
    val expenseAmount: Double?,
    val expenseCategory: String?,
    val taxCategory: String?
)

/**
 * Pure on-device Malaysian expense parser and budget assistant.
 * Operates completely offline without Gemini API or external network calls.
 */
class LocalAdvisorService {

    private val rmAmountRegex = Regex("""(?i)\brm\s*([0-9]+(?:[.,][0-9]{1,2})?)""")
    private val trailingAmountRegex = Regex("""\b([0-9]+(?:\.[0-9]{1,2})?)\b""")

    fun processUserMessage(
        userMessage: String,
        snapshot: CakeKachingDashboardData?
    ): AdvisorParsedReply {
        val text = userMessage.trim()
        val lower = text.lowercase()

        // Check if this is an analysis/report tip request rather than a new expense entry
        val isAnalysisQuestion = lower.contains("analisis") ||
            lower.contains("langkah praktikal") ||
            lower.contains("baki") ||
            lower.contains("berapa") ||
            lower.contains("cukai") ||
            lower.contains("lhdn") ||
            lower.contains("simpan") ||
            lower.contains("nasihat") ||
            lower.contains("tips")

        val extractedAmount = extractAmount(text, isAnalysisQuestion)

        if (extractedAmount != null && extractedAmount > 0.0 && !isAnalysisQuestion) {
            val category = detectCategory(lower)
            val taxCategory = detectTaxCategory(lower)
            val title = buildExpenseTitle(text)
            val currentRemaining = snapshot?.dailyRemaining ?: 250.0
            val afterRemaining = max(0.0, currentRemaining - extractedAmount)

            val taxNote = when (taxCategory) {
                "GAYA_HIDUP" -> " Rekod ini turut ditambah ke pelepasan Gaya Hidup LHDN."
                "PERUBATAN" -> " Rekod ini turut ditambah ke pelepasan Perubatan LHDN."
                "SSPN" -> " Rekod ini turut ditambah ke pelepasan SSPN LHDN."
                else -> ""
            }
            val budgetNote = if (afterRemaining <= 20.0) {
                " Baki had harian anda tinggal ${formatRm(afterRemaining)} — kawal perbelanjaan selebihnya hari ini."
            } else {
                " Baki had harian terkini ialah ${formatRm(afterRemaining)}."
            }

            return AdvisorParsedReply(
                reply = "Baik, sudah direkodkan! $title (${formatRm(extractedAmount)}) telah dimasukkan ke kategori $category.$budgetNote$taxNote",
                recordedExpense = true,
                expenseTitle = title,
                expenseAmount = extractedAmount,
                expenseCategory = category,
                taxCategory = taxCategory
            )
        }

        // Question / advice mode using live local database figures
        val dailyRemaining = snapshot?.dailyRemaining ?: 250.0
        val dailyLimit = snapshot?.profile?.dailyLimit ?: 250.0
        val todaySpent = snapshot?.todaySpent ?: 0.0
        val decExpenses = snapshot?.transactions
            ?.filter { it.monthKey == "2026-12" && it.transactionType == "EXPENSE" }
            ?.sumOf { it.amount } ?: 0.0
        val shopeeSpend = snapshot?.transactions
            ?.filter { it.monthKey == "2026-12" && it.category == "Shopee/TikTok" }
            ?.sumOf { it.amount } ?: 0.0
        val lifestyleRelief = snapshot?.taxReliefs?.firstOrNull { it.categoryCode == "GAYA_HIDUP" }

        val reply = when {
            lower.contains("cukai") || lower.contains("lhdn") -> {
                val lifestyleLeft = lifestyleRelief?.let { max(0.0, it.maxAmount - it.claimedAmount) } ?: 350.0
                "Untuk persediaan e-Filing LHDN, anda masih mempunyai baki pelepasan Gaya Hidup sebanyak ${formatRm(lifestyleLeft)}. Simpan resit pembelian buku, internet, atau gajet di halaman Cukai LHDN."
            }
            lower.contains("simpan") || lower.contains("tabung") -> {
                val emergencyGoal = snapshot?.savingsGoals?.firstOrNull()
                if (emergencyGoal != null) {
                    "Sasaran '${emergencyGoal.title}' kini pada ${emergencyGoal.progressPercent}% (${formatRm(emergencyGoal.currentAmount)} daripada ${formatRm(emergencyGoal.targetAmount)}). Anda boleh alihkan RM 150 dari baki harian ke tabung tersebut."
                } else {
                    "Tetapkan pemindahan automatik 10%-15% daripada gaji bersih setiap awal bulan ke Tabung Kecemasan anda."
                }
            }
            lower.contains("analisis") || lower.contains("shopee") || lower.contains("tiktok") || lower.contains("jimat") -> {
                "Jumlah perbelanjaan Disember ialah ${formatRm(decExpenses)} dengan belanja Shopee/TikTok sebanyak ${formatRm(shopeeSpend)}. Cadangan penjimatan: (1) Tetapkan had mingguan beli-belah dalam talian, (2) Hadkan perbelanjaan harian kepada ${formatRm(dailyLimit)}, dan (3) Alihkan lebihan harian ke Tabung Kecemasan."
            }
            else -> {
                "Baki had harian anda hari ini ialah ${formatRm(dailyRemaining)} daripada ${formatRm(dailyLimit)} (dibelanja ${formatRm(todaySpent)}). Taip perbelanjaan dengan nilai RM (contoh: \"Makan tengahari RM 12.50\" atau \"Grab RM 15\") untuk rekod pantas."
            }
        }

        return AdvisorParsedReply(
            reply = reply,
            recordedExpense = false,
            expenseTitle = null,
            expenseAmount = null,
            expenseCategory = null,
            taxCategory = null
        )
    }

    private fun extractAmount(text: String, isAnalysisQuestion: Boolean): Double? {
        val rmMatch = rmAmountRegex.find(text)
        if (rmMatch != null) {
            return rmMatch.groupValues[1].replace(",", ".").toDoubleOrNull()
        }
        if (!isAnalysisQuestion) {
            val numberMatch = trailingAmountRegex.find(text)
            if (numberMatch != null) {
                return numberMatch.groupValues[1].toDoubleOrNull()
            }
        }
        return null
    }

    private fun detectCategory(lower: String): String = when {
        listOf("makan", "minum", "kopi", "teh", "nasi", "roti", "zus", "mamak", "restoran", "runcit", "grocer", "sarapan", "lunch", "dinner")
            .any { it in lower } -> "Makanan"
        listOf("grab", "tol", "minyak", "petrol", "parkir", "parking", "lrt", "mrt", "ktm", "bas", "ehailing")
            .any { it in lower } -> "Pengangkutan"
        listOf("shopee", "tiktok", "lazada", "online", "baju", "kasut")
            .any { it in lower } -> "Shopee/TikTok"
        listOf("bil", "tnb", "elektrik", "air", "unifi", "internet", "sewa", "telefon", "astro")
            .any { it in lower } -> "Bil"
        else -> "Lain-lain"
    }

    private fun detectTaxCategory(lower: String): String? = when {
        listOf("buku", "gajet", "laptop", "telefon", "internet", "unifi", "gym", "sukan")
            .any { it in lower } -> "GAYA_HIDUP"
        listOf("klinik", "hospital", "ubat", "doktor", "gigi", "pergigian", "perubatan", "farmasi")
            .any { it in lower } -> "PERUBATAN"
        listOf("sspn", "pendidikan")
            .any { it in lower } -> "SSPN"
        else -> null
    }

    private fun buildExpenseTitle(text: String): String {
        val withoutAmount = rmAmountRegex.replace(text, "")
            .replace(Regex("""(?i)\b(beli|bayar|belanja|hari ini|tadi|rm)\b"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        return if (withoutAmount.length >= 2) {
            withoutAmount.replaceFirstChar { it.uppercase() }.take(40)
        } else {
            "Perbelanjaan Harian"
        }
    }
}
