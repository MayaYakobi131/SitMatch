package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

class BabysitterRequestsActivity : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }

    private lateinit var tvEmpty: View
    private lateinit var rv: RecyclerView
    private lateinit var adapter: RequestsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_babysitter_requests)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.babysitterRequestsRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        tvEmpty = findViewById(R.id.tvEmpty)
        rv = findViewById(R.id.rvBabysitterRequests)

        rv.layoutManager = LinearLayoutManager(this)

        adapter = RequestsAdapter(
            emptyList(),
            mode = RequestsAdapter.Mode.BABYSITTER,
            onApprove = { req ->
                RequestRepository.updateStatus(req.id, "Accepted") { _, msg ->
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                    refresh()
                }
            },
            onDecline = { req ->
                RequestRepository.updateStatus(req.id, "Declined") { _, msg ->
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                    refresh()
                }
            }
        )

        rv.adapter = adapter
        refresh()
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show()
            goToMainClearingHistory()
            return
        }

        RequestRepository.getRequestsForBabysitterUid(
            babysitterUid = user.uid,
            onResult = { incoming ->
                adapter.update(incoming)
                if (incoming.isEmpty()) {
                    tvEmpty.visibility = View.VISIBLE
                    rv.visibility = View.GONE
                } else {
                    tvEmpty.visibility = View.GONE
                    rv.visibility = View.VISIBLE
                }
            },
            onError = { err ->
                Toast.makeText(this, err, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun goToMainClearingHistory() {
        SessionManager.logout()
        val i = Intent(this, MainActivity::class.java)
        i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(i)
        finish()
    }
}