package com.contoh.habit2.data.repository

import com.contoh.habit2.data.model.FeedEntry
import com.contoh.habit2.data.model.User
import com.contoh.habit2.utils.Resource
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class SocialRepository(
    private val db: FirebaseDatabase = FirebaseDatabase.getInstance()
) {
    private val usersRef = db.getReference("users")
    private val followingRef = db.getReference("following")
    private val followersRef = db.getReference("followers")
    private val feedRef = db.getReference("feed")

    fun getSocialFeed(userId: String): Flow<Resource<List<FeedEntry>>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = feedRef.child(userId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val feed = snapshot.children.mapNotNull { it.getValue(FeedEntry::class.java) }
                    .sortedByDescending { it.timestamp }
                trySend(Resource.Success(feed))
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(Resource.Error(error.message))
            }
        })
        awaitClose { feedRef.child(userId).removeEventListener(listener) }
    }

    suspend fun followUser(currentUserId: String, targetUserId: String): Resource<Unit> {
        return try {
            val now = System.currentTimeMillis()
            followingRef.child(currentUserId).child(targetUserId).child("followedAt").setValue(now).await()
            followersRef.child(targetUserId).child(currentUserId).child("followedAt").setValue(now).await()
            
            // Create notification for target user
            val currentUser = usersRef.child(currentUserId).get().await().getValue(User::class.java)
            val notifRef = db.getReference("notifications").child(targetUserId)
            val notifId = notifRef.push().key ?: ""
            val notification = mapOf(
                "notificationId" to notifId,
                "type" to "follow",
                "message" to "${currentUser?.username ?: "Someone"} started following you",
                "createdAt" to now,
                "isRead" to false,
                "fromUserId" to currentUserId
            )
            notifRef.child(notifId).setValue(notification).await()
            
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error following user")
        }
    }

    suspend fun unfollowUser(currentUserId: String, targetUserId: String): Resource<Unit> {
        return try {
            followingRef.child(currentUserId).child(targetUserId).removeValue().await()
            followersRef.child(targetUserId).child(currentUserId).removeValue().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error unfollowing user")
        }
    }

    fun isFollowing(currentUserId: String, targetUserId: String): Flow<Boolean> = callbackFlow {
        val listener = followingRef.child(currentUserId).child(targetUserId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.exists())
            }
            override fun onCancelled(error: DatabaseError) {}
        })
        awaitClose { followingRef.child(currentUserId).child(targetUserId).removeEventListener(listener) }
    }

    suspend fun searchUsers(query: String): Resource<List<User>> {
        return try {
            val snapshot = usersRef.get().await()
            val users = snapshot.children.mapNotNull { it.getValue(User::class.java) }
                .filter { it.username.contains(query, ignoreCase = true) }
            Resource.Success(users)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error searching users")
        }
    }
}
