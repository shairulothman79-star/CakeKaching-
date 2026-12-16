package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CakeKachingDao {
    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    fun observeUserProfile(id: String = "local_user"): Flow<UserProfileEntity?>

    @Query("SELECT COUNT(*) FROM user_profile")
    suspend fun getProfileCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    @Query(
        """
        UPDATE user_profile
        SET grossSalary = :grossSalary,
            dailyLimit = :dailyLimit,
            cimbEnabled = :cimbEnabled,
            tngEnabled = :tngEnabled,
            shopeeEnabled = :shopeeEnabled,
            tiktokEnabled = :tiktokEnabled
        WHERE id = :id
        """
    )
    suspend fun updateProfileSettings(
        id: String = "local_user",
        grossSalary: Double,
        dailyLimit: Double,
        cimbEnabled: Boolean,
        tngEnabled: Boolean,
        shopeeEnabled: Boolean,
        tiktokEnabled: Boolean
    )

    @Query(
        """
        UPDATE user_profile
        SET displayName = :displayName,
            email = :email
        WHERE id = :id
        """
    )
    suspend fun updateLocalIdentity(
        id: String = "local_user",
        displayName: String,
        email: String
    )

    @Query("SELECT * FROM transactions ORDER BY createdOrder DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(items: List<TransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(item: TransactionEntity)

    @Query("SELECT * FROM savings_goals ORDER BY createdOrder ASC")
    fun observeSavingsGoals(): Flow<List<SavingsGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoals(items: List<SavingsGoalEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoal(item: SavingsGoalEntity)

    @Query("UPDATE savings_goals SET currentAmount = :newCurrentAmount WHERE id = :goalId")
    suspend fun updateSavingsGoalAmount(goalId: String, newCurrentAmount: Double)

    @Query("SELECT * FROM tax_reliefs ORDER BY createdOrder ASC")
    fun observeTaxReliefs(): Flow<List<TaxReliefEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaxReliefs(items: List<TaxReliefEntity>)

    @Query(
        """
        UPDATE tax_reliefs
        SET claimedAmount = :newClaimedAmount,
            receiptCount = :newReceiptCount,
            statusLabel = :newStatusLabel
        WHERE id = :reliefId
        """
    )
    suspend fun updateTaxRelief(
        reliefId: String,
        newClaimedAmount: Double,
        newReceiptCount: Long,
        newStatusLabel: String
    )

    @Query("SELECT * FROM chat_messages ORDER BY createdOrder ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessages(items: List<ChatMessageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(item: ChatMessageEntity)
}
