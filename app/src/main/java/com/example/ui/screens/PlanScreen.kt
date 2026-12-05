package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.EmergencyDataCatalog
import com.example.data.FamilyRoleEntity
import com.example.data.HazardType
import com.example.data.KitItemEntity
import com.example.data.ProtocolPhase
import com.example.ui.ResguardaUiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.SectionHeaderCard
import com.example.ui.theme.LocalResguardaColors
import kotlin.math.roundToInt

@Composable
fun PlanScreen(
    uiState: ResguardaUiState,
    onSelectHazard: (HazardType) -> Unit,
    onSelectPhase: (ProtocolPhase) -> Unit,
    onSaveRole: (id: Int, memberName: String, roleTitle: String, details: String) -> Unit,
    onDeleteRole: (Int) -> Unit,
    onToggleKitItem: (id: Int, checked: Boolean) -> Unit,
    onAddKitItem: (name: String, category: String) -> Unit,
    onDeleteKitItem: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalResguardaColors.current
    val protocols = remember(uiState.selectedHazard, uiState.selectedPhase) {
        EmergencyDataCatalog.getProtocols(uiState.selectedHazard, uiState.selectedPhase)
    }

    var showRoleModal by remember { mutableStateOf(false) }
    var editingRole by remember { mutableStateOf<FamilyRoleEntity?>(null) }
    var deletingRole by remember { mutableStateOf<FamilyRoleEntity?>(null) }

    var showAddKitModal by remember { mutableStateOf(false) }
    var deletingKitItem by remember { mutableStateOf<KitItemEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Protocols Header & Hazard Selector
        item {
            SectionHeaderCard(
                title = "Protocolos de Acción",
                subtitle = "Guía rápida diferenciada para Sismos e Incendios",
                icon = Icons.Filled.Shield,
                accentColor = semantic.navyAccent
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HazardSelectorCard(
                    title = "Sismos",
                    subtitle = "Terremotos y réplicas",
                    icon = Icons.Filled.Vibration,
                    selected = uiState.selectedHazard == HazardType.SISMOS,
                    accentColor = semantic.navyAccent,
                    onClick = { onSelectHazard(HazardType.SISMOS) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hazard_sismos_btn")
                )
                HazardSelectorCard(
                    title = "Incendios",
                    subtitle = "Fuego y fugas de gas",
                    icon = Icons.Filled.LocalFireDepartment,
                    selected = uiState.selectedHazard == HazardType.INCENDIOS,
                    accentColor = semantic.emergencyRed,
                    onClick = { onSelectHazard(HazardType.INCENDIOS) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hazard_incendios_btn")
                )
            }
        }

        item {
            val activeAccent = if (uiState.selectedHazard == HazardType.SISMOS) {
                semantic.navyAccent
            } else {
                semantic.emergencyRed
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProtocolPhase.entries.forEach { phase ->
                    val selected = uiState.selectedPhase == phase
                    Surface(
                        color = if (selected) activeAccent else MaterialTheme.colorScheme.surface,
                        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectPhase(phase) }
                            .testTag("phase_${phase.name.lowercase()}_btn")
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = phase.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        items(protocols, key = { "${uiState.selectedHazard}_${uiState.selectedPhase}_${it.number}" }) { step ->
            val hazardAccent = if (uiState.selectedHazard == HazardType.SISMOS) {
                semantic.navyAccent
            } else {
                semantic.emergencyRed
            }
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (step.isCritical) {
                        semantic.alertOrangeContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(
                    width = if (step.isCritical) 1.5.dp else 1.dp,
                    color = if (step.isCritical) semantic.alertOrange else MaterialTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (step.isCritical) semantic.alertOrange else hazardAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = step.number.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (step.isCritical) {
                                Surface(
                                    color = semantic.emergencyRed,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "PRIORIDAD",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = step.instruction,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 2. Family Roles Section
        item {
            Spacer(modifier = Modifier.height(6.dp))
            SectionHeaderCard(
                title = "Roles Familiares",
                subtitle = "Asigna quién cierra gas/breakers, toma mochila o asiste",
                icon = Icons.Filled.Groups,
                accentColor = semantic.alertOrange,
                trailing = {
                    Button(
                        onClick = {
                            editingRole = null
                            showRoleModal = true
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = semantic.navyAccent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("add_role_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Asignar")
                    }
                }
            )
        }

        if (uiState.roles.isEmpty()) {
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
                            imageVector = Icons.Filled.Groups,
                            contentDescription = null,
                            tint = semantic.alertOrange,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Aún no has asignado roles familiares",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Define en calma quién baja los breakers, cierra el cilindro de gas, toma la mochila 72h y asiste a niños o adultos mayores.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.roles, key = { "role_${it.id}" }) { role ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(semantic.alertOrangeContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = role.memberName.take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                color = semantic.alertOrange,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = role.memberName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = role.roleTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = semantic.navyAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (role.details.isNotBlank()) {
                                Text(
                                    text = role.details,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                editingRole = role
                                showRoleModal = true
                            },
                            modifier = Modifier.testTag("edit_role_${role.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Editar rol de ${role.memberName}",
                                tint = semantic.navyAccent
                            )
                        }
                        IconButton(
                            onClick = { deletingRole = role },
                            modifier = Modifier.testTag("delete_role_${role.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Eliminar rol de ${role.memberName}",
                                tint = semantic.emergencyRed
                            )
                        }
                    }
                }
            }
        }

        // 3. 72-Hour Emergency Backpack Checklist
        item {
            Spacer(modifier = Modifier.height(6.dp))
            SectionHeaderCard(
                title = "Mochila de Emergencia 72h",
                subtitle = "Kit básico de supervivencia familiar",
                icon = Icons.Filled.Backpack,
                accentColor = semantic.safeGreen,
                trailing = {
                    Button(
                        onClick = { showAddKitModal = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = semantic.alertOrange,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("add_kit_item_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Artículo")
                    }
                }
            )
        }

        item {
            val animatedProgress by animateFloatAsState(
                targetValue = uiState.kitProgress,
                animationSpec = spring(),
                label = "kitProgress"
            )
            val isComplete = uiState.kitTotalCount > 0 && uiState.kitCheckedCount == uiState.kitTotalCount
            val barColor by animateColorAsState(
                targetValue = if (isComplete) semantic.safeGreen else semantic.alertOrange,
                label = "kitColor"
            )
            val percent = (uiState.kitProgress * 100f).roundToInt()

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isComplete) {
                        semantic.safeGreenContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    if (isComplete) semantic.safeGreen else MaterialTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isComplete) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = semantic.safeGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = if (isComplete) "¡Mochila 72h lista!" else "Progreso de preparación",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = "${uiState.kitCheckedCount}/${uiState.kitTotalCount} ($percent%)",
                            style = MaterialTheme.typography.titleMedium,
                            color = barColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        color = barColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )
                }
            }
        }

        items(uiState.kitItems, key = { "kit_${it.id}" }) { item ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (item.isChecked) {
                        semantic.safeGreenContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    if (item.isChecked) semantic.safeGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleKitItem(item.id, !item.isChecked) }
                    .testTag("kit_item_${item.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.isChecked,
                        onCheckedChange = { onToggleKitItem(item.id, it) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = semantic.safeGreen,
                            uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = if (item.isChecked) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        Text(
                            text = item.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.navyAccent
                        )
                    }
                    IconButton(
                        onClick = { deletingKitItem = item },
                        modifier = Modifier.testTag("delete_kit_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Quitar ${item.name}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showRoleModal) {
        RoleEditorDialog(
            initial = editingRole,
            onDismiss = { showRoleModal = false },
            onSave = { member, title, details ->
                onSaveRole(editingRole?.id ?: 0, member, title, details)
                showRoleModal = false
            }
        )
    }

    deletingRole?.let { role ->
        ConfirmActionDialog(
            title = "Eliminar rol familiar",
            message = "¿Deseas quitar a ${role.memberName} (${role.roleTitle}) del plan familiar?",
            onConfirm = {
                onDeleteRole(role.id)
                deletingRole = null
            },
            onDismiss = { deletingRole = null }
        )
    }

    if (showAddKitModal) {
        AddKitItemDialog(
            onDismiss = { showAddKitModal = false },
            onAdd = { name, category ->
                onAddKitItem(name, category)
                showAddKitModal = false
            }
        )
    }

    deletingKitItem?.let { item ->
        ConfirmActionDialog(
            title = "Quitar artículo de la mochila",
            message = "¿Seguro que deseas eliminar \"${item.name}\" de la lista?",
            onConfirm = {
                onDeleteKitItem(item.id)
                deletingKitItem = null
            },
            onDismiss = { deletingKitItem = null }
        )
    }
}

@Composable
private fun HazardSelectorCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) accentColor else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(14.dp),
        border = if (selected) null else BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = if (selected) 4.dp else 0.dp,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else accentColor,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoleEditorDialog(
    initial: FamilyRoleEntity?,
    onDismiss: () -> Unit,
    onSave: (memberName: String, roleTitle: String, details: String) -> Unit
) {
    var memberName by rememberSaveable { mutableStateOf(initial?.memberName.orEmpty()) }
    var roleTitle by rememberSaveable { mutableStateOf(initial?.roleTitle.orEmpty()) }
    var details by rememberSaveable { mutableStateOf(initial?.details.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Asignar Rol Familiar" else "Editar Rol Familiar",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = memberName,
                    onValueChange = {
                        memberName = it
                        errorMsg = null
                    },
                    label = { Text("Integrante (ej. Carlos, Mamá)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("role_member_input")
                )
                OutlinedTextField(
                    value = roleTitle,
                    onValueChange = {
                        roleTitle = it
                        errorMsg = null
                    },
                    label = { Text("Responsabilidad principal") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("role_title_input")
                )
                Text(
                    text = "Sugerencias rápidas:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    EmergencyDataCatalog.roleSuggestions.forEach { suggestion ->
                        FilterChip(
                            selected = roleTitle == suggestion,
                            onClick = {
                                roleTitle = suggestion
                                errorMsg = null
                            },
                            label = {
                                Text(suggestion, style = MaterialTheme.typography.labelSmall)
                            },
                            colors = FilterChipDefaults.filterChipColors()
                        )
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Nota o ubicación (opcional)") },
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
                    if (memberName.isBlank() || roleTitle.isBlank()) {
                        errorMsg = "Ingresa el nombre del integrante y su responsabilidad."
                    } else {
                        onSave(memberName, roleTitle, details)
                    }
                },
                modifier = Modifier.testTag("save_role_dialog_btn")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun AddKitItemDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, category: String) -> Unit
) {
    val categories = listOf("Salud", "Hidratación y Alimentos", "Herramientas", "Documentos", "Bebés / Mascotas", "Personalizado")
    var itemName by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("Personalizado") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Agregar a Mochila 72h", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = itemName,
                    onValueChange = {
                        itemName = it
                        errorMsg = null
                    },
                    label = { Text("Artículo (ej. Pañales, Llave extra)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kit_item_name_input")
                )
                Text(
                    text = "Categoría:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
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
                    if (itemName.isBlank()) {
                        errorMsg = "Escribe el nombre del artículo."
                    } else {
                        onAdd(itemName, selectedCategory)
                    }
                },
                modifier = Modifier.testTag("save_kit_dialog_btn")
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
