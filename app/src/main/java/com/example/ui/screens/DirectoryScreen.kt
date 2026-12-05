package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.EmergencyDataCatalog
import com.example.data.FamilyContactEntity
import com.example.data.OfficialEmergencyService
import com.example.ui.ResguardaUiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.SectionHeaderCard
import com.example.ui.theme.LocalResguardaColors

@Composable
fun DirectoryScreen(
    uiState: ResguardaUiState,
    onDialPhone: (String) -> Unit,
    onSaveContact: (id: Int, name: String, relationship: String, phone: String, bloodType: String, allergies: String) -> Unit,
    onDeleteContact: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalResguardaColors.current
    var showContactModal by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<FamilyContactEntity?>(null) }
    var deletingContact by remember { mutableStateOf<FamilyContactEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeaderCard(
                title = "Emergencias República Dominicana",
                subtitle = "Toca cualquier tarjeta para marcar de inmediato",
                icon = Icons.Filled.PhoneInTalk,
                accentColor = semantic.emergencyRed
            )
        }

        items(EmergencyDataCatalog.officialServices, key = { it.id }) { service ->
            OfficialServiceCard(
                service = service,
                onDial = onDialPhone
            )
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            SectionHeaderCard(
                title = "Agenda Familiar y Datos Médicos",
                subtitle = "Teléfonos clave, tipo de sangre y alergias",
                icon = Icons.Filled.MedicalServices,
                accentColor = semantic.navyAccent,
                trailing = {
                    Button(
                        onClick = {
                            editingContact = null
                            showContactModal = true
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = semantic.navyAccent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("add_contact_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Agregar")
                    }
                }
            )
        }

        if (uiState.contacts.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContactPhone,
                            contentDescription = null,
                            tint = semantic.navyAccent,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Agenda familiar vacía",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Guarda los teléfonos de tus familiares, contacto fuera de la ciudad, tipo de sangre y alergias críticas para consultarlos sin conexión.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.contacts, key = { "contact_${it.id}" }) { contact ->
                FamilyMedicalContactCard(
                    contact = contact,
                    onCall = { onDialPhone(contact.phone) },
                    onEdit = {
                        editingContact = contact
                        showContactModal = true
                    },
                    onDelete = { deletingContact = contact }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showContactModal) {
        ContactEditorDialog(
            initial = editingContact,
            onDismiss = { showContactModal = false },
            onSave = { name, rel, phone, blood, allergies ->
                onSaveContact(editingContact?.id ?: 0, name, rel, phone, blood, allergies)
                showContactModal = false
            }
        )
    }

    deletingContact?.let { contact ->
        ConfirmActionDialog(
            title = "Eliminar contacto familiar",
            message = "¿Seguro que deseas eliminar a ${contact.name} de la agenda médica?",
            onConfirm = {
                onDeleteContact(contact.id)
                deletingContact = null
            },
            onDismiss = { deletingContact = null }
        )
    }
}

@Composable
private fun OfficialServiceCard(
    service: OfficialEmergencyService,
    onDial: (String) -> Unit
) {
    val semantic = LocalResguardaColors.current
    val highlightRed = service.isPrimary911 || service.id == "bomberos"

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (service.isPrimary911) {
                semantic.emergencyRedContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (service.isPrimary911) 2.dp else 1.dp,
            color = if (service.isPrimary911) semantic.emergencyRed else MaterialTheme.colorScheme.outline
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = if (highlightRed) semantic.emergencyRed else semantic.navyAccent,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = service.acronym,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = service.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = service.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = { onDial(service.primaryPhone) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (highlightRed) semantic.emergencyRed else semantic.navyAccent,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("call_service_${service.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = "Llamar a ${service.name}",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = service.displayPhone,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (service.secondaryPhone != null && service.secondaryDisplay != null) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { onDial(service.secondaryPhone) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Línea directa: ${service.secondaryDisplay}")
                }
            }
        }
    }
}

@Composable
private fun FamilyMedicalContactCard(
    contact: FamilyContactEntity,
    onCall: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val semantic = LocalResguardaColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(semantic.navyAccent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalHospital,
                        contentDescription = null,
                        tint = semantic.navyAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = contact.name,
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (contact.relationship.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = contact.relationship,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = contact.phone,
                        style = MaterialTheme.typography.bodyMedium,
                        color = semantic.navyAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Blood Type Badge
                Surface(
                    color = semantic.emergencyRedContainer,
                    border = BorderStroke(1.dp, semantic.emergencyRed.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bloodtype,
                            contentDescription = "Tipo de sangre",
                            tint = semantic.emergencyRed,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = contact.bloodType,
                            style = MaterialTheme.typography.labelLarge,
                            color = semantic.emergencyRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Alergias / Condiciones: ${contact.allergies.ifBlank { "Ninguna reportada" }}",
                style = MaterialTheme.typography.bodySmall,
                color = if (contact.allergies.isNotBlank()) {
                    semantic.alertOrange
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontWeight = if (contact.allergies.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onCall,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.safeGreen,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("call_contact_${contact.id}")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Llamar")
                }

                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_contact_${contact.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Editar ${contact.name}",
                            tint = semantic.navyAccent
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_contact_${contact.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Eliminar ${contact.name}",
                            tint = semantic.emergencyRed
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContactEditorDialog(
    initial: FamilyContactEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, relationship: String, phone: String, bloodType: String, allergies: String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(initial?.name.orEmpty()) }
    var relationship by rememberSaveable { mutableStateOf(initial?.relationship.orEmpty()) }
    var phone by rememberSaveable { mutableStateOf(initial?.phone.orEmpty()) }
    var bloodType by rememberSaveable { mutableStateOf(initial?.bloodType ?: "O+") }
    var allergies by rememberSaveable { mutableStateOf(initial?.allergies.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Nuevo Contacto Familiar" else "Editar Contacto",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMsg = null
                    },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contact_name_input")
                )
                OutlinedTextField(
                    value = relationship,
                    onValueChange = { relationship = it },
                    label = { Text("Vínculo (ej. Madre, Pediatra, Vecino)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        errorMsg = null
                    },
                    label = { Text("Teléfono (ej. 809-555-0199)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contact_phone_input")
                )
                Text(
                    text = "Tipo de sangre:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    EmergencyDataCatalog.bloodTypes.forEach { bt ->
                        FilterChip(
                            selected = bloodType == bt,
                            onClick = { bloodType = bt },
                            label = { Text(bt, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text("Alergias o condiciones médicas") },
                    placeholder = { Text("ej. Penicilina, asma, diabetes") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || phone.isBlank()) {
                        errorMsg = "Ingresa al menos el nombre y el teléfono."
                    } else {
                        onSave(name, relationship, phone, bloodType, allergies)
                    }
                },
                modifier = Modifier.testTag("save_contact_dialog_btn")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
