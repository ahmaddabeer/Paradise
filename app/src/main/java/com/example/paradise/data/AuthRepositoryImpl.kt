package com.example.paradise.feature.auth.data

import com.example.paradise.feature.auth.domain.AuthRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
) : AuthRepository {

    override suspend fun login(email: String, password: String) = safeAuth {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    override suspend fun signUp(name: String, email: String, password: String) = safeAuth {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        result.user?.updateProfile(userProfileChangeRequest { displayName = name })?.await()
    }

    override suspend fun sendPasswordReset(email: String) = safeAuth {
        auth.sendPasswordResetEmail(email).await()
    }

    override fun logout() = auth.signOut()

    private suspend fun safeAuth(block: suspend () -> Unit): Result<Unit> =
        try {
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.toHinglish()))
        }

    private fun Exception.toHinglish(): String = when (this) {
        is FirebaseNetworkException -> "Internet nahi hai. Net chalu karke dobara try karo"
        is FirebaseTooManyRequestsException -> "Bahut baar try kiya, thodi der baad dobara karo"
        is FirebaseAuthWeakPasswordException -> "Password kamzor hai, kam se kam 6 akshar rakho"
        is FirebaseAuthUserCollisionException -> "Is email se account pehle se bana hua hai"
        is FirebaseAuthInvalidUserException -> "Is email ka account nahi mila"
        is FirebaseAuthInvalidCredentialsException -> "Email ya password galat hai"
        else -> "Kuch gadbad hui, dobara try karo"
    }
}