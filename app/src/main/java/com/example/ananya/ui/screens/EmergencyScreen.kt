package com.example.ananya.ui.screens

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ananya.ui.components.EmergencyButton
import com.example.ananya.ui.theme.*
import com.example.ananya.util.EmergencyContact
import com.example.ananya.util.EmergencyHelper
import com.example.ananya.viewmodel.MapViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyScreen(mapViewModel: MapViewModel) {
    val context = LocalContext.current
    val currentLocation by mapViewModel.currentLocation.collectAsState()

    var isEmergencyActive by remember { mutableStateOf(false) }
    var contacts by remember { mutableStateOf(EmergencyHelper.getContacts(context)) }
    var customMessage by remember { mutableStateOf(EmergencyHelper.getCustomMessage(context)) }

    // Add/Edit dialog state
    var showContactDialog by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<EmergencyContact?>(null) }
    var dialogName by remember { mutableStateOf("") }
    var dialogPhone by remember { mutableStateOf("") }
    var dialogRelation by remember { mutableStateOf("") }

    // Delete confirmation
    var contactToDelete by remember { mutableStateOf<EmergencyContact?>(null) }

    val emergencyHelper = remember { EmergencyHelper(context) }

    // No voice alert initialization needed    // SMS permission
    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && contacts.isNotEmpty()) {
            val sentCount = emergencyHelper.sendEmergencySMSToAll(currentLocation, customMessage)
            Toast.makeText(context, "Emergency SMS sent to $sentCount contacts! 🚨", Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title
        Text(
            text = "Emergency SOS",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Tap the button to alert all emergency contacts",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Emergency status banner
        if (isEmergencyActive) {
            Card(
                colors = CardDefaults.cardColors(containerColor = EmergencyRed.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Warning,
                        contentDescription = null,
                        tint = EmergencyRed,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "EMERGENCY ACTIVE",
                            fontWeight = FontWeight.Bold,
                            color = EmergencyRed,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Alarm playing • SMS sent to ${contacts.size} contact(s)",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // SOS Button
        EmergencyButton(
            isActive = isEmergencyActive,
            onClick = {
                if (isEmergencyActive) {
                    emergencyHelper.stopAlarm()
                    isEmergencyActive = false
                    Toast.makeText(context, "Emergency stopped", Toast.LENGTH_SHORT).show()
                } else {
                    if (contacts.isEmpty()) {
                        Toast.makeText(
                            context,
                            "Please add at least one emergency contact first!",
                            Toast.LENGTH_LONG
                        ).show()
                        return@EmergencyButton
                    }

                    isEmergencyActive = true
                    emergencyHelper.startAlarm()

                    try {
                        val sentCount = emergencyHelper.sendEmergencySMSToAll(currentLocation, customMessage)
                        if (sentCount > 0) {
                            Toast.makeText(context, "🚨 Emergency SMS sent to $sentCount contact(s)!", Toast.LENGTH_LONG).show()
                        } else {
                            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                        }
                    } catch (e: Exception) {
                        smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(36.dp))

        // ═══════════════ CONTACTS LIST ═══════════════
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.ContactPhone, contentDescription = null,
                            tint = NeonGreen, modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Emergency Contacts",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "${contacts.size} contact(s) saved",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Add button
                    FilledIconButton(
                        onClick = {
                            editingContact = null
                            dialogName = ""
                            dialogPhone = ""
                            dialogRelation = ""
                            showContactDialog = true
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = NeonGreen.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Filled.PersonAdd,
                            contentDescription = "Add Contact",
                            tint = NeonGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Contact list
                if (contacts.isEmpty()) {
                    // Empty state
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Filled.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No emergency contacts yet",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Tap + to add someone",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                } else {
                    contacts.forEachIndexed { index, contact ->
                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                        ContactItem(
                            contact = contact,
                            onEdit = {
                                editingContact = contact
                                dialogName = contact.name
                                dialogPhone = contact.phone
                                dialogRelation = contact.relation
                                showContactDialog = true
                            },
                            onDelete = { contactToDelete = contact }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ═══════════════ CUSTOM MESSAGE ═══════════════
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Message, contentDescription = null,
                        tint = SafeYellow, modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SOS Message",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = customMessage,
                    onValueChange = { customMessage = it },
                    label = { Text("Custom emergency message") },
                    placeholder = { Text("Help! I'm in danger...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        EmergencyHelper.saveCustomMessage(context, customMessage)
                        Toast.makeText(context, "Message saved ✓", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SafeYellow)
                ) {
                    Text("Save Message", color = DarkBackground, fontWeight = FontWeight.Bold)
                }
            }
        }


        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "SOS sends your location to all contacts via SMS",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }

    // ═══════════════ ADD/EDIT CONTACT DIALOG ═══════════════
    if (showContactDialog) {
        val isEditing = editingContact != null
        AlertDialog(
            onDismissRequest = { showContactDialog = false },
            title = {
                Text(
                    text = if (isEditing) "Edit Contact" else "Add Contact",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = dialogName,
                        onValueChange = { dialogName = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Person, contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )
                    OutlinedTextField(
                        value = dialogPhone,
                        onValueChange = { dialogPhone = it },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Phone, contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )
                    OutlinedTextField(
                        value = dialogRelation,
                        onValueChange = { dialogRelation = it },
                        label = { Text("Relation (optional)") },
                        placeholder = { Text("e.g. Mom, Friend, Roommate") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Group, contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (dialogName.isBlank() || dialogPhone.isBlank()) {
                            Toast.makeText(context, "Name and phone are required", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (!EmergencyHelper.isValidPhoneNumber(dialogPhone)) {
                            Toast.makeText(context, "Enter a valid phone number (7–15 digits)", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (isEditing) {
                            val updated = editingContact!!.copy(
                                name = dialogName.trim(),
                                phone = dialogPhone.trim(),
                                relation = dialogRelation.trim()
                            )
                            EmergencyHelper.updateContact(context, updated)
                            Toast.makeText(context, "Contact updated ✓", Toast.LENGTH_SHORT).show()
                        } else {
                            val newContact = EmergencyContact(
                                name = dialogName.trim(),
                                phone = dialogPhone.trim(),
                                relation = dialogRelation.trim()
                            )
                            EmergencyHelper.addContact(context, newContact)
                            Toast.makeText(context, "Contact added ✓", Toast.LENGTH_SHORT).show()
                        }
                        contacts = EmergencyHelper.getContacts(context)
                        showContactDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        if (isEditing) "Update" else "Add",
                        color = DarkBackground,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showContactDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ═══════════════ DELETE CONFIRMATION ═══════════════
    contactToDelete?.let { contact ->
        AlertDialog(
            onDismissRequest = { contactToDelete = null },
            title = { Text("Delete Contact?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Remove ${contact.name} from your emergency contacts? They will no longer be notified when you press SOS.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        EmergencyHelper.deleteContact(context, contact.id)
                        contacts = EmergencyHelper.getContacts(context)
                        contactToDelete = null
                        Toast.makeText(context, "${contact.name} removed", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { contactToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ContactItem(
    contact: EmergencyContact,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = NeonGreen.copy(alpha = 0.12f),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = contact.name.firstOrNull()?.uppercase() ?: "?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = NeonGreen
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Info
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = contact.name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = contact.phone,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (contact.relation.isNotEmpty()) {
                    Text(
                        text = " • ${contact.relation}",
                        fontSize = 12.sp,
                        color = NeonGreen.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // Edit
        IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
            Icon(
                Icons.Filled.Edit,
                contentDescription = "Edit",
                tint = NeonBlue,
                modifier = Modifier.size(18.dp)
            )
        }

        // Delete
        IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
            Icon(
                Icons.Filled.Delete,
                contentDescription = "Delete",
                tint = NeonRed.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
