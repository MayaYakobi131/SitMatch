package com.example.myapplication

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import java.util.Locale

class BabysitterProfileActivity : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_babysitter_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profileRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<android.view.View>(R.id.btnBack).setOnClickListener { finish() }

        val babysitterUid = intent.getStringExtra("uid") ?: ""
        val babysitterName = intent.getStringExtra("name") ?: ""
        val city = intent.getStringExtra("city") ?: ""
        val price = intent.getIntExtra("price", 0)
        val bio = intent.getStringExtra("bio") ?: ""

        findViewById<TextView>(R.id.tvName).text = babysitterName
        findViewById<TextView>(R.id.tvCity).text = city
        findViewById<TextView>(R.id.tvPrice).text = "₪ $price / hour"
        findViewById<TextView>(R.id.tvBio).text = bio

        findViewById<android.view.View>(R.id.btnSendRequest).setOnClickListener {
            if (babysitterUid.isBlank()) {
                Toast.makeText(this, "Missing babysitter id (uid)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            openDateAndTimePickers(
                onDone = { requestDate, fromHour, toHour ->
                    sendRequest(
                        babysitterUid = babysitterUid,
                        babysitterName = babysitterName,
                        city = city,
                        price = price,
                        requestDate = requestDate,
                        fromHour = fromHour,
                        toHour = toHour
                    )
                }
            )
        }
    }

    private fun openDateAndTimePickers(
        onDone: (requestDate: String, fromHour: String, toHour: String) -> Unit
    ) {
        val cal = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val requestDate = String.format(
                    Locale.getDefault(),
                    "%02d/%02d/%04d",
                    dayOfMonth,
                    month + 1,
                    year
                )

                TimePickerDialog(
                    this,
                    { _, startHour, startMinute ->
                        val fromHour = String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            startHour,
                            startMinute
                        )

                        TimePickerDialog(
                            this,
                            { _, endHour, endMinute ->
                                val toHour = String.format(
                                    Locale.getDefault(),
                                    "%02d:%02d",
                                    endHour,
                                    endMinute
                                )

                                val startTotal = startHour * 60 + startMinute
                                val endTotal = endHour * 60 + endMinute

                                if (endTotal <= startTotal) {
                                    Toast.makeText(
                                        this,
                                        "End time must be later than start time",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@TimePickerDialog
                                }

                                onDone(requestDate, fromHour, toHour)
                            },
                            cal.get(Calendar.HOUR_OF_DAY),
                            cal.get(Calendar.MINUTE),
                            true
                        ).show()
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    true
                ).show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun sendRequest(
        babysitterUid: String,
        babysitterName: String,
        city: String,
        price: Int,
        requestDate: String,
        fromHour: String,
        toHour: String
    ) {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show()
            return
        }

        val parentUid = user.uid
        val parentEmail = user.email ?: ""

        db.collection("users").document(parentUid).get()
            .addOnSuccessListener { doc ->
                val parentName = doc.getString("name") ?: "Parent"
                val kidsCount = (doc.getLong("kidsCount") ?: 0L).toInt()
                val kidsAgesText = doc.getString("kidsAgesText") ?: ""

                val details = "$city • ₪$price / hour"

                RequestRepository.addRequest(
                    babysitterUid = babysitterUid,
                    babysitterName = babysitterName,
                    details = details,
                    parentUid = parentUid,
                    parentName = parentName,
                    parentEmail = parentEmail,
                    kidsCount = kidsCount,
                    kidsAgesText = kidsAgesText,
                    requestDate = requestDate,
                    fromHour = fromHour,
                    toHour = toHour
                ) { success, message ->
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                    if (success) finish()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load user: ${e.message ?: "Unknown"}", Toast.LENGTH_SHORT).show()
            }
    }
}