package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChatMessage
import com.example.data.model.MalaysiaSalaryCalculator
import com.example.data.model.SavingsGoal
import com.example.data.model.TaxReliefItem
import com.example.data.model.TransactionRecord
import com.example.data.model.UserProfile
import com.example.data.model.formatRm
import com.example.data.repository.LocalAdvisorService
import com.example.data.repository.LocalFinanceRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

sealed interface AiChatStatus {
    data object Idle : AiChatStatus
    data object Thinking : AiChatStatus
    data class Error(val message: String) : AiChatStatus
}

data class CakeKachingDashboardData(
    val profile: UserProfile,
    val transactions: List<TransactionRecord>,
    val savingsGoals: List<SavingsGoal>,
    val taxReliefs: List<TaxReliefItem>,
    val chatMessages: List<ChatMessage>
) {
    val todaySpent: Double
        get() = transactions
            .filter { it.transactionType == "EXPENSE" && it.dateLabel == "Hari Ini" }
            .sumOf { it.amount }

    val dailyRemaining: Double
        get() = max(0.0, profile.dailyLimit - todaySpent)

    val dailySafePercent: Int
        get() = if (profile.dailyLimit <= 0.0) 0 else ((dailyRemaining / profile.dailyLimit) * 100.0).toInt().coerceIn(0, 100)
}

class CakeKachingViewModel(
    private val localRepository: LocalFinanceRepository,
    private val localAdvisor: LocalAdvisorService
) : ViewModel() {

    private val _aiStatus = MutableStateFlow<AiChatStatus>(AiChatStatus.Idle)
    val aiStatus: StateFlow<AiChatStatus> = _aiStatus.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _selectedMonth = MutableStateFlow("Disember 2026")
    val selectedMonth: StateFlow<String> = _selectedMonth.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching {
                localRepository.ensureInitialSeed()
            }.onFailure { error ->
                if (error is CancellationException) throw error
                Log.e(TAG, "Initial local seed failed", error)
            }
        }
    }

    val dashboardState: StateFlow<DataUiState<CakeKachingDashboardData>> =
        combine(
            localRepository.observeUserProfile(),
            localRepository.observeTransactions(),
            localRepository.observeSavingsGoals(),
            localRepository.observeTaxReliefs(),
            localRepository.observeChatMessages()
        ) { profile, transactions, goals, reliefs, chat ->
            DataUiState.Success(
                CakeKachingDashboardData(
                    profile = profile ?: UserProfile(),
                    transactions = transactions,
                    savingsGoals = goals,
                    taxReliefs = reliefs,
                    chatMessages = chat
                )
            ) as DataUiState<CakeKachingDashboardData>
        }.catch { error ->
            if (error is CancellationException) throw error
            Log.e(TAG, "Error observing local dashboard data", error)
            emit(DataUiState.Error(error.localizedMessage ?: "Gagal memuatkan data kewangan tempatan."))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = DataUiState.Loading
        )

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun dismissAiError() {
        if (_aiStatus.value is AiChatStatus.Error) {
            _aiStatus.value = AiChatStatus.Idle
        }
    }

    fun selectMonth(monthLabel: String) {
        _selectedMonth.value = monthLabel
    }

    fun updateLocalIdentity(displayName: String, email: String) {
        viewModelScope.launch {
            runCatching {
                localRepository.ensureInitialSeed()
                localRepository.updateLocalIdentity(displayName, email)
            }
        }
    }

    fun sendChatMessage(rawText: String) {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty() || _aiStatus.value is AiChatStatus.Thinking) return

        viewModelScope.launch {
            val timeLabel = SimpleDateFormat("h:mm a", Locale.US).format(Date())
            _aiStatus.value = AiChatStatus.Thinking

            try {
                localRepository.addChatMessage(
                    sender = "USER",
                    text = trimmed,
                    timeLabel = timeLabel
                )

                val snapshot = (dashboardState.value as? DataUiState.Success)?.data
                val parsed = localAdvisor.processUserMessage(trimmed, snapshot)

                var remainingAfter: Double? = null
                var recordedAmount: Double? = null
                var recordedCategory: String? = null

                if (parsed.recordedExpense && parsed.expenseAmount != null && parsed.expenseAmount > 0.0) {
                    val txTitle = parsed.expenseTitle ?: trimmed.take(40)
                    val txCategory = parsed.expenseCategory ?: "Lain-lain"

                    localRepository.addTransaction(
                        title = txTitle,
                        category = txCategory,
                        source = "Rekod Pantas",
                        amount = parsed.expenseAmount,
                        transactionType = "EXPENSE",
                        monthKey = "2026-12",
                        dateLabel = "Hari Ini",
                        taxCategory = parsed.taxCategory
                    )

                    recordedAmount = parsed.expenseAmount
                    recordedCategory = txCategory
                    val currentRemaining = snapshot?.dailyRemaining ?: 250.0
                    remainingAfter = max(0.0, currentRemaining - parsed.expenseAmount)

                    if (!parsed.taxCategory.isNullOrBlank() && snapshot != null) {
                        val matchingRelief = snapshot.taxReliefs.firstOrNull {
                            it.categoryCode == parsed.taxCategory
                        }
                        if (matchingRelief != null) {
                            val nextClaimed = matchingRelief.claimedAmount + parsed.expenseAmount
                            val nextCount = matchingRelief.receiptCount + 1L
                            localRepository.addReceiptToTaxRelief(
                                reliefId = matchingRelief.id,
                                newClaimedAmount = nextClaimed,
                                newReceiptCount = nextCount,
                                newStatusLabel = "$nextCount Resit Disimpan"
                            )
                        }
                    }
                }

                val aiTimeLabel = SimpleDateFormat("h:mm a", Locale.US).format(Date())
                localRepository.addChatMessage(
                    sender = "AI",
                    text = parsed.reply,
                    timeLabel = aiTimeLabel,
                    recordedAmount = recordedAmount,
                    recordedCategory = recordedCategory,
                    dailyRemainingAfter = remainingAfter
                )
                _aiStatus.value = AiChatStatus.Idle
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Local advisor error", e)
                _aiStatus.value = AiChatStatus.Error(
                    e.localizedMessage ?: "Ralat memproses mesej."
                )
            }
        }
    }

    fun askAiSavingsTipsFromReport() {
        val snapshot = (dashboardState.value as? DataUiState.Success)?.data
        val monthSpending = snapshot?.transactions
            ?.filter { it.transactionType == "EXPENSE" && it.monthKey == monthLabelToKey(_selectedMonth.value) }
            ?.sumOf { it.amount } ?: 3060.0
        val shopeeSpending = snapshot?.transactions
            ?.filter { it.transactionType == "EXPENSE" && it.monthKey == monthLabelToKey(_selectedMonth.value) && it.category == "Shopee/TikTok" }
            ?.sumOf { it.amount } ?: 480.0

        val prompt = "Analisis belanja bulan ${_selectedMonth.value} saya (jumlah ${formatRm(monthSpending)}, Shopee/TikTok ${formatRm(shopeeSpending)}). Berikan 3 langkah praktikal untuk jimat bulan depan."
        sendChatMessage(prompt)
    }

    fun saveAccountSettings(
        grossSalary: Double,
        cimbEnabled: Boolean,
        tngEnabled: Boolean,
        shopeeEnabled: Boolean,
        tiktokEnabled: Boolean
    ) {
        val breakdown = MalaysiaSalaryCalculator.calculate(grossSalary)
        viewModelScope.launch {
            runCatching {
                localRepository.updateUserProfile(
                    grossSalary = breakdown.grossSalary,
                    dailyLimit = breakdown.suggestedDailyLimit,
                    cimbEnabled = cimbEnabled,
                    tngEnabled = tngEnabled,
                    shopeeEnabled = shopeeEnabled,
                    tiktokEnabled = tiktokEnabled
                )
            }.onSuccess {
                _actionMessage.value = "Tetapan gaji dan sambungan akaun berjaya dikemas kini."
            }.onFailure { error ->
                _actionMessage.value = "Gagal menyimpan tetapan: ${error.localizedMessage ?: "Ralat tidak diketahui"}"
            }
        }
    }

    fun addSavingsGoal(
        title: String,
        subtitle: String,
        initialAmount: Double,
        targetAmount: Double,
        iconKey: String
    ) {
        val accentKey = when (iconKey) {
            "shield" -> "secondary"
            "flight" -> "primary"
            else -> "tertiary"
        }
        viewModelScope.launch {
            runCatching {
                localRepository.addSavingsGoal(
                    title = title,
                    subtitle = subtitle,
                    initialAmount = initialAmount,
                    targetAmount = targetAmount,
                    iconKey = iconKey,
                    accentKey = accentKey
                )
            }.onSuccess {
                _actionMessage.value = "Sasaran '$title' berjaya ditambah."
            }.onFailure { error ->
                _actionMessage.value = "Gagal menambah sasaran: ${error.localizedMessage ?: "Ralat"}"
            }
        }
    }

    fun transferToEmergencyOrFirstGoal(amount: Double = 150.0) {
        val goals = (dashboardState.value as? DataUiState.Success)?.data?.savingsGoals.orEmpty()
        val targetGoal = goals.firstOrNull { it.title.contains("Kecemasan", ignoreCase = true) }
            ?: goals.firstOrNull()
        if (targetGoal == null) {
            _actionMessage.value = "Tiada sasaran simpanan ditemui. Sila tambah sasaran baru."
            return
        }

        viewModelScope.launch {
            runCatching {
                localRepository.depositToSavingsGoal(
                    goalId = targetGoal.id,
                    newCurrentAmount = targetGoal.currentAmount + amount
                )
            }.onSuccess {
                _actionMessage.value = "${formatRm(amount, includeDecimals = false)} dipindahkan ke ${targetGoal.title}."
            }.onFailure { error ->
                _actionMessage.value = "Gagal memindahkan simpanan: ${error.localizedMessage ?: "Ralat"}"
            }
        }
    }

    fun depositToGoal(goal: SavingsGoal, amount: Double) {
        if (amount <= 0.0) return
        viewModelScope.launch {
            runCatching {
                localRepository.depositToSavingsGoal(
                    goalId = goal.id,
                    newCurrentAmount = goal.currentAmount + amount
                )
            }.onSuccess {
                _actionMessage.value = "${formatRm(amount, includeDecimals = false)} ditambah ke ${goal.title}."
            }.onFailure { error ->
                _actionMessage.value = "Gagal mengemas kini simpanan: ${error.localizedMessage ?: "Ralat"}"
            }
        }
    }

    fun addTaxReliefReceipt(relief: TaxReliefItem, amount: Double) {
        if (amount <= 0.0) return
        val updatedAmount = relief.claimedAmount + amount
        val updatedCount = relief.receiptCount + 1L
        val label = if (relief.categoryCode == "PERUBATAN") {
            "$updatedCount Resit • Disemak"
        } else {
            "$updatedCount Resit Disimpan"
        }

        viewModelScope.launch {
            runCatching {
                localRepository.addReceiptToTaxRelief(
                    reliefId = relief.id,
                    newClaimedAmount = updatedAmount,
                    newReceiptCount = updatedCount,
                    newStatusLabel = label
                )
            }.onSuccess {
                _actionMessage.value = "Resit ${formatRm(amount)} direkodkan ke ${relief.title}."
            }.onFailure { error ->
                _actionMessage.value = "Gagal menyimpan resit cukai: ${error.localizedMessage ?: "Ralat"}"
            }
        }
    }

    companion object {
        private const val TAG = "CakeKachingVM"

        fun monthLabelToKey(label: String): String = when {
            label.contains("November", ignoreCase = true) -> "2026-11"
            label.contains("Oktober", ignoreCase = true) -> "2026-10"
            else -> "2026-12"
        }
    }
}
