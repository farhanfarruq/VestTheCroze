package com.vtc.kas.data

import androidx.room.*
import java.time.LocalDate

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo val name: String,
    @ColumnInfo val active: Boolean = true
)

@Entity(
    tableName = "payments",
    primaryKeys = ["memberId","month","year"],
    indices = [Index("memberId")]
)
data class Payment(
    val memberId: Long,
    val month: Int, // 0..11
    val year: Int   // e.g., 2025
)

@Entity(tableName = "transactions")
data class CashTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "income" or "expense"
    val description: String,
    val amount: Long,
    val date: LocalDate = LocalDate.now()
)
