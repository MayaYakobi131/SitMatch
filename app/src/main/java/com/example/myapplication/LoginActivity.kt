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

class LoginActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ROLE = "extra_role"
    }

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.loginRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val expectedRole = intent.getStringExtra(EXTRA_ROLE) ?: "PARENT"

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val subtitle = findViewById<TextView>(R.id.tvSubtitle)

        findViewById<android.view.View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        subtitle.text =
            if (expectedRole == "PARENT") "Login as Parent"
            else "Login as Babysitter"

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            when {
                email.isEmpty() || password.isEmpty() -> toast("Please enter email and password")
                !email.endsWith("@gmail.com") -> toast("Email must end with @gmail.com")
                else -> {
                    btnLogin.isEnabled = false
                    btnLogin.text = "Logging in..."

                    auth.signInWithEmailAndPassword(email, password)
                        .addOnSuccessListener { result ->
                            val uid = result.user?.uid
                            if (uid.isNullOrBlank()) {
                                btnLogin.isEnabled = true
                                btnLogin.text = "Login"
                                toast("Login error: missing user id")
                                return@addOnSuccessListener
                            }

                            db.collection("users").document(uid).get()
                                .addOnSuccessListener { doc ->
                                    if (!doc.exists()) {
                                        btnLogin.isEnabled = true
                                        btnLogin.text = "Login"
                                        toast("User profile not found in database. Please register again.")
                                        auth.signOut()
                                        return@addOnSuccessListener
                                    }

                                    val roleFromDb = doc.getString("role") ?: ""
                                    val nameFromDb = doc.getString("name") ?: ""
                                    val emailFromDb = doc.getString("email") ?: email

                                    if (roleFromDb.isBlank()) {
                                        btnLogin.isEnabled = true
                                        btnLogin.text = "Login"
                                        toast("Account role missing. Please register again.")
                                        auth.signOut()
                                        return@addOnSuccessListener
                                    }

                                    if (!roleFromDb.equals(expectedRole, ignoreCase = true)) {
                                        btnLogin.isEnabled = true
                                        btnLogin.text = "Login"
                                        toast("This account is not registered as $expectedRole")
                                        auth.signOut()
                                        return@addOnSuccessListener
                                    }

                                    UserRepository.registerUser(
                                        name = nameFromDb.ifBlank { "User" },
                                        email = emailFromDb,
                                        password = password,
                                        role = roleFromDb
                                    )

                                    SessionManager.login(emailFromDb, roleFromDb)
                                    openOptionsScreen(roleFromDb)
                                }
                                .addOnFailureListener { e ->
                                    btnLogin.isEnabled = true
                                    btnLogin.text = "Login"
                                    toast("Firestore error: ${e.message ?: "Unknown"}")
                                }
                        }
                        .addOnFailureListener { e ->
                            btnLogin.isEnabled = true
                            btnLogin.text = "Login"
                            toast(e.message ?: "Login failed")
                        }
                }
            }
        }

        btnRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            intent.putExtra(RegisterActivity.EXTRA_ROLE, expectedRole)
            startActivity(intent)
        }
    }

    private fun openOptionsScreen(role: String) {
        val intent = if (role.equals("PARENT", ignoreCase = true)) {
            Intent(this, ParentOptionsActivity::class.java)
        } else {
            Intent(this, BabysitterOptionsActivity::class.java)
        }

        startActivity(intent)
        finish()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}