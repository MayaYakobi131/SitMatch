package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class FindBabysitterActivity : AppCompatActivity() {

    private val db by lazy { FirebaseFirestore.getInstance() }

    private lateinit var spCity: Spinner
    private lateinit var etMaxPrice: EditText
    private lateinit var adapter: BabysitterAdapter

    private var allBabysitters: List<Babysitter> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_find_babysitter)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.findRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<android.view.View>(R.id.btnBack).setOnClickListener { finish() }

        spCity = findViewById(R.id.spCity)
        etMaxPrice = findViewById(R.id.etMaxPrice)

        setCitySpinner(listOf("All"))

        val rv = findViewById<RecyclerView>(R.id.rvBabysitters)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = BabysitterAdapter(emptyList()) { babysitter ->
            val intent = Intent(this, BabysitterProfileActivity::class.java)
            intent.putExtra("uid", babysitter.uid)
            intent.putExtra("name", babysitter.name)
            intent.putExtra("city", babysitter.city)
            intent.putExtra("price", babysitter.pricePerHour)
            intent.putExtra("bio", babysitter.bio)
            startActivity(intent)
        }
        rv.adapter = adapter

        findViewById<android.view.View>(R.id.btnApply).setOnClickListener { applyFilters() }

        loadBabysitters()
    }

    private fun loadBabysitters() {
        db.collection("users")
            .whereEqualTo("role", "BABYSITTER")
            .get()
            .addOnSuccessListener { qs ->
                allBabysitters = qs.documents.map { doc ->
                    val uid = doc.id
                    val price = (doc.getLong("price") ?: 0L).toInt()

                    Babysitter(
                        uid = uid,
                        name = doc.getString("name") ?: "",
                        city = doc.getString("city") ?: "",
                        pricePerHour = price,
                        bio = doc.getString("bio") ?: ""
                    )
                }

                adapter.update(allBabysitters)
                updateCitySpinnerFromBabysitters(allBabysitters)

                if (allBabysitters.isEmpty()) {
                    Toast.makeText(this, "No babysitters found yet", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load babysitters: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateCitySpinnerFromBabysitters(list: List<Babysitter>) {
        val cities = list
            .map { it.city.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase(Locale.getDefault()) }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it })

        val finalList = mutableListOf("All")
        finalList.addAll(cities)

        val prevSelected = spCity.selectedItem?.toString()

        setCitySpinner(finalList)

        if (!prevSelected.isNullOrBlank()) {
            val idx = finalList.indexOfFirst { it.equals(prevSelected, ignoreCase = true) }
            if (idx >= 0) spCity.setSelection(idx)
        }
    }

    private fun setCitySpinner(items: List<String>) {
        spCity.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            items
        )
    }

    private fun applyFilters() {
        val selectedCity = spCity.selectedItem?.toString() ?: "All"
        val maxPrice = etMaxPrice.text.toString().trim().toIntOrNull()

        val filtered = allBabysitters.filter { b ->
            val cityOk = (selectedCity == "All" || b.city.equals(selectedCity, ignoreCase = true))
            val priceOk = (maxPrice == null || b.pricePerHour == 0 || b.pricePerHour <= maxPrice)
            cityOk && priceOk
        }

        adapter.update(filtered)
    }
}