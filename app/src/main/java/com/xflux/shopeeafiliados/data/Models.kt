package com.xflux.shopeeafiliados.data

data class DailyMetric(
    val date: String,
    val clicks: Int = 0,
    val orders: Int = 0,
    val items: Int = 0,
    val sales: Double = 0.0,
    val commission: Double = 0.0,
    val newBuyers: Int = 0
)

data class AffiliateSummary(
    val clicks: Int = 0,
    val orders: Int = 0,
    val items: Int = 0,
    val sales: Double = 0.0,
    val commission: Double = 0.0,
    val newBuyers: Int = 0
) {
    val conversionRate: Double get() = if (clicks > 0) orders * 100.0 / clicks else 0.0
    val averageOrderValue: Double get() = if (orders > 0) sales / orders else 0.0
}
