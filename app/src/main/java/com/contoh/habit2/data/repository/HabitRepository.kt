package com.contoh.habit2.data.repository

import com.contoh.habit2.data.model.Habit
import com.contoh.habit2.data.model.HabitLog
import com.contoh.habit2.utils.Resource
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

class HabitRepository(
    private val db: FirebaseDatabase = FirebaseDatabase.getInstance()
) {
    private val habitsRef = db.getReference("habits")
    private val logsRef = db.getReference("habit_logs")

    fun getMyHabits(userId: String): Flow<Resource<List<Habit>>> = callbackFlow {
        trySend(Resource.Loading())
        val query = habitsRef.orderByChild("userId").equalTo(userId)
        val listener = query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val habits = snapshot.children.mapNotNull { it.getValue(Habit::class.java) }
                trySend(Resource.Success(habits))
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(Resource.Error(error.message))
            }
        })
        awaitClose { query.removeEventListener(listener) }
    }

    suspend fun createHabit(habit: Habit): Resource<Unit> {
        return try {
            val key = habitsRef.push().key ?: return Resource.Error("Could not generate key")
            val newHabit = habit.copy(habitId = key)
            habitsRef.child(key).setValue(newHabit).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error creating habit")
        }
    }

    suspend fun deleteHabit(habitId: String): Resource<Unit> {
        return try {
            habitsRef.child(habitId).removeValue().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error deleting habit")
        }
    }

    suspend fun markHabitComplete(userId: String, habit: Habit): Resource<Unit> {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        return try {
            val logRef = logsRef.child(userId).child(habit.habitId)
            
            // Check if already completed today
            val snapshot = logRef.orderByChild("date").equalTo(today).get().await()
            if (snapshot.exists()) {
                return Resource.Error("Habit already completed today")
            }

            val logId = logRef.push().key ?: return Resource.Error("Could not generate log key")
            val log = HabitLog(logId, today, "Done")
            logRef.child(logId).setValue(log).await()

            // Update streak
            val newStreak = habit.streakCount + 1
            habitsRef.child(habit.habitId).child("streakCount").setValue(newStreak).await()
            
            // Push to feed if public
            if (habit.isPublic) {
                val username = db.getReference("users").child(userId).child("username").get().await().getValue(String::class.java) ?: "User"
                val feedRef = db.getReference("feed").child(userId) // Own feed
                val activityId = feedRef.push().key ?: ""
                val feedEntry = mapOf(
                    "activityId" to activityId,
                    "userId" to userId,
                    "username" to username,
                    "habitTitle" to habit.title,
                    "status" to "Done",
                    "timestamp" to System.currentTimeMillis()
                )
                
                // Add to own feed and followers' feeds (simplification: just global feed for now or own feed)
                // Real implementation would iterate through followers.
                db.getReference("feed").child(userId).child(activityId).setValue(feedEntry).await()
            }

            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error completing habit")
        }
    }
}
