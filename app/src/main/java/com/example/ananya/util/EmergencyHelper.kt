package com.example.ananya.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.LatLng
import org.json.JSONArray
import org.json.JSONObject

data class EmergencyContact(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val phone: String,
    val relation: String = ""
)

class EmergencyHelper(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var isAlarmPlaying = false

    fun sendEmergencySMS(
        phoneNumber: String,
        location: LatLng,
        customMessage: String = ""
    ): Boolean {
        if (ContextCompat.checkSelfPermission(
                context, Manifest.permission.SEND_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val locationLink = "https://maps.google.com/maps?q=${location.latitude},${location.longitude}"
        val message = if (customMessage.isNotEmpty()) {
            "$customMessage\n\nMy location: $locationLink"
        } else {
            "🚨 EMERGENCY! I need help!\n\nMy current location: $locationLink\n\nSent from WalkWMe Safety App"
        }

        return try {
            val smsManager = context.getSystemService(SmsManager::class.java)
            val parts = smsManager.divideMessage(message)
            smsManager.sendMultipartTextMessage(phoneNumber, null, parts, null, null)
            true
        } catch (e: Exception) {
            false
        }
    }

    /** Send SMS to ALL saved contacts at once */
    fun sendEmergencySMSToAll(
        location: LatLng,
        customMessage: String = ""
    ): Int {
        val contacts = getContacts(context)
        var sentCount = 0
        contacts.forEach { contact ->
            if (sendEmergencySMS(contact.phone, location, customMessage)) {
                sentCount++
            }
        }
        return sentCount
    }

    fun startAlarm() {
        if (isAlarmPlaying) return
        try {
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            mediaPlayer = MediaPlayer().apply {
                setDataSource(context, alarmUri)
                isLooping = true
                prepare()
                start()
            }
            isAlarmPlaying = true
        } catch (e: Exception) {
            // Fallback: no alarm sound available
        }
    }

    fun stopAlarm() {
        mediaPlayer?.apply {
            if (isPlaying) stop()
            release()
        }
        mediaPlayer = null
        isAlarmPlaying = false
    }

    fun isAlarmActive(): Boolean = isAlarmPlaying

    companion object {
        private const val PREFS_NAME = "emergency_prefs"
        private const val KEY_CONTACTS = "emergency_contacts"
        private const val KEY_CUSTOM_MESSAGE = "emergency_custom_message"

        fun isValidPhoneNumber(phone: String): Boolean {
            // Accepts +91XXXXXXXXXX, 0XXXXXXXXXX, or plain 10-digit numbers
            val cleaned = phone.trim().replace(" ", "").replace("-", "")
            return cleaned.matches(Regex("^[+]?[0-9]{7,15}$"))
        }

        fun addContact(context: Context, contact: EmergencyContact) {
            if (!isValidPhoneNumber(contact.phone)) return  // Silently ignore invalid numbers
            val contacts = getContacts(context).toMutableList()
            contacts.add(contact)
            saveContacts(context, contacts)
        }

        fun updateContact(context: Context, contact: EmergencyContact) {
            val contacts = getContacts(context).toMutableList()
            val index = contacts.indexOfFirst { it.id == contact.id }
            if (index != -1) {
                contacts[index] = contact
                saveContacts(context, contacts)
            }
        }

        fun deleteContact(context: Context, contactId: String) {
            val contacts = getContacts(context).toMutableList()
            contacts.removeAll { it.id == contactId }
            saveContacts(context, contacts)
        }

        fun getContacts(context: Context): List<EmergencyContact> {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val jsonStr = prefs.getString(KEY_CONTACTS, null) ?: return emptyList()

            return try {
                val jsonArray = JSONArray(jsonStr)
                (0 until jsonArray.length()).map { i ->
                    val obj = jsonArray.getJSONObject(i)
                    EmergencyContact(
                        id = obj.optString("id", System.currentTimeMillis().toString()),
                        name = obj.optString("name", ""),
                        phone = obj.optString("phone", ""),
                        relation = obj.optString("relation", "")
                    )
                }
            } catch (e: Exception) {
                emptyList()
            }
        }

        private fun saveContacts(context: Context, contacts: List<EmergencyContact>) {
            val jsonArray = JSONArray()
            contacts.forEach { contact ->
                val obj = JSONObject().apply {
                    put("id", contact.id)
                    put("name", contact.name)
                    put("phone", contact.phone)
                    put("relation", contact.relation)
                }
                jsonArray.put(obj)
            }
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putString(KEY_CONTACTS, jsonArray.toString())
                .apply()
        }

        fun saveCustomMessage(context: Context, message: String) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putString(KEY_CUSTOM_MESSAGE, message)
                .apply()
        }

        fun getCustomMessage(context: Context): String {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_CUSTOM_MESSAGE, "") ?: ""
        }
    }
}
