package com.xflux.shopeeafiliados.data

import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.text.Normalizer

object CsvImporter {
    fun read(input: InputStream): List<DailyMetric> {
        val lines = BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readLines().filter { it.isNotBlank() }
        if (lines.size < 2) return emptyList()
        val delimiter = if (lines.first().count { it == ';' } > lines.first().count { it == ',' }) ';' else ','
        val headers = split(lines.first(), delimiter).map { normalize(it) }
        fun index(vararg names: String) = headers.indexOfFirst { h -> names.any { normalize(it) == h } }
        val dateI = index("data", "date", "dia")
        val clicksI = index("cliques", "clicks", "visitas")
        val ordersI = index("pedidos", "orders")
        val itemsI = index("itens", "items", "produtos")
        val salesI = index("vendas", "valor vendido", "sales", "gmv")
        val commissionI = index("comissao", "comissoes", "commission")
        if (dateI < 0) throw IllegalArgumentException("Não encontrei a coluna Data.")
        return lines.drop(1).mapNotNull { line ->
            val cells = split(line, delimiter)
            fun value(i: Int) = if (i >= 0) cells.getOrNull(i).orEmpty().trim().trim('"') else ""
            fun number(i: Int): Double {
                val raw = value(i).replace("R$", "").replace(" ", "")
                val normalized = when {
                    raw.contains(",") && raw.contains(".") -> raw.replace(".", "").replace(",", ".")
                    raw.contains(",") -> raw.replace(",", ".")
                    else -> raw
                }
                return normalized.toDoubleOrNull() ?: 0.0
            }
            val date = value(dateI)
            if (date.isBlank()) null else DailyMetric(
                date = date,
                clicks = number(clicksI).toInt(),
                orders = number(ordersI).toInt(),
                items = number(itemsI).toInt(),
                sales = number(salesI),
                commission = number(commissionI)
            )
        }
    }

    private fun normalize(s: String) = Normalizer.normalize(s.trim().lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")

    private fun split(line: String, delimiter: Char): List<String> {
        val out = mutableListOf<String>()
        val cell = StringBuilder()
        var quoted = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            if (ch == '"') {
                if (quoted && i + 1 < line.length && line[i + 1] == '"') { cell.append('"'); i++ }
                else quoted = !quoted
            } else if (ch == delimiter && !quoted) {
                out += cell.toString()
                cell.setLength(0)
            } else cell.append(ch)
            i++
        }
        out += cell.toString()
        return out
    }
}
