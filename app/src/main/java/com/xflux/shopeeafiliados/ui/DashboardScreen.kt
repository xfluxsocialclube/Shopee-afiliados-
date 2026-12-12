package com.xflux.shopeeafiliados.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddChart
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xflux.shopeeafiliados.data.AffiliateSummary
import com.xflux.shopeeafiliados.data.DailyMetric
import java.text.NumberFormat
import java.util.Locale

private val br = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
private val muted = Color(0xFF9EACC2)
private val green = Color(0xFF36D399)

@Composable
fun DashboardScreen(rows: List<DailyMetric>, onImport: () -> Unit, onExport: () -> Unit, error: String?, onDismissError: () -> Unit, commissionGoal: Double, onGoalChange: (Double) -> Unit) {
    var selectedRange by remember { mutableStateOf("30 dias") }
    var selectedChart by remember { mutableStateOf("Comissão") }
    var showGoalDialog by remember { mutableStateOf(false) }
    var goalInput by remember { mutableStateOf(commissionGoal.toString()) }
    val periodRows = when (selectedRange) {
        "7 dias" -> rows.takeLast(7)
        "14 dias" -> rows.takeLast(14)
        "30 dias" -> rows.takeLast(30)
        else -> rows
    }
    val total = AffiliateSummary(
        clicks = periodRows.sumOf { it.clicks }, orders = periodRows.sumOf { it.orders },
        items = periodRows.sumOf { it.items }, sales = periodRows.sumOf { it.sales },
        commission = periodRows.sumOf { it.commission }
    )
    Scaffold(containerColor = Color(0xFF0B1220)) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Spacer(Modifier.height(18.dp))
                Text("XFLUX", color = Color(0xFF4B91FF), fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                Text("Shopee Afiliados", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Seu desempenho, em um só lugar.", color = muted, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Button(onClick = onImport, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Default.CloudUpload, null); Spacer(Modifier.width(8.dp)); Text("IMPORTAR RELATÓRIO CSV")
                }
                OutlinedButton(onClick = onExport, enabled = rows.isNotEmpty(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Text("EXPORTAR MEUS DADOS EM CSV")
                }
                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error, color = Color(0xFFFF8A8A))
                    TextButton(onClick = onDismissError) { Text("Fechar") }
                }
            }
            item {
                SectionTitle("PERÍODO ANALISADO")
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("7 dias", "14 dias", "30 dias", "Tudo").forEach { range ->
                        FilterChip(selected = selectedRange == range, onClick = { selectedRange = range }, label = { Text(range, fontSize = 11.sp) })
                    }
                }
            }
item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF141F31)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Meta de comissão", color = Color.White, fontWeight = FontWeight.SemiBold)
                            TextButton(onClick = { goalInput = commissionGoal.toString(); showGoalDialog = true }) { Text("Editar meta") }
                        }
                        val progress = if (commissionGoal > 0) (total.commission / commissionGoal).toFloat().coerceIn(0f, 1f) else 0f
                        Text("${br.format(total.commission)} de ${br.format(commissionGoal)}", color = green, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), color = green, trackColor = Color(0xFF26354B))
                        Text("${String.format(Locale("pt", "BR"), "%.0f", progress * 100)}% da meta alcançada neste período.", color = muted, fontSize = 12.sp)
                    }
                }
                if (showGoalDialog) {
                    AlertDialog(
                        onDismissRequest = { showGoalDialog = false },
                        title = { Text("Definir meta de comissão") },
                        text = {
                            OutlinedTextField(value = goalInput, onValueChange = { goalInput = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' } }, label = { Text("Meta em R$") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal))
                        },
                        confirmButton = { TextButton(onClick = {
                            val parsed = goalInput.replace(".", "").replace(",", ".").toDoubleOrNull()
                            if (parsed != null && parsed > 0) onGoalChange(parsed)
                            showGoalDialog = false
                        }) { Text("Salvar") } },
                        dismissButton = { TextButton(onClick = { showGoalDialog = false }) { Text("Cancelar") } }
                    )
                }
            }
            item { SectionTitle("RESUMO DO PERÍODO") }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard("Comissão", br.format(total.commission), Icons.Default.Payments, Modifier.weight(1f), green)
                    MetricCard("Vendas", br.format(total.sales), Icons.Default.ShoppingBag, Modifier.weight(1f), Color(0xFF65A8FF))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard("Cliques", total.clicks.toString(), Icons.Default.Insights, Modifier.weight(1f), Color(0xFF38BDF8))
                    MetricCard("Pedidos", total.orders.toString(), Icons.Default.AddChart, Modifier.weight(1f), Color(0xFFFFC46B))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard("Itens vendidos", total.items.toString(), Icons.Default.ShoppingBag, Modifier.weight(1f), Color(0xFFB18CFF))
                    MetricCard("Ticket médio", br.format(total.averageOrderValue), Icons.Default.Payments, Modifier.weight(1f), Color(0xFFFFC46B))
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF141F31)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Leitura do desempenho", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        val bestDay = periodRows.maxByOrNull { it.commission }
                        Text(if (periodRows.isEmpty()) "Importe seus relatórios para receber análises automáticas." else "Você vendeu ${total.items} itens em ${periodRows.size} registros. Seu melhor dia em comissão foi ${bestDay?.date ?: "-"}, com ${br.format(bestDay?.commission ?: 0.0)}.", color = muted, fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(if (total.clicks == 0) "Ainda não há cliques suficientes para calcular a conversão." else if (total.conversionRate >= 3.0) "Sua conversão está acima de 3%. Continue monitorando a qualidade dos produtos e conteúdos." else "Acompanhe a conversão e teste chamadas, produtos e vídeos diferentes para melhorar o resultado.", color = Color(0xFFB9C9DF), fontSize = 12.sp)
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF141F31)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Conversão", color = muted, fontSize = 13.sp)
                        Text(String.format(Locale("pt", "BR"), "%.2f%%", total.conversionRate), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Text("Pedidos ÷ cliques", color = muted, fontSize = 11.sp)
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF141F31)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Evolução diária", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("Comissão", "Vendas", "Cliques", "Pedidos").forEach { metric ->
                                FilterChip(selected = selectedChart == metric, onClick = { selectedChart = metric }, label = { Text(metric, fontSize = 10.sp) })
                            }
                        }
                        if (periodRows.isEmpty()) Text("Importe um CSV para visualizar seus resultados reais.", color = muted, fontSize = 13.sp)
                        else {
                            val values = periodRows.map { r -> when (selectedChart) {
                                "Vendas" -> r.sales
                                "Cliques" -> r.clicks.toDouble()
                                "Pedidos" -> r.orders.toDouble()
                                else -> r.commission
                            } }
                            SimpleLineChart(values)
                        }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF141F31)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Últimos registros", color = Color.White, fontWeight = FontWeight.SemiBold)
                        if (periodRows.isEmpty()) Text("Nenhum relatório importado ainda.", color = muted, fontSize = 13.sp)
                        periodRows.takeLast(7).reversed().forEach { r ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(r.date, color = muted, fontSize = 12.sp)
                                Text(br.format(r.commission), color = green, fontWeight = FontWeight.SemiBold)
                            }
                            HorizontalDivider(color = Color(0xFF26354B))
                        }
                    }
                }
            }
            item { Text("Os valores exibidos vêm dos arquivos importados. Ainda não há conexão oficial automática com a Shopee.", color = muted, fontSize = 11.sp); Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable private fun SectionTitle(value: String) {
    Text(value, color = Color(0xFF91A5C2), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
}

@Composable private fun MetricCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, accent: Color) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color(0xFF141F31)), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, null, tint = accent)
            Spacer(Modifier.height(10.dp))
            Text(title, color = muted, fontSize = 12.sp)
            Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable private fun SimpleLineChart(values: List<Double>) {
    Canvas(Modifier.fillMaxWidth().height(130.dp)) {
        if (values.isEmpty()) return@Canvas
        val max = (values.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
        val min = values.minOrNull() ?: 0.0
        val range = (max - min).coerceAtLeast(1.0)
        val path = Path()
        values.forEachIndexed { i, v ->
            val x = if (values.size == 1) size.width / 2 else i * size.width / (values.size - 1)
            val y = size.height - ((v - min) / range * (size.height - 16)).toFloat() - 8
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, Color(0xFF4B91FF), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f))
        for (i in values.indices) {
            val x = if (values.size == 1) size.width / 2 else i * size.width / (values.size - 1)
            val y = size.height - ((values[i] - min) / range * (size.height - 16)).toFloat() - 8
            drawCircle(Color(0xFF36D399), 4f, Offset(x, y))
        }
    }
}
