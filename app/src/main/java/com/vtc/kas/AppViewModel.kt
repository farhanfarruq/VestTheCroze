package com.vtc.kas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vtc.kas.data.*
import com.vtc.kas.prefs.Prefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Year

data class DashboardTotals(val income: Long, val expense: Long) {
    val balance: Long get() = income - expense
}

class AppViewModel(app: Application): AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private val prefs = Prefs(app)
    private val memberDao = db.memberDao()
    private val paymentDao = db.paymentDao()
    private val txDao = db.transactionDao()

    val members = memberDao.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val transactions = txDao.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val monthlyAmount = prefs.monthlyAmount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 20000)

    val totals: StateFlow<DashboardTotals> =
        combine(paymentDao.allCount(), transactions, monthlyAmount) { paymentCount, txs, monthly ->
            val memberPayments = paymentCount.toLong() * monthly
            val inc = memberPayments + txs.filter { it.type == "income" }.sumOf { it.amount }
            val exp = txs.filter { it.type == "expense" }.sumOf { it.amount }
            DashboardTotals(inc, exp)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardTotals(0,0))

    // 🔥 Grafik saldo bulanan kumulatif (tahun berjalan)
    private val paymentsFlow = paymentDao.getAllFlow()
    val monthlyBalances: StateFlow<List<Long>> =
        combine(paymentsFlow, transactions, monthlyAmount) { pays, txs, monthly ->
            val yearNow = Year.now().value
            val paidCountByMonth = IntArray(12)
            pays.filter { it.year == yearNow }.forEach { paidCountByMonth[it.month]++ }

            val incomeFromFees = LongArray(12) { i -> paidCountByMonth[i].toLong() * monthly }
            val incomeTx = LongArray(12)
            val expenseTx = LongArray(12)
            txs.forEach {
                val m = it.date.monthValue - 1
                if (m in 0..11) {
                    if (it.type == "income") incomeTx[m] += it.amount else expenseTx[m] += it.amount
                }
            }
            val net = LongArray(12) { i -> incomeFromFees[i] + incomeTx[i] - expenseTx[i] }
            val cum = ArrayList<Long>(12)
            var running = 0L
            for (i in 0 until 12) { running += net[i]; cum.add(running) }
            cum
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), List(12){0L})

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val seeded = prefs.seeded.first()
            if (!seeded && memberDao.count() == 0) {
                memberDao.insertAll(initialMembersNames.map { Member(name = it, active = true) })
                prefs.setSeeded(true)
            }
        }
    }

    fun setMonthlyAmount(value: Int) = viewModelScope.launch { prefs.setMonthlyAmount(value) }
    fun togglePayment(memberId: Long, month: Int, year: Int = Year.now().value) = viewModelScope.launch(Dispatchers.IO) {
        val paid = paymentDao.isPaid(memberId, month, year)
        if (paid) paymentDao.delete(memberId, month, year) else paymentDao.upsert(Payment(memberId, month, year))
    }

    fun addMember(name: String) = viewModelScope.launch(Dispatchers.IO) { memberDao.insert(Member(name = name.trim().uppercase())) }
    fun toggleMember(member: Member) = viewModelScope.launch(Dispatchers.IO) { memberDao.update(member.copy(active = !member.active)) }
    fun deleteMember(member: Member) = viewModelScope.launch(Dispatchers.IO) { memberDao.delete(member) }

    fun addTransaction(type:String, desc:String, amount:Long) = viewModelScope.launch(Dispatchers.IO) {
        txDao.insert(CashTransaction(type = type, description = desc, amount = amount, date = LocalDate.now()))
    }
    fun deleteTransaction(tx: CashTransaction) = viewModelScope.launch(Dispatchers.IO) { txDao.delete(tx) }
}
