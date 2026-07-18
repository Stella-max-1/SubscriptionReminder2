package com.subscriptionreminder.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.ui.unit.dp
import com.subscriptionreminder.app.data.BillingCycle
import com.subscriptionreminder.app.data.Subscription
import com.subscriptionreminder.app.data.datePickerMillisToLocalDate
import com.subscriptionreminder.app.data.toDatePickerMillis
import com.subscriptionreminder.app.ui.theme.Coral
import com.subscriptionreminder.app.ui.theme.Ink
import com.subscriptionreminder.app.ui.theme.Mint
import com.subscriptionreminder.app.ui.theme.MintSoft
import com.subscriptionreminder.app.ui.theme.Muted
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionForm(
    existing: Subscription?,
    onSave: (Subscription) -> Unit,
    onDelete: (Subscription) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
    var price by remember(existing?.id) { mutableStateOf(existing?.price?.takeIf { it > 0 }?.toString().orEmpty()) }
    var cycle by remember(existing?.id) { mutableStateOf(existing?.billingCycle ?: BillingCycle.MONTHLY) }
    var startDate by remember(existing?.id) { mutableStateOf(existing?.startDate ?: LocalDate.now()) }
    var endDate by remember(existing?.id) { mutableStateOf(existing?.endDate ?: cycle.suggestedEndDate(startDate)) }
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }
    val valid = name.isNotBlank() && endDate.isAfter(startDate)

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
            .navigationBarsPadding().padding(bottom = 18.dp)
    ) {
        Text(if (existing == null) "添加订阅" else "更新订阅", color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 15.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("充值平台") },
            placeholder = { Text("例如：Netflix") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(Modifier.height(15.dp))
        Text("订阅周期", color = Muted, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(BillingCycle.entries) { option ->
                FilterChip(
                    selected = cycle == option,
                    onClick = {
                        cycle = option
                        if (option != BillingCycle.CUSTOM) endDate = option.suggestedEndDate(startDate)
                    },
                    label = { Text(option.title) }
                )
            }
        }

        OutlinedTextField(
            value = price,
            onValueChange = { price = it.filter { char -> char.isDigit() || char == '.' } },
            label = { Text("本周期费用（可选）") },
            prefix = { Text("¥") },
            supportingText = { Text("季度和年度费用会自动折算为月均支出") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DateButton("充值日期", startDate, { pickingStart = true }, Modifier.weight(1f))
            DateButton("到期日期", endDate, { pickingEnd = true }, Modifier.weight(1f))
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 15.dp).background(MintSoft, RoundedCornerShape(15.dp)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Mint)
            Spacer(Modifier.width(10.dp))
            Column {
                Text("自动安排 3 次提醒", color = Ink, fontWeight = FontWeight.Bold)
                Text("周期中点、到期前 2 天和到期当天", color = Muted)
            }
        }

        Button(
            onClick = {
                onSave(
                    Subscription(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        name = name.trim(),
                        price = price.toDoubleOrNull() ?: 0.0,
                        billingCycle = cycle,
                        startDate = startDate,
                        endDate = endDate,
                        colorIndex = existing?.colorIndex ?: (0..4).random()
                    )
                )
            },
            enabled = valid,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Mint)
        ) { Text(if (existing == null) "保存订阅" else "保存并重新安排提醒", fontWeight = FontWeight.Bold) }

        if (existing != null) {
            TextButton(onClick = { onDelete(existing) }, modifier = Modifier.fillMaxWidth()) {
                Text("删除此订阅", color = Coral)
            }
        }
        TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("取消") }
    }

    if (pickingStart) {
        AppDatePickerDialog(startDate) { picked ->
            pickingStart = false
            picked?.let {
                startDate = it
                if (cycle != BillingCycle.CUSTOM) endDate = cycle.suggestedEndDate(it)
            }
        }
    }
    if (pickingEnd) {
        AppDatePickerDialog(endDate) { picked ->
            pickingEnd = false
            picked?.let { endDate = it }
        }
    }
}

@Composable
private fun DateButton(label: String, date: LocalDate, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(onClick = onClick, modifier = modifier.height(58.dp), shape = RoundedCornerShape(14.dp)) {
        Column(horizontalAlignment = Alignment.Start) {
            Text(label, color = Muted)
            Text(date.format(DateTimeFormatter.ofPattern("yyyy/M/d")), color = Ink, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppDatePickerDialog(initial: LocalDate, onResult: (LocalDate?) -> Unit) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initial.toDatePickerMillis())
    DatePickerDialog(
        onDismissRequest = { onResult(null) },
        confirmButton = { TextButton(onClick = { onResult(state.selectedDateMillis?.datePickerMillisToLocalDate()) }) { Text("确定") } },
        dismissButton = { TextButton(onClick = { onResult(null) }) { Text("取消") } }
    ) { DatePicker(state = state) }
}
