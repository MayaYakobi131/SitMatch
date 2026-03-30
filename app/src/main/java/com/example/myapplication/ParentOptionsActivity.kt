package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ParentOptionsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_parent_options)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.parentOptionsRoot)) { v, insets ->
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

        findViewById<android.view.View>(R.id.btnFindBabysitter).setOnClickListener {
            startActivity(Intent(this, FindBabysitterActivity::class.java))
        }

        findViewById<android.view.View>(R.id.btnMap).setOnClickListener {
            startActivity(Intent(this, ParentMapActivity::class.java))
        }

        findViewById<android.view.View>(R.id.btnMyRequests).setOnClickListener {
            startActivity(Intent(this, MyRequestsActivity::class.java))
        }

        // Profile
        findViewById<android.view.View>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ParentEditProfileActivity::class.java))
        }
    }
}