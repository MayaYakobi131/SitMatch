package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ROLE = "extra_role"
    }

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.registerRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val role = intent.getStringExtra(EXTRA_ROLE) ?: "PARENT"

        val tvSubtitle = findViewById<TextView>(R.id.tvSubtitle)
        tvSubtitle.text = if (role == "PARENT") "Register as Parent" else "Register as Babysitter"

        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        val btnCreate = findViewById<Button>(R.id.btnCreateAccount)

        findViewById<android.view.View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        btnCreate.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            when {
                name.isEmpty() -> toast("Please enter your name")
                email.isEmpty() || password.isEmpty() -> toast("Please enter email and password")
                !email.endsWith("@gmail.com") -> toast("Email must end with @gmail.com")
                password.length < 6 -> toast("Password must be at least 6 characters")
                else -> {
                    btnCreate.isEnabled = false
                    btnCreate.text = "Creating..."

                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnSuccessListener { result ->
                            val uid = result.user?.uid ?: ""

                            val userData = hashMapOf(
                                "uid" to uid,
                                "name" to name,
                                "email" to email,
                                "role" to role,
                                "createdAt" to System.currentTimeMillis()
                            )

                            db.collection("users")
                                .document(uid)
                                .set(userData)
                                .addOnSuccessListener {
                                    UserRepository.registerUser(name, email, password, role)

                                    SessionManager.login(email, role)

                                    val next = if (role == "PARENT") {
                                        Intent(this, ParentOptionsActivity::class.java)
                                    } else {
                                        Intent(this, BabysitterOptionsActivity::class.java)
                                    }

                                    startActivity(next)
                                    finish()
                                }
                                .addOnFailureListener { e ->
                                    btnCreate.isEnabled = true
                                    btnCreate.text = "Create Account"
                                    toast("Firestore error: ${e.message ?: "Unknown"}")
                                }
                        }
                        .addOnFailureListener { e ->
                            btnCreate.isEnabled = true
                            btnCreate.text = "Create Account"
                            toast(e.message ?: "Registration failed")
                        }
                }
            }
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}