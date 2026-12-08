package com.linkobrickz.app.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val createdAt: Timestamp? = null
)

class UserRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun createProfile(uid: String, name: String, email: String) {
        val profile = UserProfile(uid, name, email, Timestamp.now())
        db.collection("users").document(uid).set(profile).await()
    }

    suspend fun getProfile(uid: String): UserProfile? =
        db.collection("users").document(uid).get().await().toObject(UserProfile::class.java)
}
