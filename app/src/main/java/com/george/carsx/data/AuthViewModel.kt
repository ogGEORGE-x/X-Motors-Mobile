package com.george.carsx.data

import androidx.navigation.NavHostController
import android.content.Context
import android.widget.Toast
import com.george.carsx.models.User
import com.george.carsx.navigation.ROUTE_DASH
import com.george.carsx.navigation.ROUTE_LOGIN
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthViewModel (var navController: NavHostController, var context:Context){

    var mAuth: FirebaseAuth = FirebaseAuth.getInstance()

    fun signup(jina: String, email: String, password: String, confirmPassword: String) {
        if (jina.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        } else if (password != confirmPassword) {
            Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        } else if (password.length < 6) {
            Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return
        } else {
            mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userdata = User(jina, email, password, confirmPassword, mAuth.currentUser!!.uid)
                    val db = FirebaseFirestore.getInstance()
                    db.collection("Users").document(mAuth.currentUser!!.uid)
                        .set(userdata).addOnCompleteListener { dbTask ->
                        if (dbTask.isSuccessful) {
                            Toast.makeText(context, "Registered successfully", Toast.LENGTH_LONG).show()
                            navController.navigate(ROUTE_DASH)
                        } else {
                            Toast.makeText(context, "Failed to save user data: ${dbTask.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                } else {
                    Toast.makeText(context, "Registration failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    fun login(email: String, password: String) {
        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener {
            if(it.isSuccessful) {
                Toast.makeText(context,"Logged in successfully",
                    Toast.LENGTH_LONG).show()
                navController.navigate(ROUTE_DASH)
            }else{
                Toast.makeText(context,"${it.exception!!.message}",
                    Toast.LENGTH_LONG).show()
                navController.navigate(ROUTE_LOGIN)
            }

        }
    }
}
