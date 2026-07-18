package com.subscriptionreminder.app.data

import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.util.UUID

data class Subscription(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val price: Double,
    val billingCycle: BillingCycle,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val colorIndex: Int = 0
) {
    val midpointDate: LocalDate
        get() = startDate.plusDays(ChronoUnit.DAYS.between(startDate, endDate) / 2)

    val twoDaysBeforeDate: LocalDate
        get() = endDate.minusDays(2)

    val daysRemaining: Long
        get() = ChronoUnit.DAYS.between(LocalDate.now(), endDate)

    val monthlyEquivalent: Double
        get() = billingCycle.monthCount?.let { price / it.toDouble() }
            ?: price / (ChronoUnit.DAYS.between(startDate, endDate).coerceAtLeast(1) / 30.44).coerceAtLeast(1.0)

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("price", price)
        put("billingCycle", billingCycle.name)
        put("startDate", startDate.toEpochDay())
        put("endDate", endDate.toEpochDay())
        put("colorIndex", colorIndex)
    }

    companion object {
        fun fromJson(json: JSONObject): Subscription = Subscription(
            id = json.getString("id"),
            name = json.getString("name"),
            price = json.optDouble("price", 0.0),
            billingCycle = runCatching { BillingCycle.valueOf(json.getString("billingCycle")) }
                .getOrDefault(BillingCycle.MONTHLY),
            startDate = LocalDate.ofEpochDay(json.getLong("startDate")),
            endDate = LocalDate.ofEpochDay(json.getLong("endDate")),
            colorIndex = json.optInt("colorIndex", 0)
        )

        fun samples(): List<Subscription> {
            val today = LocalDate.now()
            return listOf(
                Subscription(name = "Netflix", price = 79.0, billingCycle = BillingCycle.MONTHLY, startDate = today.minusMonths(1).plusDays(6), endDate = today.plusDays(6), colorIndex = 1),
                Subscription(name = "ChatGPT Plus", price = 158.0, billingCycle = BillingCycle.MONTHLY, startDate = today.minusMonths(1).plusDays(7), endDate = today.plusDays(7), colorIndex = 0),
                Subscription(name = "Spotify", price = 45.0, billingCycle = BillingCycle.QUARTERLY, startDate = today, endDate = today.plusMonths(3), colorIndex = 3),
                Subscription(name = "iCloud+", price = 360.0, billingCycle = BillingCycle.YEARLY, startDate = today, endDate = today.plusYears(1), colorIndex = 2)
            )
        }
    }
}

fun LocalDate.toDatePickerMillis(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun Long.datePickerMillisToLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
