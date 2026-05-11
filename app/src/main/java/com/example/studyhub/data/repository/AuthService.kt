package com.example.studyhub.data.repository

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth

interface AuthService {
    val currentUserEmail: String?
    fun signIn(email: String, password: String, onComplete: (Boolean, String?) -> Unit)
    fun signUp(email: String, password: String, onComplete: (Boolean, String?) -> Unit)
    fun signOut()
}

class FirebaseAuthServiceImpl : AuthService {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override val currentUserEmail: String?
        get() = auth.currentUser?.email

    override fun signIn(email: String, password: String, onComplete: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onComplete(true, null)
                } else {
                    onComplete(false, task.exception?.message)
                }
            }
    }

    override fun signUp(email: String, password: String, onComplete: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onComplete(true, null)
                } else {
                    onComplete(false, task.exception?.message)
                }
            }
    }

    override fun signOut() {
        auth.signOut()
    }
}
