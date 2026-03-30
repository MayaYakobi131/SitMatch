package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

class MyRequestsActivity : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }

    private lateinit var adapter: RequestsAdapter
    private lateinit var tvEmpty: TextView
    private lateinit var rv: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_my_requests)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.requestsRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        tvEmpty = findViewById(R.id.tvEmpty)
        rv = findViewById(R.id.rvRequests)

        rv.layoutManager = LinearLayoutManager(this)
        adapter = RequestsAdapter(emptyList(), mode = RequestsAdapter.Mode.PARENT)
        rv.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show()
            tvEmpty.visibility = View.VISIBLE
            rv.visibility = View.GONE
            return
        }

        RequestRepository.getRequestsForParent(
            parentUid = user.uid,
            onResult = { list ->
                adapter.update(list)
                val empty = list.isEmpty()
                tvEmpty.visibility = if (empty) View.VISIBLE else View.GONE
                rv.visibility = if (empty) View.GONE else View.VISIBLE
            },
            onError = { msg ->
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                tvEmpty.visibility = View.VISIBLE
                rv.visibility = View.GONE
            }
        )
    }
}