package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ChatMessage
import com.example.data.model.SavingsGoal
import com.example.data.model.TaxReliefItem
import com.example.data.model.TransactionRecord
import com.example.data.model.UserProfile

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "local_user",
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

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: String = "local_user",
    val title: String,
    val category: String,
    val source: String,
    val amount: Double,
    val transactionType: String,
    val monthKey: String,
    val dateLabel: String,
    val timeLabel: String,
    val taxCategory: String? = null,
    val createdOrder: Long = System.currentTimeMillis()
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey val id: String,
    val userId: String = "local_user",
    val title: String,
    val subtitle: String,
    val currentAmount: Double,
    val targetAmount: Double,
    val iconKey: String,
    val accentKey: String,
    val createdOrder: Long = System.currentTimeMillis()
)

@Entity(tableName = "tax_reliefs")
data class TaxReliefEntity(
    @PrimaryKey val id: String,
    val userId: String = "local_user",
    val title: String,
    val categoryCode: String,
    val claimedAmount: Double,
    val maxAmount: Double,
    val receiptCount: Long,
    val statusLabel: String,
    val statusTone: String,
    val createdOrder: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val userId: String = "local_user",
    val sender: String,
    val text: String,
    val timeLabel: String,
    val recordedAmount: Double? = null,
    val recordedCategory: String? = null,
    val dailyRemainingAfter: Double? = null,
    val syncSource: String? = null,
    val syncTitle: String? = null,
    val createdOrder: Long = System.currentTimeMillis()
)

fun UserProfileEntity.toDomain() = UserProfile(
    id = id,
    userId = userId,
    displayName = displayName,
    email = email,
    grossSalary = grossSalary,
    dailyLimit = dailyLimit,
    cimbEnabled = cimbEnabled,
    tngEnabled = tngEnabled,
    shopeeEnabled = shopeeEnabled,
    tiktokEnabled = tiktokEnabled
)

fun TransactionEntity.toDomain() = TransactionRecord(
    id = id,
    userId = userId,
    title = title,
    category = category,
    source = source,
    amount = amount,
    transactionType = transactionType,
    monthKey = monthKey,
    dateLabel = dateLabel,
    timeLabel = timeLabel,
    taxCategory = taxCategory
)

fun SavingsGoalEntity.toDomain() = SavingsGoal(
    id = id,
    userId = userId,
    title = title,
    subtitle = subtitle,
    currentAmount = currentAmount,
    targetAmount = targetAmount,
    iconKey = iconKey,
    accentKey = accentKey
)

fun TaxReliefEntity.toDomain() = TaxReliefItem(
    id = id,
    userId = userId,
    title = title,
    categoryCode = categoryCode,
    claimedAmount = claimedAmount,
    maxAmount = maxAmount,
    receiptCount = receiptCount,
    statusLabel = statusLabel,
    statusTone = statusTone
)

fun ChatMessageEntity.toDomain() = ChatMessage(
    id = id,
    userId = userId,
    sender = sender,
    text = text,
    timeLabel = timeLabel,
    recordedAmount = recordedAmount,
    recordedCategory = recordedCategory,
    dailyRemainingAfter = dailyRemainingAfter,
    syncSource = syncSource,
    syncTitle = syncTitle
)
