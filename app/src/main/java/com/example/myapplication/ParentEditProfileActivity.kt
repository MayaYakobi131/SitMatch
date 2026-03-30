package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class ParentEditProfileActivity : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    private lateinit var etKidsCount: EditText
    private lateinit var etKidsAges: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_parent_edit_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.parentEditRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        etKidsCount = findViewById(R.id.etKidsCount)
        etKidsAges = findViewById(R.id.etKidsAges)

        findViewById<View>(R.id.btnSave).setOnClickListener { save() }

        load()
    }

    private fun load() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                val kidsCount = (doc.getLong("kidsCount") ?: 0L).toInt()
                val kidsAgesText = doc.getString("kidsAgesText") ?: ""

                etKidsCount.setText(if (kidsCount > 0) kidsCount.toString() else "")
                etKidsAges.setText(kidsAgesText)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load profile: ${e.message ?: "Unknown"}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun save() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show()
            return
        }

        val kidsCount = etKidsCount.text.toString().trim().toIntOrNull() ?: 0
        val kidsAgesText = etKidsAges.text.toString().trim()

        if (kidsCount <= 0) {
            Toast.makeText(this, "Please enter number of kids", Toast.LENGTH_SHORT).show()
            return
        }

        if (kidsAgesText.isBlank()) {
            Toast.makeText(this, "Please enter ages (example: 2,5,8)", Toast.LENGTH_SHORT).show()
            return
        }

        val updates = hashMapOf<String, Any>(
            "kidsCount" to kidsCount,
            "kidsAgesText" to kidsAgesText
        )

        db.collection("users").document(user.uid)
            .set(updates, SetOptions.merge())
            .addOnSuccessListener {
                Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to save: ${e.message ?: "Unknown"}", Toast.LENGTH_SHORT).show()
            }
    }
}