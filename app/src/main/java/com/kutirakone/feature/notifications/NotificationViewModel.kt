package com.kutirakone.feature.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class NotificationItem(
    val id: String = "",
    val fromUserName: String = "",
    val message: String = "",
    val paymentMethod: String? = null,
    val type: String = "",
    val createdAtMillis: Long = 0,
    val read: Boolean = false
)

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications

    init {
        loadNotifications()
    }

    private fun loadNotifications() {
        val currentUser = auth.currentUser ?: return
        viewModelScope.launch {
            try {
                firestore.collection("notifications")
                    .whereEqualTo("toUserId", currentUser.uid)
                    .orderBy("createdAtMillis", Query.Direction.DESCENDING)
                    .addSnapshotListener { snapshot, e ->
                        if (e != null) return@addSnapshotListener
                        if (snapshot != null) {
                            val list = snapshot.documents.map { doc ->
                                doc.toObject(NotificationItem::class.java)?.copy(id = doc.id) ?: NotificationItem()
                            }
                            _notifications.value = list
                        }
                    }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            try {
                firestore.collection("notifications").document(notificationId)
                    .update("read", true).await()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
