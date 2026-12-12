package com.xflux.shopeeafiliados

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xflux.shopeeafiliados.data.CsvImporter
import com.xflux.shopeeafiliados.data.DailyMetric
import com.xflux.shopeeafiliados.data.MetricsStore
import com.xflux.shopeeafiliados.ui.DashboardScreen
import com.xflux.shopeeafiliados.ui.XfluxTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = MetricsStore(this)
        setContent {
            var rows by remember { mutableStateOf(store.load()) }
            val goalPrefs = remember { getSharedPreferences("xflux_goals", MODE_PRIVATE) }
            var commissionGoal by remember { mutableStateOf(goalPrefs.getFloat("commission_goal", 1000f).toDouble()) }
            var error by remember { mutableStateOf<String?>(null) }
            val exportPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri: Uri? ->
                if (uri != null) try {
                    val csv = buildString {
                        appendLine("data;cliques;pedidos;itens;vendas;comissao;novos_compradores")
                        rows.forEach { r -> appendLine("${r.date};${r.clicks};${r.orders};${r.items};${r.sales.toString().replace(".", ",")};${r.commission.toString().replace(".", ",")};${r.newBuyers}") }
                    }
                    contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray(Charsets.UTF_8)) }
                    error = null
                } catch (e: Exception) { error = e.message ?: "Falha ao exportar CSV." }
            }
            val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
                if (uri != null) try {
                    contentResolver.openInputStream(uri)?.use { stream ->
                        val imported = CsvImporter.read(stream)
                        if (imported.isEmpty()) error = "O arquivo não contém linhas válidas."
                        else { rows = imported; store.save(imported); error = null }
                    }
                } catch (e: Exception) { error = e.message ?: "Falha ao importar CSV." }
            }
            XfluxTheme {
                DashboardScreen(rows = rows, onImport = { picker.launch(arrayOf("text/*", "text/csv", "application/vnd.ms-excel")) },
                    onExport = { exportPicker.launch("XFLUX-Shopee-relatorio.csv") }, error = error, onDismissError = { error = null }, commissionGoal = commissionGoal, onGoalChange = { newGoal -> commissionGoal = newGoal; goalPrefs.edit().putFloat("commission_goal", newGoal.toFloat()).apply() })
            }
        }
    }
}
