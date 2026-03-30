package com.example.myapplication

import android.location.Geocoder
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
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.absoluteValue
import kotlin.math.cos

class BabysitterEditProfileActivity : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    private lateinit var etCity: EditText
    private lateinit var etPrice: EditText
    private lateinit var etBio: EditText

    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_babysitter_edit_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.editProfileRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        etCity = findViewById(R.id.etCity)
        etPrice = findViewById(R.id.etPrice)
        etBio = findViewById(R.id.etBio)

        findViewById<View>(R.id.btnSave).setOnClickListener { saveProfile() }

        loadProfile()
    }

    private fun loadProfile() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                etCity.setText(doc.getString("city") ?: "")
                val price = (doc.getLong("price") ?: 0L).toInt()
                etPrice.setText(if (price > 0) price.toString() else "")
                etBio.setText(doc.getString("bio") ?: "")
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load profile: ${e.message ?: "Unknown"}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveProfile() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show()
            return
        }

        val city = etCity.text.toString().trim()
        val price = etPrice.text.toString().trim().toIntOrNull() ?: 0
        val bio = etBio.text.toString().trim()

        if (city.isBlank()) {
            Toast.makeText(this, "Please enter city", Toast.LENGTH_SHORT).show()
            return
        }
        if (price <= 0) {
            Toast.makeText(this, "Please enter price per hour", Toast.LENGTH_SHORT).show()
            return
        }
        if (bio.isBlank()) {
            Toast.makeText(this, "Please enter bio", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, "Saving... (finding location)", Toast.LENGTH_SHORT).show()

        val uid = user.uid

        executor.execute {
            val baseLatLng = geocodeCity(city)

            runOnUiThread {
                if (baseLatLng == null) {
                    Toast.makeText(
                        this,
                        "Couldn't find location for '$city'. Try a clearer city name (e.g. Tel Aviv / תל אביב)",
                        Toast.LENGTH_LONG
                    ).show()
                    return@runOnUiThread
                }

                val jittered = addDeterministicJitter(baseLatLng.first, baseLatLng.second, uid)

                val updates = hashMapOf<String, Any>(
                    "city" to city,
                    "price" to price,
                    "bio" to bio,
                    "lat" to jittered.first,
                    "lng" to jittered.second
                )

                db.collection("users").document(uid)
                    .update(updates)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Profile saved!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Failed to save: ${e.message ?: "Unknown"}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    private fun geocodeCity(city: String): Pair<Double, Double>? {
        return try {
            val geocoder = Geocoder(this, Locale.getDefault())
            @Suppress("DEPRECATION")
            val results = geocoder.getFromLocationName(city, 1)
            val addr = results?.firstOrNull() ?: return null
            Pair(addr.latitude, addr.longitude)
        } catch (_: Exception) {
            null
        }
    }

    private fun addDeterministicJitter(lat: Double, lng: Double, uid: String): Pair<Double, Double> {
        val h = uid.hashCode().absoluteValue

        val dxMeters = ((h % 501) - 250)
        val dyMeters = (((h / 503) % 501) - 250)

        val latOffset = dyMeters / 111320.0
        val lngOffset = dxMeters / (111320.0 * cos(Math.toRadians(lat)).coerceAtLeast(0.2))

        return Pair(lat + latOffset, lng + lngOffset)
    }
}