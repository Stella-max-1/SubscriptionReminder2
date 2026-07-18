package com.subscriptionreminder.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.subscriptionreminder.app.data.Subscription
import com.subscriptionreminder.app.data.SubscriptionRepository
import com.subscriptionreminder.app.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SubscriptionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SubscriptionRepository(application)
    private val _subscriptions = MutableStateFlow(repository.load())
    val subscriptions: StateFlow<List<Subscription>> = _subscriptions.asStateFlow()

    init {
        _subscriptions.value.forEach { ReminderScheduler.schedule(application, it) }
    }

    fun save(subscription: Subscription) {
        _subscriptions.update { current ->
            val updated = if (current.any { it.id == subscription.id }) {
                current.map { if (it.id == subscription.id) subscription else it }
            } else {
                current + subscription
            }
            repository.save(updated)
            updated
        }
        ReminderScheduler.schedule(getApplication(), subscription)
    }

    fun delete(subscription: Subscription) {
        _subscriptions.update { current ->
            val updated = current.filterNot { it.id == subscription.id }
            repository.save(updated)
            updated
        }
        ReminderScheduler.cancel(getApplication(), subscription.id)
    }
}
