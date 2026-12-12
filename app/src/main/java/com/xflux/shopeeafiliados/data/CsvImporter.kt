package com.xflux.shopeeafiliados.data

import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.text.Normalizer

object CsvImporter {
    fun read(input: InputStream): List<DailyMetric> {
        val lines = BufferedReader(InputStreamReader(input, Charsets.UTF_8))
            .readLines().filter { it.isNotBlank() }
        if (lines.size < 2) return emptyList()

        val first = lines.first().removePrefix("\uFEFF")
        val delimiter = if (first.count { it == ';' } > first.count { it == ',' }) ';' else ','
        val headers = split(first, delimiter).map { normalize(it) }

        fun findHeader(vararg aliases: String): Int {
            val normalizedAliases = aliases.map { normalize(it) }
            return headers.indexOfFirst { header ->
                normalizedAliases.any { alias -> header == alias || header.startsWith("$alias ") }
            }
        }

        val dateI = findHeader("data", "date", "dia")
        val clicksI = findHeader("cliques", "clicks", "visitas")
        val ordersI = findHeader("pedidos", "orders")
        val itemsI = findHeader("itens vendidos", "itens", "items", "produtos")
        val salesI = findHeader("valor do pedido", "valor vendido", "vendas", "sales", "gmv")
        val commissionI = findHeader("comissao est", "comissao", "comissoes", "commission")
        val newBuyersI = findHeader("novos compradores", "new buyers", "novos clientes")

        if (dateI < 0) throw IllegalArgumentException("Não encontrei a coluna Data.")
        if (clicksI < 0 || ordersI < 0 || itemsI < 0) {
            throw IllegalArgumentException("O CSV não contém todas as colunas de cliques, pedidos e itens vendidos.")
        }
        if (salesI < 0 || commissionI < 0) {
            throw IllegalArgumentException("Não reconheci as colunas de vendas e comissão deste relatório.")
        }

        return lines.drop(1).mapNotNull { line ->
            val cells = split(line, delimiter)
            fun value(i: Int) = if (i >= 0) cells.getOrNull(i).orEmpty().trim().trim('"') else ""
            fun number(i: Int): Double {
                val raw = value(i).replace("R$", "").replace(" ", "").replace("%", "")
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
                commission = number(commissionI),
                newBuyers = number(newBuyersI).toInt()
            )
        }
    }

    private fun normalize(value: String): String {
        val unaccented = Normalizer.normalize(value.replace("\uFEFF", "").trim().lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
        return unaccented.replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim().replace(Regex("\\s+"), " ")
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
                    cell.append('"'); i++
                } else quoted = !quoted
            } else if (ch == delimiter && !quoted) {
                out += cell.toString(); cell.setLength(0)
            } else cell.append(ch)
            i++
        }
        out += cell.toString()
        return out
    }
}
