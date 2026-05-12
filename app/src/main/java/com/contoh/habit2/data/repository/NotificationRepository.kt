package com.contoh.habit2.data.repository

import com.contoh.habit2.data.model.Notification
import com.contoh.habit2.utils.Resource
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class NotificationRepository(
    private val db: FirebaseDatabase = FirebaseDatabase.getInstance()
) {
    private val notificationsRef = db.getReference("notifications")

    fun getNotifications(userId: String): Flow<Resource<List<Notification>>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = notificationsRef.child(userId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val notifications = snapshot.children.mapNotNull { it.getValue(Notification::class.java) }
                    .sortedByDescending { it.createdAt }
                trySend(Resource.Success(notifications))
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(Resource.Error(error.message))
            }
        })
        awaitClose { notificationsRef.child(userId).removeEventListener(listener) }
    }

    suspend fun markAsRead(userId: String, notificationId: String): Resource<Unit> {
        return try {
            notificationsRef.child(userId).child(notificationId).child("isRead").setValue(true).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error marking notification as read")
        }
    }
}
