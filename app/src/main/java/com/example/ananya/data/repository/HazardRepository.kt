package com.example.ananya.data.repository

import com.example.ananya.data.model.Hazard
import com.example.ananya.data.model.HazardType
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class HazardRepository {
    private val db = Firebase.firestore
    private val hazardsCollection = db.collection("hazards")

    fun observeHazards(): Flow<List<Hazard>> = callbackFlow {
        val listener = hazardsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val hazards = snapshot?.documents?.mapNotNull { doc ->
                try {
                    val typeStr = doc.getString("type") ?: "BROKEN_STREETLIGHT"
                    val hazardType = try {
                        HazardType.valueOf(typeStr)
                    } catch (e: Exception) {
                        // Map old string format to enum
                        when (typeStr) {
                            "Broken Light", "Broken Streetlight" -> HazardType.BROKEN_STREETLIGHT
                            "Aggressive Dog", "Aggressive Dogs" -> HazardType.AGGRESSIVE_DOGS
                            "No Sidewalk" -> HazardType.NO_SIDEWALK
                            "Unsafe Crowd" -> HazardType.UNSAFE_CROWD
                            "Dark Alley" -> HazardType.DARK_ALLEY
                            else -> HazardType.BROKEN_STREETLIGHT
                        }
                    }
                    @Suppress("UNCHECKED_CAST")
                    Hazard(
                        id = doc.id,
                        type = hazardType,
                        latitude = doc.getDouble("latitude") ?: 0.0,
                        longitude = doc.getDouble("longitude") ?: 0.0,
                        timestamp = doc.getLong("timestamp") ?: 0L,
                        reportedBy = doc.getString("reportedBy") ?: "",
                        upvotes = (doc.get("upvotes") as? List<String>) ?: emptyList(),
                        downvotes = (doc.get("downvotes") as? List<String>) ?: emptyList()
                    )
                } catch (e: Exception) {
                    null
                }
            } ?: emptyList()
            trySend(hazards)
        }
        awaitClose { listener.remove() }
    }

    fun reportHazard(
        type: HazardType,
        latitude: Double,
        longitude: Double,
        userId: String,
        onSuccess: () -> Unit,
        onFailure: () -> Unit
    ) {
        val data = hashMapOf(
            "type" to type.name,
            "latitude" to latitude,
            "longitude" to longitude,
            "timestamp" to System.currentTimeMillis(),
            "reportedBy" to userId,
            "upvotes" to listOf(userId),
            "downvotes" to emptyList<String>()
        )
        hazardsCollection.add(data)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure() }
    }

    fun upvoteHazard(hazardId: String, userId: String) {
        val docRef = hazardsCollection.document(hazardId)
        docRef.update("downvotes", FieldValue.arrayRemove(userId))
        docRef.update("upvotes", FieldValue.arrayUnion(userId))
    }

    fun downvoteHazard(hazardId: String, userId: String) {
        val docRef = hazardsCollection.document(hazardId)
        docRef.update("upvotes", FieldValue.arrayRemove(userId))
        docRef.update("downvotes", FieldValue.arrayUnion(userId))
    }
}
