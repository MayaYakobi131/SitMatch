package com.example.myapplication

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

object RequestRepository {

    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    private fun safeId(raw: String): String = raw.replace("/", "_").trim()

    fun addRequest(
        babysitterUid: String,
        babysitterName: String,
        details: String,
        parentUid: String,
        parentName: String,
        parentEmail: String,
        kidsCount: Int,
        kidsAgesText: String,
        requestDate: String,
        fromHour: String,
        toHour: String,
        onResult: (success: Boolean, message: String) -> Unit
    ) {
        if (babysitterUid.isBlank()) {
            onResult(false, "Missing babysitter id")
            return
        }

        if (requestDate.isBlank() || fromHour.isBlank() || toHour.isBlank()) {
            onResult(false, "Missing request date or time")
            return
        }

        // ✅ Same parent + same babysitter + same exact schedule = duplicate
        val docId = "${safeId(babysitterUid)}__${safeId(parentUid)}__${safeId(requestDate)}__${safeId(fromHour)}__${safeId(toHour)}"
        val ref = db.collection("requests").document(docId)

        ref.get()
            .addOnSuccessListener { snap ->
                if (snap.exists()) {
                    onResult(false, "You already sent this exact request to this babysitter")
                    return@addOnSuccessListener
                }

                val data = hashMapOf(
                    "babysitterUid" to babysitterUid,
                    "babysitterName" to babysitterName,
                    "details" to details,
                    "status" to "Pending",
                    "parentUid" to parentUid,
                    "parentName" to parentName,
                    "parentEmail" to parentEmail,
                    "kidsCount" to kidsCount,
                    "kidsAgesText" to kidsAgesText,
                    "requestDate" to requestDate,
                    "fromHour" to fromHour,
                    "toHour" to toHour,
                    "createdAt" to System.currentTimeMillis()
                )

                ref.set(data)
                    .addOnSuccessListener { onResult(true, "Request sent successfully!") }
                    .addOnFailureListener { e ->
                        onResult(false, "Failed to send request: ${e.message ?: "Unknown"}")
                    }
            }
            .addOnFailureListener { e ->
                onResult(false, "Failed to check existing request: ${e.message ?: "Unknown"}")
            }
    }

    fun getRequestsForParent(
        parentUid: String,
        onResult: (List<Request>) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("requests")
            .whereEqualTo("parentUid", parentUid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { qs ->
                val list = qs.documents.map { doc ->
                    Request(
                        id = doc.id,
                        babysitterUid = doc.getString("babysitterUid") ?: "",
                        babysitterName = doc.getString("babysitterName") ?: "",
                        details = doc.getString("details") ?: "",
                        status = doc.getString("status") ?: "Pending",
                        parentUid = doc.getString("parentUid") ?: "",
                        parentName = doc.getString("parentName") ?: "",
                        parentEmail = doc.getString("parentEmail") ?: "",
                        kidsCount = (doc.getLong("kidsCount") ?: 0L).toInt(),
                        kidsAgesText = doc.getString("kidsAgesText") ?: "",
                        requestDate = doc.getString("requestDate") ?: "",
                        fromHour = doc.getString("fromHour") ?: "",
                        toHour = doc.getString("toHour") ?: "",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                }
                onResult(list)
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Failed to load requests")
            }
    }

    fun getRequestsForBabysitterUid(
        babysitterUid: String,
        onResult: (List<Request>) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("requests")
            .whereEqualTo("babysitterUid", babysitterUid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { qs ->
                val list = qs.documents.map { doc ->
                    Request(
                        id = doc.id,
                        babysitterUid = doc.getString("babysitterUid") ?: "",
                        babysitterName = doc.getString("babysitterName") ?: "",
                        details = doc.getString("details") ?: "",
                        status = doc.getString("status") ?: "Pending",
                        parentUid = doc.getString("parentUid") ?: "",
                        parentName = doc.getString("parentName") ?: "",
                        parentEmail = doc.getString("parentEmail") ?: "",
                        kidsCount = (doc.getLong("kidsCount") ?: 0L).toInt(),
                        kidsAgesText = doc.getString("kidsAgesText") ?: "",
                        requestDate = doc.getString("requestDate") ?: "",
                        fromHour = doc.getString("fromHour") ?: "",
                        toHour = doc.getString("toHour") ?: "",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                }
                onResult(list)
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Failed to load requests")
            }
    }

    fun updateStatus(
        requestId: String,
        newStatus: String,
        onResult: (success: Boolean, message: String) -> Unit
    ) {
        if (requestId.isBlank()) {
            onResult(false, "Missing request id")
            return
        }

        db.collection("requests")
            .document(requestId)
            .update("status", newStatus)
            .addOnSuccessListener { onResult(true, "Updated") }
            .addOnFailureListener { e ->
                onResult(false, e.message ?: "Failed to update")
            }
    }
}