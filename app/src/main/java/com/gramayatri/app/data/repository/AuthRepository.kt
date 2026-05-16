package com.gramayatri.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.FirebaseDatabase
import com.gramayatri.app.data.models.UserProfile
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val database: FirebaseDatabase
) {
    val currentUser: FirebaseUser? get() = auth.currentUser

    val authState: Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> = runCatching {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        result.user ?: throw Exception("Authentication failed")
    }

    suspend fun registerWithEmail(
        email: String,
        password: String,
        name: String,
        phone: String,
        village: String
    ): Result<FirebaseUser> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val user = result.user ?: throw Exception("Registration failed")
        val profile = UserProfile(
            userId = user.uid,
            name = name,
            email = email,
            phone = phone,
            village = village
        )
        database.getReference("users/${user.uid}").setValue(profile).await()
        user
    }

    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = auth.signInWithCredential(credential).await()
        val user = result.user ?: throw Exception("Google Sign-In failed")
        // Create profile if new user
        if (result.additionalUserInfo?.isNewUser == true) {
            val profile = UserProfile(
                userId = user.uid,
                name = user.displayName ?: "",
                email = user.email ?: "",
                photoUrl = user.photoUrl?.toString() ?: ""
            )
            database.getReference("users/${user.uid}").setValue(profile).await()
        }
        user
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email).await()
    }

    fun signOut() = auth.signOut()

    suspend fun getUserProfile(userId: String): Result<UserProfile> = runCatching {
        val snapshot = database.getReference("users/$userId").get().await()
        snapshot.getValue(UserProfile::class.java) ?: throw Exception("Profile not found")
    }

    suspend fun updateUserProfile(profile: UserProfile): Result<Unit> = runCatching {
        database.getReference("users/${profile.userId}").setValue(profile).await()
    }

    suspend fun incrementContribution(userId: String): Result<Unit> = runCatching {
        val ref = database.getReference("users/$userId")
        val snapshot = ref.get().await()
        val profile = snapshot.getValue(UserProfile::class.java) ?: return@runCatching
        ref.child("contributionCount").setValue(profile.contributionCount + 1).await()
        // Update badge based on contribution
        val newBadge = when {
            profile.contributionCount >= 100 -> "Champion"
            profile.contributionCount >= 50  -> "Trusted"
            profile.contributionCount >= 10  -> "Contributor"
            else -> "Newcomer"
        }
        ref.child("badge").setValue(newBadge).await()
    }
}
