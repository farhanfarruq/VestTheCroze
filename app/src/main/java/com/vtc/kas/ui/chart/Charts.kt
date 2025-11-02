package com.vtc.kas.ui.chart

import android.graphics.Color
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

@Composable
fun BalanceLineChart(modifier: Modifier = Modifier, values: List<Long>) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            LineChart(ctx).apply {
                setNoDataText("Belum ada data kas")
                axisRight.isEnabled = false
                xAxis.granularity = 1f
                legend.apply {
                    form = Legend.LegendForm.CIRCLE
                    textSize = 12f
                    typeface = Typeface.DEFAULT_BOLD
                }
                description = Description().apply { text = "" }
            }
        },
        update = { chart ->
            val entries = values.mapIndexed { i, v -> Entry(i.toFloat(), v.toFloat()) }
            val ds = LineDataSet(entries, "Saldo Berjalan").apply {
                setDrawCircles(true)
                setDrawValues(false)
                lineWidth = 2.5f
                color = Color.BLACK
                circleRadius = 3.5f
            }
            chart.data = LineData(ds)
            chart.xAxis.valueFormatter = IndexAxisValueFormatter(
                arrayOf("Jan","Feb","Mar","Apr","Mei","Jun","Jul","Agu","Sep","Okt","Nov","Des")
            )
            chart.invalidate()
        }
    )
}
