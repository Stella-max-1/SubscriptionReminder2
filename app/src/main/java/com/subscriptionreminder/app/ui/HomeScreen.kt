package com.subscriptionreminder.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.subscriptionreminder.app.data.Subscription
import com.subscriptionreminder.app.ui.theme.Coral
import com.subscriptionreminder.app.ui.theme.Ink
import com.subscriptionreminder.app.ui.theme.Mint
import com.subscriptionreminder.app.ui.theme.MintSoft
import com.subscriptionreminder.app.ui.theme.Muted
import com.subscriptionreminder.app.ui.theme.Paper
import com.subscriptionreminder.app.ui.theme.ServiceColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: SubscriptionViewModel) {
    val subscriptions by viewModel.subscriptions.collectAsStateWithLifecycle()
    val sorted = remember(subscriptions) { subscriptions.sortedBy { it.endDate } }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<Subscription?>(null) }
    var showForm by rememberSaveable { mutableStateOf(false) }
    val selected = subscriptions.firstOrNull { it.id == selectedId } ?: sorted.firstOrNull()

    Scaffold(
        containerColor = Paper,
        bottomBar = {
            Box(Modifier.background(Paper).padding(horizontal = 18.dp, vertical = 10.dp)) {
                Button(
                    onClick = { editing = null; showForm = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Mint)
                ) {
                    Icon(Icons.Default.AddCircle, contentDescription = null)
                    Spacer(Modifier.width(9.dp))
                    Text("添加订阅", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            item { AppHeader() }
            item { SummaryCards(subscriptions) }
            selected?.let { item { ReminderTimeline(it) { editing = it; showForm = true } } }
            item {
                SubscriptionList(
                    subscriptions = sorted,
                    selectedId = selected?.id,
                    onSelect = { selectedId = it.id },
                    onEdit = { editing = it; showForm = true }
                )
            }
        }
    }

    if (showForm) {
        ModalBottomSheet(
            onDismissRequest = { showForm = false },
            containerColor = Paper,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            SubscriptionForm(
                existing = editing,
                onSave = { viewModel.save(it); showForm = false },
                onDelete = { viewModel.delete(it); showForm = false },
                onCancel = { showForm = false }
            )
        }
    }
}

@Composable
private fun AppHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(17.dp)).background(MintSoft),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.Notifications, contentDescription = null, tint = Mint) }
        Spacer(Modifier.width(13.dp))
        Column {
            Text("我的订阅", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Text("订阅提醒", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.White),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.Notifications, contentDescription = "通知已开启", tint = Ink) }
    }
}

@Composable
private fun SummaryCards(subscriptions: List<Subscription>) {
    val monthlyTotal = subscriptions.sumOf { it.monthlyEquivalent }
    val expiring = subscriptions.count { it.daysRemaining in 0..7 }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SummaryCard(Icons.Default.Wallet, "${subscriptions.size} 个", "有效订阅", Mint) }
        item { SummaryCard(Icons.Default.Payments, "¥${monthlyTotal.roundToInt()}/月", "折算月均支出", Mint) }
        item { SummaryCard(Icons.Default.CalendarMonth, "$expiring 个", "7 天内到期", Coral) }
    }
}

@Composable
private fun SummaryCard(icon: ImageVector, value: String, label: String, color: Color) {
    Card(
        modifier = Modifier.width(205.dp),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = .17f))
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(49.dp).clip(RoundedCornerShape(16.dp)).background(color.copy(alpha = .11f)),
                contentAlignment = Alignment.Center
            ) { Icon(icon, contentDescription = null, tint = color) }
            Spacer(Modifier.width(13.dp))
            Column {
                Text(value, color = color, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(label, color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ReminderTimeline(subscription: Subscription, onEdit: () -> Unit) {
    val steps = listOf(
        Triple("周期中点", "确认是否还需要继续使用", subscription.midpointDate),
        Triple("到期前 2 天", "为续费决定留出时间", subscription.twoDaysBeforeDate),
        Triple("到期当天", "最后一次到期提醒", subscription.endDate)
    )
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("REMINDER SCHEDULE", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("提醒时间线", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = onEdit, colors = ButtonDefaults.buttonColors(containerColor = MintSoft, contentColor = Mint)) {
                Icon(Icons.Default.Edit, null, Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("编辑", fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        steps.forEachIndexed { index, step ->
            Row(verticalAlignment = Alignment.Top) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(42.dp).clip(CircleShape).background(MintSoft), contentAlignment = Alignment.Center) {
                        Icon(if (index == 0) Icons.Default.Alarm else Icons.Default.Notifications, null, tint = Mint, modifier = Modifier.size(19.dp))
                    }
                    if (index < steps.lastIndex) Box(Modifier.width(1.dp).height(31.dp).background(Mint.copy(alpha = .25f)))
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.padding(top = 3.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        Text(step.first, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.weight(1f))
                        Text(step.third.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)), color = Muted, fontSize = 11.sp)
                    }
                    Text(step.second, color = Muted, fontSize = 12.sp)
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MintSoft).padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.CheckCircle, null, tint = Mint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("通知已开启，日期变更后会自动重新安排", color = Mint, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun SubscriptionList(
    subscriptions: List<Subscription>,
    selectedId: String?,
    onSelect: (Subscription) -> Unit,
    onEdit: (Subscription) -> Unit
) {
    AppCard {
        Row(verticalAlignment = Alignment.Bottom) {
            Column {
                Text("SUBSCRIPTIONS", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("我的订阅", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.weight(1f))
            Text("按到期时间", color = Muted, fontSize = 12.sp)
        }
        Spacer(Modifier.height(14.dp))
        if (subscriptions.isEmpty()) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(MintSoft.copy(alpha = .55f)).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = Mint)
                Spacer(Modifier.height(8.dp))
                Text("还没有订阅", color = Ink, fontWeight = FontWeight.Bold)
                Text("点击下方按钮添加第一个订阅", color = Muted, fontSize = 12.sp)
            }
        } else {
            subscriptions.forEachIndexed { index, item ->
                SubscriptionRow(item, selectedId == item.id, { onSelect(item) }, { onEdit(item) })
                if (index < subscriptions.lastIndex) HorizontalDivider(color = Ink.copy(alpha = .06f))
            }
        }
    }
}

@Composable
private fun SubscriptionRow(item: Subscription, selected: Boolean, onSelect: () -> Unit, onEdit: () -> Unit) {
    val color = ServiceColors[item.colorIndex.mod(ServiceColors.size)]
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
            .background(if (selected) MintSoft.copy(alpha = .6f) else Color.Transparent)
            .clickable(onClick = onSelect).padding(horizontal = 6.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(50.dp).clip(RoundedCornerShape(15.dp)).background(color), contentAlignment = Alignment.Center) {
            Text(item.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(item.name, color = Ink, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (item.price == 0.0) "免费订阅" else "¥${item.price.roundToInt()}/${item.billingCycle.unit}", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.width(6.dp))
                Text(item.billingCycle.title, color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(CircleShape).background(MintSoft).padding(horizontal = 7.dp, vertical = 3.dp))
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(item.endDate.format(DateTimeFormatter.ofPattern("yyyy/M/d")), color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(when { item.daysRemaining < 0 -> "已到期"; item.daysRemaining == 0L -> "今天到期"; else -> "${item.daysRemaining} 天后到期" }, color = if (item.daysRemaining <= 7) Coral else Muted, fontSize = 10.sp)
        }
        IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "编辑 ${item.name}", tint = Muted, modifier = Modifier.size(18.dp)) }
    }
}

@Composable
private fun AppCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(23.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Mint.copy(alpha = .15f))
    ) { Column(Modifier.padding(19.dp), content = content) }
}
