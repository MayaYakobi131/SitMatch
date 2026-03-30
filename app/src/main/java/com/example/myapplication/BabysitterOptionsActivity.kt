package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class BabysitterOptionsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_babysitter_options)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.babysitterOptionsRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<android.view.View>(R.id.btnLogout).setOnClickListener {
            SessionManager.logout()
            val i = Intent(this, MainActivity::class.java)
            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(i)
        }

        findViewById<android.view.View>(R.id.btnJobRequests).setOnClickListener {
            startActivity(Intent(this, BabysitterRequestsActivity::class.java))
        }

        findViewById<android.view.View>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, BabysitterEditProfileActivity::class.java))
        }
    }
}