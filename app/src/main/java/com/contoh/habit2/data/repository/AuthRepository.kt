package com.contoh.habit2.data.repository

import com.contoh.habit2.data.model.User
import com.contoh.habit2.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseDatabase = FirebaseDatabase.getInstance()
) {
    val currentUser: User?
        get() = auth.currentUser?.let {
            User(it.uid, it.displayName ?: "", it.email ?: "", it.photoUrl?.toString() ?: "")
        }

    fun isUserLoggedIn(): Boolean = auth.currentUser != null

    suspend fun login(email: String, orgPassword: String): Resource<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, orgPassword).await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                Resource.Success(User(firebaseUser.uid, firebaseUser.displayName ?: "", firebaseUser.email ?: ""))
            } else {
                Resource.Error("Login failed")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An unknown error occurred")
        }
    }

    suspend fun register(username: String, email: String, orgPassword: String): Resource<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, orgPassword).await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                val user = User(firebaseUser.uid, username, email)
                db.getReference("users").child(firebaseUser.uid).setValue(user).await()
                Resource.Success(user)
            } else {
                Resource.Error("Registration failed")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An unknown error occurred")
        }
    }

    fun logout() {
        auth.signOut()
    }
}
