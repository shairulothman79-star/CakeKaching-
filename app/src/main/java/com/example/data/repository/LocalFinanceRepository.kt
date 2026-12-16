package com.example.data.repository

import com.example.data.local.CakeKachingDao
import com.example.data.local.ChatMessageEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TaxReliefEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.toDomain
import com.example.data.model.ChatMessage
import com.example.data.model.SavingsGoal
import com.example.data.model.TaxReliefItem
import com.example.data.model.TransactionRecord
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class LocalFinanceRepository(private val dao: CakeKachingDao) {

    fun observeUserProfile(): Flow<UserProfile?> =
        dao.observeUserProfile().map { it?.toDomain() }

    fun observeTransactions(): Flow<List<TransactionRecord>> =
        dao.observeTransactions().map { list -> list.map { it.toDomain() } }

    fun observeSavingsGoals(): Flow<List<SavingsGoal>> =
        dao.observeSavingsGoals().map { list -> list.map { it.toDomain() } }

    fun observeTaxReliefs(): Flow<List<TaxReliefItem>> =
        dao.observeTaxReliefs().map { list -> list.map { it.toDomain() } }

    fun observeChatMessages(): Flow<List<ChatMessage>> =
        dao.observeChatMessages().map { list -> list.map { it.toDomain() } }

    suspend fun ensureInitialSeed() {
        if (dao.getProfileCount() > 0) return

        val baseTime = 1_765_000_000_000L
        dao.upsertUserProfile(
            UserProfileEntity(
                id = "local_user",
                userId = "local_user",
                displayName = "Pengguna CakeKaching!",
                email = "",
                grossSalary = 20000.0,
                dailyLimit = 250.0,
                cimbEnabled = true,
                tngEnabled = true,
                shopeeEnabled = false,
                tiktokEnabled = false
            )
        )

        val seedTransactions = listOf(
            TransactionEntity(
                id = "tx_seed_kopi_zus",
                title = "Kopi Zus",
                category = "Makanan",
                source = "TnG eWallet",
                amount = 10.00,
                transactionType = "EXPENSE",
                monthKey = "2026-12",
                dateLabel = "Hari Ini",
                timeLabel = "2:15 PM",
                createdOrder = baseTime + 1500
            ),
            TransactionEntity(
                id = "tx_seed_nasi_ayam",
                title = "Nasi Ayam & Teh Ais",
                category = "Makanan",
                source = "TnG eWallet",
                amount = 12.50,
                transactionType = "EXPENSE",
                monthKey = "2026-12",
                dateLabel = "Hari Ini",
                timeLabel = "12:45 PM",
                createdOrder = baseTime + 1400
            ),
            TransactionEntity(
                id = "tx_seed_shopee",
                title = "Shopee Mall",
                category = "Shopee/TikTok",
                source = "Shopee",
                amount = 189.00,
                transactionType = "EXPENSE",
                monthKey = "2026-12",
                dateLabel = "28 Dis",
                timeLabel = "4:45 PM",
                createdOrder = baseTime + 1300
            ),
            TransactionEntity(
                id = "tx_seed_tiktok",
                title = "TikTok Shop Live",
                category = "Shopee/TikTok",
                source = "TikTok Shop",
                amount = 291.00,
                transactionType = "EXPENSE",
                monthKey = "2026-12",
                dateLabel = "26 Dis",
                timeLabel = "9:30 PM",
                createdOrder = baseTime + 1200
            ),
            TransactionEntity(
                id = "tx_seed_kopitiam",
                title = "Kopitiam & Makan Tengahari",
                category = "Makanan",
                source = "TnG",
                amount = 24.80,
                transactionType = "EXPENSE",
                monthKey = "2026-12",
                dateLabel = "25 Dis",
                timeLabel = "1:10 PM",
                createdOrder = baseTime + 1100
            ),
            TransactionEntity(
                id = "tx_seed_transport",
                title = "Tol, Minyak & Grab",
                category = "Pengangkutan",
                source = "TnG eWallet",
                amount = 480.00,
                transactionType = "EXPENSE",
                monthKey = "2026-12",
                dateLabel = "22 Dis",
                timeLabel = "8:40 AM",
                createdOrder = baseTime + 1000
            ),
            TransactionEntity(
                id = "tx_seed_bil_unifi",
                title = "Bil Unifi & Elektrik TNB",
                category = "Bil",
                source = "CIMB",
                amount = 340.00,
                transactionType = "EXPENSE",
                monthKey = "2026-12",
                dateLabel = "20 Dis",
                timeLabel = "11:05 AM",
                createdOrder = baseTime + 900
            ),
            TransactionEntity(
                id = "tx_seed_bil_base",
                title = "Sewa & Utiliti Rumah",
                category = "Bil",
                source = "CIMB",
                amount = 640.00,
                transactionType = "EXPENSE",
                monthKey = "2026-12",
                dateLabel = "18 Dis",
                timeLabel = "10:15 AM",
                createdOrder = baseTime + 800
            ),
            TransactionEntity(
                id = "tx_seed_makanan_base",
                title = "Barangan Runcit & Makan",
                category = "Makanan",
                source = "CIMB",
                amount = 1072.70,
                transactionType = "EXPENSE",
                monthKey = "2026-12",
                dateLabel = "15 Dis",
                timeLabel = "6:20 PM",
                createdOrder = baseTime + 700
            ),
            TransactionEntity(
                id = "tx_seed_gaji_dis",
                title = "Gaji Bulanan",
                category = "Gaji",
                source = "CIMB",
                amount = 14510.00,
                transactionType = "INCOME",
                monthKey = "2026-12",
                dateLabel = "1 Dis",
                timeLabel = "9:00 AM",
                createdOrder = baseTime + 600
            ),
            TransactionEntity(
                id = "tx_seed_nov_gaji",
                title = "Gaji Bulanan",
                category = "Gaji",
                source = "CIMB",
                amount = 14510.00,
                transactionType = "INCOME",
                monthKey = "2026-11",
                dateLabel = "1 Nov",
                timeLabel = "9:00 AM",
                createdOrder = baseTime + 500
            ),
            TransactionEntity(
                id = "tx_seed_nov_makan",
                title = "Pasaraya Jaya Grocer",
                category = "Makanan",
                source = "CIMB",
                amount = 920.00,
                transactionType = "EXPENSE",
                monthKey = "2026-11",
                dateLabel = "18 Nov",
                timeLabel = "5:30 PM",
                createdOrder = baseTime + 400
            ),
            TransactionEntity(
                id = "tx_seed_nov_bil",
                title = "Bil Rumah & Internet",
                category = "Bil",
                source = "CIMB",
                amount = 960.00,
                transactionType = "EXPENSE",
                monthKey = "2026-11",
                dateLabel = "20 Nov",
                timeLabel = "11:00 AM",
                createdOrder = baseTime + 300
            ),
            TransactionEntity(
                id = "tx_seed_oct_gaji",
                title = "Gaji Bulanan",
                category = "Gaji",
                source = "CIMB",
                amount = 14510.00,
                transactionType = "INCOME",
                monthKey = "2026-10",
                dateLabel = "1 Okt",
                timeLabel = "9:00 AM",
                createdOrder = baseTime + 200
            ),
            TransactionEntity(
                id = "tx_seed_oct_makan",
                title = "Perbelanjaan Harian Oktober",
                category = "Makanan",
                source = "TnG eWallet",
                amount = 1050.00,
                transactionType = "EXPENSE",
                monthKey = "2026-10",
                dateLabel = "22 Okt",
                timeLabel = "7:15 PM",
                createdOrder = baseTime + 100
            )
        )
        dao.insertTransactions(seedTransactions)

        dao.insertSavingsGoals(
            listOf(
                SavingsGoalEntity(
                    id = "goal_kecemasan",
                    title = "Tabung Kecemasan",
                    subtitle = "Dana perlindungan 6 bulan",
                    currentAmount = 8500.0,
                    targetAmount = 18000.0,
                    iconKey = "shield",
                    accentKey = "secondary",
                    createdOrder = 1L
                ),
                SavingsGoalEntity(
                    id = "goal_jepun",
                    title = "Percutian Jepun",
                    subtitle = "Sasaran Disember 2026",
                    currentAmount = 2200.0,
                    targetAmount = 6000.0,
                    iconKey = "flight",
                    accentKey = "primary",
                    createdOrder = 2L
                )
            )
        )

        dao.insertTaxReliefs(
            listOf(
                TaxReliefEntity(
                    id = "relief_gaya_hidup",
                    title = "Gaya Hidup (Buku, Internet, Gajet)",
                    categoryCode = "GAYA_HIDUP",
                    claimedAmount = 2150.0,
                    maxAmount = 2500.0,
                    receiptCount = 6L,
                    statusLabel = "6 Resit Disimpan",
                    statusTone = "secondary",
                    createdOrder = 1L
                ),
                TaxReliefEntity(
                    id = "relief_kwsp",
                    title = "KWSP & Insurans Nyawa",
                    categoryCode = "KWSP_INSURANS",
                    claimedAmount = 7000.0,
                    maxAmount = 7000.0,
                    receiptCount = 12L,
                    statusLabel = "Auto-Sync Slip Gaji",
                    statusTone = "secondary",
                    createdOrder = 2L
                ),
                TaxReliefEntity(
                    id = "relief_perubatan",
                    title = "Perubatan & Pergigian",
                    categoryCode = "PERUBATAN",
                    claimedAmount = 850.0,
                    maxAmount = 10000.0,
                    receiptCount = 2L,
                    statusLabel = "2 Resit • Perlu Semakan",
                    statusTone = "tertiary",
                    createdOrder = 3L
                ),
                TaxReliefEntity(
                    id = "relief_sspn",
                    title = "SSPN (Simpanan Pendidikan)",
                    categoryCode = "SSPN",
                    claimedAmount = 1200.0,
                    maxAmount = 8000.0,
                    receiptCount = 1L,
                    statusLabel = "1 Resit Disimpan",
                    statusTone = "neutral",
                    createdOrder = 4L
                )
            )
        )

        dao.insertChatMessages(
            listOf(
                ChatMessageEntity(
                    id = "chat_seed_1_sync",
                    sender = "SYNC",
                    text = "Makanan",
                    timeLabel = "12:45 PM",
                    recordedAmount = 12.50,
                    recordedCategory = "Makanan",
                    syncSource = "Auto-Sync • TnG eWallet",
                    syncTitle = "Nasi Ayam & Teh Ais",
                    createdOrder = 1L
                ),
                ChatMessageEntity(
                    id = "chat_seed_2_user",
                    sender = "USER",
                    text = "Beli kopi Zus RM 10.00",
                    timeLabel = "2:15 PM",
                    createdOrder = 2L
                ),
                ChatMessageEntity(
                    id = "chat_seed_3_ai",
                    sender = "AI",
                    text = "Baik, sudah direkodkan! Kopi Zus RM 10.00 telah dimasukkan ke kategori Makanan & Minuman.",
                    timeLabel = "2:15 PM",
                    recordedAmount = 10.00,
                    recordedCategory = "Makanan",
                    dailyRemainingAfter = 227.50,
                    createdOrder = 3L
                )
            )
        )
    }

    suspend fun updateLocalIdentity(displayName: String, email: String) {
        dao.updateLocalIdentity(
            displayName = displayName.ifBlank { "Pengguna CakeKaching!" },
            email = email.trim()
        )
    }

    suspend fun updateUserProfile(
        grossSalary: Double,
        dailyLimit: Double,
        cimbEnabled: Boolean,
        tngEnabled: Boolean,
        shopeeEnabled: Boolean,
        tiktokEnabled: Boolean
    ) {
        dao.updateProfileSettings(
            grossSalary = grossSalary,
            dailyLimit = dailyLimit,
            cimbEnabled = cimbEnabled,
            tngEnabled = tngEnabled,
            shopeeEnabled = shopeeEnabled,
            tiktokEnabled = tiktokEnabled
        )
    }

    suspend fun addTransaction(
        title: String,
        category: String,
        source: String,
        amount: Double,
        transactionType: String = "EXPENSE",
        monthKey: String = "2026-12",
        dateLabel: String = "Hari Ini",
        taxCategory: String? = null
    ) {
        val cleanTitle = title.trim().take(160)
        if (cleanTitle.isEmpty() || amount <= 0.0) return
        val allowedCategories = setOf("Makanan", "Bil", "Shopee/TikTok", "Pengangkutan", "Gaji", "Lain-lain")
        val validCategory = if (category in allowedCategories) category else "Lain-lain"
        val timeLabel = SimpleDateFormat("h:mm a", Locale.US).format(Date())

        dao.insertTransaction(
            TransactionEntity(
                id = "tx_${UUID.randomUUID()}",
                title = cleanTitle,
                category = validCategory,
                source = source.trim().ifEmpty { "Manual" }.take(60),
                amount = amount,
                transactionType = if (transactionType == "INCOME") "INCOME" else "EXPENSE",
                monthKey = monthKey,
                dateLabel = dateLabel.take(40),
                timeLabel = timeLabel,
                taxCategory = taxCategory?.takeIf { it.isNotBlank() }?.take(40),
                createdOrder = System.currentTimeMillis()
            )
        )
    }

    suspend fun addChatMessage(
        sender: String,
        text: String,
        timeLabel: String,
        recordedAmount: Double? = null,
        recordedCategory: String? = null,
        dailyRemainingAfter: Double? = null,
        syncSource: String? = null,
        syncTitle: String? = null
    ) {
        val cleanText = text.trim().take(4000)
        if (cleanText.isEmpty()) return
        dao.insertChatMessage(
            ChatMessageEntity(
                id = "msg_${UUID.randomUUID()}",
                sender = sender,
                text = cleanText,
                timeLabel = timeLabel,
                recordedAmount = recordedAmount,
                recordedCategory = recordedCategory,
                dailyRemainingAfter = dailyRemainingAfter,
                syncSource = syncSource,
                syncTitle = syncTitle,
                createdOrder = System.currentTimeMillis()
            )
        )
    }

    suspend fun addSavingsGoal(
        title: String,
        subtitle: String,
        initialAmount: Double,
        targetAmount: Double,
        iconKey: String,
        accentKey: String
    ) {
        val cleanTitle = title.trim().take(100)
        if (cleanTitle.isEmpty() || targetAmount <= 0.0) return
        dao.insertSavingsGoal(
            SavingsGoalEntity(
                id = "goal_${UUID.randomUUID()}",
                title = cleanTitle,
                subtitle = subtitle.trim().ifEmpty { "Pelan simpanan peribadi" }.take(120),
                currentAmount = initialAmount.coerceAtLeast(0.0),
                targetAmount = targetAmount,
                iconKey = iconKey,
                accentKey = accentKey,
                createdOrder = System.currentTimeMillis()
            )
        )
    }

    suspend fun depositToSavingsGoal(goalId: String, newCurrentAmount: Double) {
        dao.updateSavingsGoalAmount(goalId = goalId, newCurrentAmount = newCurrentAmount.coerceAtLeast(0.0))
    }

    suspend fun addReceiptToTaxRelief(
        reliefId: String,
        newClaimedAmount: Double,
        newReceiptCount: Long,
        newStatusLabel: String
    ) {
        dao.updateTaxRelief(
            reliefId = reliefId,
            newClaimedAmount = newClaimedAmount.coerceAtLeast(0.0),
            newReceiptCount = newReceiptCount.coerceAtLeast(0L),
            newStatusLabel = newStatusLabel.take(60)
        )
    }
}
