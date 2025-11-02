@file:OptIn(ExperimentalMaterial3Api::class)package com.vtc.kas.ui

import android.content.Context
import android.graphics.pdf.PdfDocument
import android.os.Environment
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
// Import ikon AutoMirrored yang baru
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.vtc.kas.AppViewModel
import com.vtc.kas.R
import com.vtc.kas.ui.chart.BalanceLineChart
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.Year
import java.util.Locale
import kotlin.math.max
import androidx.compose.ui.text.input.PasswordVisualTransformation

@Composable
fun AppRoot(vm: AppViewModel) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "login") {
        composable("login"){ ScreenLogin(nav) }
        composable("home"){ HomeScaffold(nav, vm) }
    }
}

@Composable
fun ScreenLogin(nav: NavHostController){
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(painter = painterResource(id = R.drawable.vtc_logo), contentDescription = "Logo",
                modifier = Modifier.size(140.dp))
            Spacer(Modifier.height(16.dp))
            Text("VEST THE CROZE", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(24.dp))
            OutlinedTextField(value = user, onValueChange = { user = it }, label = { Text("Username") })
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = pass, onValueChange = { pass = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation())
            Spacer(Modifier.height(16.dp))
            Button(onClick = {
                if (user == "admin" && pass == "admin123") nav.navigate("home"){ popUpTo("login"){inclusive=true} }
            }, modifier = Modifier.fillMaxWidth()) { Text("Masuk") }
        }
    }
}

@Composable
fun HomeScaffold(nav: NavHostController, vm: AppViewModel) {
    var tab by remember { mutableStateOf(0) }
    val tabs = listOf(
        "Dashboard" to Icons.Outlined.DashboardCustomize,
        "Anggota" to Icons.Outlined.AccountCircle,
        "Pembayaran" to Icons.Outlined.CreditCard,
        // PERBAIKAN 1: Gunakan ikon AutoMirrored
        "Transaksi" to Icons.AutoMirrored.Outlined.ReceiptLong,
        "Laporan" to Icons.Outlined.Assessment
    )
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Kas Angkatan • VEST THE CROZE") },
                actions = { TextButton(onClick = { nav.navigate("login"){popUpTo("home"){inclusive=true}} }){ Text("Keluar") }})
        }
    ){ pad ->
        Column(Modifier.padding(pad)) {
            TabRow(selectedTabIndex = tab) {
                tabs.forEachIndexed { i, pair ->
                    Tab(
                        selected = i==tab, onClick = { tab = i },
                        text = { Text(pair.first) },
                        icon = { Icon(pair.second, contentDescription = pair.first) }
                    )
                }
            }
            when(tab){
                0 -> TabDashboard(vm)
                1 -> TabMembers(vm)
                2 -> TabPayments(vm)
                3 -> TabTransactions(vm)
                4 -> TabReports(vm)
            }
        }
    }
}

@Composable fun Currency(v: Long) = Text("Rp %,d".format(Locale("id","ID"), v).replace(",", "."))

@Composable
fun TabDashboard(vm: AppViewModel) {
    val totals by vm.totals.collectAsState()
    val series by vm.monthlyBalances.collectAsState()

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Pemasukan", Icons.Outlined.ArrowCircleDown, modifier = Modifier.weight(1f)) { Currency(totals.income) }
            StatCard("Pengeluaran", Icons.Outlined.ArrowCircleUp, modifier = Modifier.weight(1f)) { Currency(totals.expense) }
            StatCard("Saldo", Icons.Outlined.AccountBalanceWallet, modifier = Modifier.weight(1f)) { Currency(totals.balance) }
        }
        Spacer(Modifier.height(16.dp))
        Text("Grafik Saldo Berjalan (Tahun Ini)", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        BalanceLineChart(values = series, modifier = Modifier.fillMaxWidth().height(220.dp))
        Spacer(Modifier.height(16.dp))
        Text("Highlight", style = MaterialTheme.typography.titleMedium)
        AssistChip(onClick = {}, label = { Text("Target kas tercapai?") })
    }
}

@Composable
fun StatCard(    title: String,
                 icon: androidx.compose.ui.graphics.vector.ImageVector,
                 modifier: Modifier = Modifier,
                 content: @Composable () -> Unit
) {
    ElevatedCard(modifier) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(8.dp))
            ProvideTextStyle(value = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)) {
                content()
            }
        }
    }
}


@Composable
fun TabMembers(vm: AppViewModel) {
    val members by vm.members.collectAsState()
    var q by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(q, { q = it }, label={Text("Cari nama anggota...")}, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            OutlinedTextField(newName, { newName = it }, label={Text("Nama baru")})
            Spacer(Modifier.width(8.dp))
            Button(onClick = { if(newName.isNotBlank()){ vm.addMember(newName); newName = "" }}){ Text("Tambah") }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn {
            items(members.filter { it.name.contains(q, true) }) { m ->
                ListItem(
                    leadingContent = { Icon(Icons.Outlined.AccountCircle, contentDescription = null) },
                    headlineContent = { Text(m.name) },
                    supportingContent = { Text(if(m.active) "Aktif" else "Tidak aktif") },
                    trailingContent = {
                        Row {
                            TextButton(onClick = { vm.toggleMember(m) }) { Text(if(m.active) "Nonaktifkan" else "Aktifkan") }
                            TextButton(onClick = { vm.deleteMember(m) }) { Text("Hapus") }
                        }
                    }
                )
                // PERBAIKAN 2: Ganti Divider menjadi HorizontalDivider
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun TabPayments(vm: AppViewModel) {
    val members by vm.members.collectAsState()
    val monthly by vm.monthlyAmount.collectAsState()
    var month by remember { mutableStateOf(LocalDate.now().monthValue - 1) }
    var search by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf(monthly.toString()) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = monthName(month), onValueChange = {}, readOnly = true, label={Text("Bulan")})
            Spacer(Modifier.width(8.dp))
            OutlinedTextField(amountText, { amountText = it }, label = { Text("Nominal per bulan") })
            Spacer(Modifier.width(8.dp))
            Button(onClick = { amountText.toIntOrNull()?.let { vm.setMonthlyAmount(it) } }) { Text("Simpan") }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(search, { search = it }, label={Text("Cari nama...")}, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        LazyColumn {
            items(members.filter { it.active && it.name.contains(search, true) }) { m ->
                var paid by remember { mutableStateOf(false) }
                ListItem(
                    leadingContent = { Icon(Icons.Outlined.CreditCard, contentDescription = null) },
                    headlineContent = { Text(m.name) },
                    supportingContent = { Text("Nominal: Rp %,d".format(monthly).replace(",", ".")) },
                    trailingContent = {
                        Checkbox(checked = paid, onCheckedChange = {
                            paid = it; vm.togglePayment(m.id, month, Year.now().value)
                        })
                    }
                )
                // PERBAIKAN 3: Ganti Divider menjadi HorizontalDivider
                HorizontalDivider()
            }
        }
    }
}
private fun monthName(m:Int) = listOf("Januari","Februari","Maret","April","Mei","Juni","Juli","Agustus","September","Oktober","November","Desember")[max(0, m).coerceAtMost(11)]

@Composable
fun TabTransactions(vm: AppViewModel) {
    val txs by vm.transactions.collectAsState()
    var incDesc by remember { mutableStateOf("") }
    var incAmt by remember { mutableStateOf("") }
    var expDesc by remember { mutableStateOf("") }
    var expAmt by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ElevatedCard(Modifier.weight(1f)) {
                Column(Modifier.padding(12.dp)) {
                    Text("Tambah Pemasukan", fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(incDesc, { incDesc = it }, label={Text("Deskripsi")})
                    OutlinedTextField(incAmt, { incAmt = it }, label={Text("Jumlah")})
                    Button(onClick = { incAmt.toLongOrNull()?.let { vm.addTransaction("income", incDesc, it); incDesc=""; incAmt="" } },
                        modifier = Modifier.fillMaxWidth()) { Text("Tambah Pemasukan") }
                }
            }
            ElevatedCard(Modifier.weight(1f)) {
                Column(Modifier.padding(12.dp)) {
                    Text("Tambah Pengeluaran", fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(expDesc, { expDesc = it }, label={Text("Deskripsi")})
                    OutlinedTextField(expAmt, { expAmt = it }, label={Text("Jumlah")})
                    Button(onClick = { expAmt.toLongOrNull()?.let { vm.addTransaction("expense", expDesc, it); expDesc=""; expAmt="" } },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error)) {
                        Text("Tambah Pengeluaran")
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Riwayat Transaksi", style = MaterialTheme.typography.titleMedium)
        LazyColumn {
            items(txs) { t ->
                Column {
                    ListItem(
                        leadingContent = {
                            // PERBAIKAN 4: Gunakan ikon AutoMirrored
                            Icon(if (t.type == "income") Icons.Outlined.CreditCard else Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null)
                        },
                        headlineContent = { Text(t.description) },
                        supportingContent = { Text("${t.type.uppercase()} • ${t.date}") },
                        trailingContent = { Currency(t.amount) }
                    )
                    TextButton(
                        onClick = { vm.deleteTransaction(t) },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Hapus")
                    }
                    // PERBAIKAN 5: Ganti Divider menjadi HorizontalDivider
                    HorizontalDivider()
                }
            }
        }

    }
}

@Composable
fun TabReports(vm: AppViewModel) {
    val totals by vm.totals.collectAsState()
    val members by vm.members.collectAsState()
    val monthly by vm.monthlyAmount.collectAsState()
    val ctx = LocalContext.current

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ElevatedCard(Modifier.weight(1f)) { Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Total Pemasukan"); Spacer(Modifier.height(6.dp)); Currency(totals.income) } }
            ElevatedCard(Modifier.weight(1f)) { Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Total Pengeluaran"); Spacer(Modifier.height(6.dp)); Currency(totals.expense) } }
            ElevatedCard(Modifier.weight(1f)) { Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Saldo Akhir"); Spacer(Modifier.height(6.dp)); Currency(totals.balance) } }
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = { exportPdf(ctx, totals.income, totals.expense, totals.balance, members.map { it.name }, monthly) }) {
            Text("Export PDF")
        }
        Spacer(Modifier.height(8.dp))
        Text("Ringkasan pembayaran per anggota (indikator)", style = MaterialTheme.typography.titleMedium)
        LazyColumn { items(members){ m -> ListItem(headlineContent = { Text(m.name) }) ;
            // PERBAIKAN 6: Ganti Divider menjadi HorizontalDivider
            HorizontalDivider()
        } }
    }
}

/** Export PDF sederhana ke folder Download */
private fun exportPdf(ctx: Context, income: Long, expense: Long, balance: Long, memberNames: List<String>, monthlyAmount: Int) {
    val doc = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = doc.startPage(pageInfo)
    val c = page.canvas
    val paint = android.graphics.Paint().apply { textSize = 16f }
    var y = 40f
    paint.isFakeBoldText = true
    c.drawText("Laporan Kas Angkatan - VEST THE CROZE", 40f, y, paint)
    paint.isFakeBoldText = false
    y += 30f
    c.drawText("Total Pemasukan : Rp %,d".format(income).replace(",", "."), 40f, y, paint); y += 22f
    c.drawText("Total Pengeluaran: Rp %,d".format(expense).replace(",", "."), 40f, y, paint); y += 22f
    c.drawText("Saldo Akhir      : Rp %,d".format(balance).replace(",", "."), 40f, y, paint); y += 30f
    c.drawText("Ringkasan Anggota:", 40f, y, paint); y += 24f
    memberNames.forEachIndexed { idx, name ->
        c.drawText("${idx+1}. $name", 60f, y, paint); y += 18f
        if (y > 800f) { /* halaman berikutnya bisa ditambah kalau perlu */ }
    }
    doc.finishPage(page)
    val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
        "laporan-kas-anggota-${System.currentTimeMillis()}.pdf")
    FileOutputStream(file).use { doc.writeTo(it) }
    doc.close()
}
