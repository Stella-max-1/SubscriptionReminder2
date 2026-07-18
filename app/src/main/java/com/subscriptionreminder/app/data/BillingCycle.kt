package com.subscriptionreminder.app.data

import java.time.LocalDate

enum class BillingCycle(
    val title: String,
    val unit: String,
    val monthCount: Long?
) {
    MONTHLY("月度", "月", 1),
    QUARTERLY("季度", "季", 3),
    YEARLY("年度", "年", 12),
    CUSTOM("自定义", "周期", null);

    fun suggestedEndDate(start: LocalDate): LocalDate =
        monthCount?.let(start::plusMonths) ?: start
}
