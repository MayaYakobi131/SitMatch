package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.FirebaseFirestore

class ParentMapActivity : AppCompatActivity(), OnMapReadyCallback {

    private val db by lazy { FirebaseFirestore.getInstance() }

    private var googleMap: GoogleMap? = null
    private var babysitters: List<Babysitter> = emptyList()


    private val defaultCenter = LatLng(32.0853, 34.7818)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_parent_map)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mapRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        map.uiSettings.isZoomControlsEnabled = true
        map.uiSettings.isMapToolbarEnabled = true

        map.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultCenter, 10f))

        map.setOnInfoWindowClickListener { marker ->
            val b = marker.tag as? Babysitter ?: return@setOnInfoWindowClickListener
            openProfile(b)
        }

        loadBabysittersAndDrawMarkers()
    }

    private fun loadBabysittersAndDrawMarkers() {
        db.collection("users")
            .whereEqualTo("role", "BABYSITTER")
            .get()
            .addOnSuccessListener { qs ->
                babysitters = qs.documents.map { doc ->
                    val uid = doc.id
                    val price = (doc.getLong("price") ?: 0L).toInt()

                    Babysitter(
                        uid = uid,
                        name = doc.getString("name") ?: "",
                        city = doc.getString("city") ?: "",
                        pricePerHour = price,
                        bio = doc.getString("bio") ?: "",
                        lat = doc.getDouble("lat") ?: 0.0,
                        lng = doc.getDouble("lng") ?: 0.0
                    )
                }

                drawMarkers()
                if (babysitters.isEmpty()) {
                    Toast.makeText(this, "No babysitters found yet", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load babysitters: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun drawMarkers() {
        val map = googleMap ?: return
        map.clear()

        val boundsBuilder = LatLngBounds.Builder()
        var markersCount = 0

        babysitters.forEach { b ->
            if (b.lat == 0.0 && b.lng == 0.0) return@forEach

            val latLng = LatLng(b.lat, b.lng)

            val priceText = if (b.pricePerHour > 0) "₪${b.pricePerHour}/hour" else "Price not set"
            val snippet = "${b.city} • $priceText\nTap to view profile"

            val marker = map.addMarker(
                MarkerOptions()
                    .position(latLng)
                    .title(b.name.ifBlank { "Babysitter" })
                    .snippet(snippet)
            )

            marker?.tag = b

            boundsBuilder.include(latLng)
            markersCount++
        }

        if (markersCount == 0) {
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(defaultCenter, 10f))
            Toast.makeText(this, "No babysitters with location yet. Ask babysitters to save profile.", Toast.LENGTH_LONG).show()
            return
        }

        val bounds = boundsBuilder.build()
        val padding = 120
        map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
    }

    private fun openProfile(b: Babysitter) {
        val intent = Intent(this, BabysitterProfileActivity::class.java)
        intent.putExtra("uid", b.uid)
        intent.putExtra("name", b.name)
        intent.putExtra("city", b.city)
        intent.putExtra("price", b.pricePerHour)
        intent.putExtra("bio", b.bio)
        startActivity(intent)
    }
}