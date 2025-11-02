package com.vtc.kas.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Query("SELECT * FROM members ORDER BY name ASC")
    fun getAll(): Flow<List<Member>>
    @Insert suspend fun insertAll(members: List<Member>)
    @Insert suspend fun insert(member: Member): Long
    @Update suspend fun update(member: Member)
    @Delete suspend fun delete(member: Member)
    @Query("SELECT COUNT(*) FROM members") suspend fun count(): Int
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments WHERE memberId=:memberId")
    fun byMember(memberId: Long): Flow<List<Payment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(payment: Payment)

    @Query("DELETE FROM payments WHERE memberId=:memberId AND month=:month AND year=:year")
    suspend fun delete(memberId: Long, month: Int, year: Int)

    @Query("SELECT COUNT(*) FROM payments")
    fun allCount(): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM payments WHERE memberId=:memberId AND month=:month AND year=:year)")
    suspend fun isPaid(memberId: Long, month: Int, year: Int): Boolean

    // 🔥 Tambahan untuk grafik
    @Query("SELECT * FROM payments")
    fun getAllFlow(): Flow<List<Payment>>
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    fun getAll(): Flow<List<CashTransaction>>
    @Insert suspend fun insert(tx: CashTransaction): Long
    @Delete suspend fun delete(tx: CashTransaction)
}
