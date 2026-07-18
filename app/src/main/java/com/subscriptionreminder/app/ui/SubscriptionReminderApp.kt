package com.subscriptionreminder.app.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SubscriptionReminderApp(viewModel: SubscriptionViewModel = viewModel()) {
    HomeScreen(viewModel)
}
