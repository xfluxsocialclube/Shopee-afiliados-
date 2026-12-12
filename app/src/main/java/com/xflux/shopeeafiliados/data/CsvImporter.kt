package com.xflux.shopeeafiliados.data

import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.text.Normalizer

object CsvImporter {
    fun read(input: InputStream): List<DailyMetric> {
        val lines = BufferedReader(InputStreamReader(input, Charsets.UTF_8))
            .readLines()
            .filter { it.isNotBlank() }
        if (lines.size < 2) return emptyList()

        val delimiter = if (lines.first().count { it == ';' } > lines.first().count { it == ',' }) ';' else ','
        // Shopee exports UTF-8 CSV with a BOM, which must be removed before matching the first header.
        val headers = split(lines.first().removePrefix("\uFEFF"), delimiter).map { normalize(it) }

        fun index(vararg names: String) = headers.indexOfFirst { header ->
            names.any { normalize(it) == header }
        }

        val dateI = index("data", "date", "dia")
        val clicksI = index("cliques", "clicks", "visitas")
        val ordersI = index("pedidos", "orders")
        val itemsI = index("itens", "itens vendidos", "items", "produtos")
        val salesI = index("vendas", "valor vendido", "valor do pedido", "sales", "gmv")
        val commissionI = index("comissao", "comissoes", "comissao est", "commission")

        if (dateI < 0) throw IllegalArgumentException("Não encontrei a coluna Data.")
        if (lines.size < 2) return emptyList()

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

    private fun normalize(value: String): String {
        val withoutBom = value.replace("\uFEFF", "")
        val unaccented = Normalizer.normalize(withoutBom.trim().lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
        return unaccented
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")
    }

    private fun split(line: String, delimiter: Char): List<String> {
        val out = mutableListOf<String>()
        val cell = StringBuilder()
        var quoted = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            if (ch == '"') {
                if (quoted && i + 1 < line.length && line[i + 1] == '"') {
                    cell.append('"')
                    i++
                } else {
                    quoted = !quoted
                }
            } else if (ch == delimiter && !quoted) {
                out += cell.toString()
                cell.setLength(0)
            } else {
                cell.append(ch)
            }
            i++
        }
        out += cell.toString()
        return out
    }
}
