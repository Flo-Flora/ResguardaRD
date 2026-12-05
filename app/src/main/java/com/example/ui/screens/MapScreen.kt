package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.EditLocationAlt
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FloorplanLayout
import com.example.data.MapMarkerEntity
import com.example.data.MapMarkerType
import com.example.ui.ResguardaUiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.SectionHeaderCard
import com.example.ui.theme.LocalResguardaColors
import kotlin.math.hypot
import kotlin.math.roundToInt

private data class PendingMarkerDraft(
    val existingId: Int = 0,
    val type: MapMarkerType,
    val xFraction: Float,
    val yFraction: Float,
    val label: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MapScreen(
    uiState: ResguardaUiState,
    onSelectMarkerTool: (MapMarkerType) -> Unit,
    onSelectLayout: (FloorplanLayout) -> Unit,
    onSaveMarker: (id: Int, type: MapMarkerType, x: Float, y: Float, label: String, layout: FloorplanLayout) -> Unit,
    onDeleteMarker: (Int) -> Unit,
    onClearMarkers: () -> Unit,
    onSaveMeetingPoints: (String, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalResguardaColors.current

    var primaryAddress by rememberSaveable { mutableStateOf(uiState.meetingPoints.primaryAddress) }
    var primaryNotes by rememberSaveable { mutableStateOf(uiState.meetingPoints.primaryNotes) }
    var secondaryAddress by rememberSaveable { mutableStateOf(uiState.meetingPoints.secondaryAddress) }
    var secondaryNotes by rememberSaveable { mutableStateOf(uiState.meetingPoints.secondaryNotes) }

    LaunchedEffect(uiState.meetingPoints) {
        if (primaryAddress.isEmpty() && uiState.meetingPoints.primaryAddress.isNotEmpty()) {
            primaryAddress = uiState.meetingPoints.primaryAddress
        }
        if (primaryNotes.isEmpty() && uiState.meetingPoints.primaryNotes.isNotEmpty()) {
            primaryNotes = uiState.meetingPoints.primaryNotes
        }
        if (secondaryAddress.isEmpty() && uiState.meetingPoints.secondaryAddress.isNotEmpty()) {
            secondaryAddress = uiState.meetingPoints.secondaryAddress
        }
        if (secondaryNotes.isEmpty() && uiState.meetingPoints.secondaryNotes.isNotEmpty()) {
            secondaryNotes = uiState.meetingPoints.secondaryNotes
        }
    }

    var pendingDraft by remember { mutableStateOf<PendingMarkerDraft?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeaderCard(
            title = "Croquis del Hogar",
            subtitle = "Toca el plano para colocar o editar marcadores",
            icon = Icons.Filled.Map,
            accentColor = semantic.navyAccent,
            trailing = {
                if (uiState.activeMarkers.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { showClearConfirm = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("clear_markers_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = "Limpiar marcadores",
                            tint = semantic.emergencyRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Limpiar", color = semantic.emergencyRed)
                    }
                }
            }
        )

        // Floorplan layout switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FloorplanLayout.entries.forEach { layout ->
                val selected = uiState.activeLayout == layout
                FilterChip(
                    selected = selected,
                    onClick = { onSelectLayout(layout) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(layout.title) },
                    modifier = Modifier.testTag("layout_${layout.name.lowercase()}")
                )
            }
        }

        // Marker Tool Selector
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MapMarkerType.entries.forEach { tool ->
                val selected = uiState.selectedMarkerTool == tool
                val color = markerColor(tool)
                Surface(
                    color = if (selected) color else MaterialTheme.colorScheme.surface,
                    contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) color else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectMarkerTool(tool) }
                        .testTag("marker_tool_${tool.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = markerIcon(tool),
                            contentDescription = null,
                            tint = if (selected) Color.White else color,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tool.shortTitle,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Interactive Blueprint Canvas
        HomeFloorplanCanvas(
            layout = uiState.activeLayout,
            markers = uiState.activeMarkers,
            selectedTool = uiState.selectedMarkerTool,
            onTapEmpty = { xFrac, yFrac ->
                pendingDraft = PendingMarkerDraft(
                    existingId = 0,
                    type = uiState.selectedMarkerTool,
                    xFraction = xFrac,
                    yFraction = yFrac,
                    label = uiState.selectedMarkerTool.shortTitle
                )
            },
            onTapMarker = { marker ->
                val type = runCatching { MapMarkerType.valueOf(marker.markerType) }
                    .getOrDefault(MapMarkerType.SAFE_ZONE)
                pendingDraft = PendingMarkerDraft(
                    existingId = marker.id,
                    type = type,
                    xFraction = marker.xFraction,
                    yFraction = marker.yFraction,
                    label = marker.label
                )
            }
        )

        // Placed markers quick list
        if (uiState.activeMarkers.isNotEmpty()) {
            Text(
                text = "Marcadores en este plano (${uiState.activeMarkers.size}) — toca para editar o quitar:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.activeMarkers.forEach { marker ->
                    val type = runCatching { MapMarkerType.valueOf(marker.markerType) }
                        .getOrDefault(MapMarkerType.SAFE_ZONE)
                    val color = markerColor(type)
                    Surface(
                        color = color.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                pendingDraft = PendingMarkerDraft(
                                    existingId = marker.id,
                                    type = type,
                                    xFraction = marker.xFraction,
                                    yFraction = marker.yFraction,
                                    label = marker.label
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = markerIcon(type),
                                contentDescription = null,
                                tint = color,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = marker.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Editable Meeting Point Addresses
        SectionHeaderCard(
            title = "Puntos de Encuentro",
            subtitle = "Direcciones exactas acordadas por la familia",
            icon = Icons.Filled.LocationOn,
            accentColor = semantic.emergencyRed
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "1. Punto de Encuentro Primario (Cercano al hogar)",
                    style = MaterialTheme.typography.titleSmall,
                    color = semantic.alertOrange
                )
                OutlinedTextField(
                    value = primaryAddress,
                    onValueChange = { primaryAddress = it },
                    label = { Text("Dirección o referencia (ej. Frente al parqueo, esquina Calle 4)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("primary_meeting_address_input")
                )
                OutlinedTextField(
                    value = primaryNotes,
                    onValueChange = { primaryNotes = it },
                    label = { Text("Referencia de seguridad (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "2. Punto de Encuentro Secundario (Fuera de la cuadra)",
                    style = MaterialTheme.typography.titleSmall,
                    color = semantic.navyAccent
                )
                OutlinedTextField(
                    value = secondaryAddress,
                    onValueChange = { secondaryAddress = it },
                    label = { Text("Dirección alterna (ej. Casa de Tía Ana / Parque del sector)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("secondary_meeting_address_input")
                )
                OutlinedTextField(
                    value = secondaryNotes,
                    onValueChange = { secondaryNotes = it },
                    label = { Text("Teléfono o nota del punto alterno (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onSaveMeetingPoints(
                            primaryAddress,
                            primaryNotes,
                            secondaryAddress,
                            secondaryNotes
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.navyAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_meeting_points_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardar Puntos de Encuentro")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    pendingDraft?.let { draft ->
        MarkerEditorDialog(
            draft = draft,
            onDismiss = { pendingDraft = null },
            onSave = { updatedType, updatedLabel ->
                onSaveMarker(
                    draft.existingId,
                    updatedType,
                    draft.xFraction,
                    draft.yFraction,
                    updatedLabel,
                    uiState.activeLayout
                )
                pendingDraft = null
            },
            onDelete = if (draft.existingId != 0) {
                {
                    onDeleteMarker(draft.existingId)
                    pendingDraft = null
                }
            } else null
        )
    }

    if (showClearConfirm) {
        ConfirmActionDialog(
            title = "Limpiar marcadores del croquis",
            message = "¿Deseas quitar todos los marcadores de ${uiState.activeLayout.title}?",
            confirmText = "Limpiar todo",
            onConfirm = {
                onClearMarkers()
                showClearConfirm = false
            },
            onDismiss = { showClearConfirm = false }
        )
    }
}

@Composable
private fun HomeFloorplanCanvas(
    layout: FloorplanLayout,
    markers: List<MapMarkerEntity>,
    selectedTool: MapMarkerType,
    onTapEmpty: (xFraction: Float, yFraction: Float) -> Unit,
    onTapMarker: (MapMarkerEntity) -> Unit
) {
    val semantic = LocalResguardaColors.current
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val currentMarkers by rememberUpdatedState(markers)
    val currentOnTapEmpty by rememberUpdatedState(onTapEmpty)
    val currentOnTapMarker by rememberUpdatedState(onTapMarker)

    Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, semantic.navyAccent.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = semantic.blueprintBg),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(semantic.navyHeader)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Plano: ${layout.title}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
                Text(
                    text = "Toca para colocar: ${selectedTool.shortTitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.48f)
                    .testTag("interactive_floorplan_canvas")
            ) {
                val widthPx = with(density) { maxWidth.toPx() }
                val heightPx = with(density) { maxHeight.toPx() }
                val hitThresholdPx = with(density) { 26.dp.toPx() }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(widthPx, heightPx) {
                            detectTapGestures { offset ->
                                val hitMarker = currentMarkers.minByOrNull { m ->
                                    val mx = m.xFraction * widthPx
                                    val my = m.yFraction * heightPx
                                    hypot(offset.x - mx, offset.y - my)
                                }?.let { closest ->
                                    val mx = closest.xFraction * widthPx
                                    val my = closest.yFraction * heightPx
                                    if (hypot(offset.x - mx, offset.y - my) <= hitThresholdPx) {
                                        closest
                                    } else null
                                }

                                if (hitMarker != null) {
                                    currentOnTapMarker(hitMarker)
                                } else if (widthPx > 0f && heightPx > 0f) {
                                    currentOnTapEmpty(
                                        (offset.x / widthPx).coerceIn(0.05f, 0.95f),
                                        (offset.y / heightPx).coerceIn(0.05f, 0.95f)
                                    )
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height

                    // Blueprint grid
                    val step = w / 16f
                    var gx = step
                    while (gx < w) {
                        drawLine(semantic.blueprintGrid, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                        gx += step
                    }
                    var gy = step
                    while (gy < h) {
                        drawLine(semantic.blueprintGrid, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                        gy += step
                    }

                    // Exterior yard / street zone on the right
                    val houseRight = w * 0.69f
                    val houseLeft = w * 0.05f
                    val houseTop = h * 0.08f
                    val houseBottom = h * 0.92f
                    val houseW = houseRight - houseLeft
                    val houseH = houseBottom - houseTop

                    // Exterior safe patio/street box
                    drawRect(
                        color = semantic.safeGreen.copy(alpha = 0.12f),
                        topLeft = Offset(w * 0.73f, h * 0.08f),
                        size = Size(w * 0.23f, h * 0.84f)
                    )
                    drawRect(
                        color = semantic.safeGreen,
                        topLeft = Offset(w * 0.73f, h * 0.08f),
                        size = Size(w * 0.23f, h * 0.84f),
                        style = Stroke(
                            width = 3f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                        )
                    )

                    // House outer walls
                    drawRect(
                        color = Color.White.copy(alpha = 0.65f),
                        topLeft = Offset(houseLeft, houseTop),
                        size = Size(houseW, houseH)
                    )
                    drawRect(
                        color = semantic.blueprintWall,
                        topLeft = Offset(houseLeft, houseTop),
                        size = Size(houseW, houseH),
                        style = Stroke(width = 6f)
                    )

                    val labelStyle = TextStyle(
                        color = semantic.blueprintWall,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (layout == FloorplanLayout.CASA_UN_NIVEL) {
                        val midX = houseLeft + houseW * 0.52f
                        val midY = houseTop + houseH * 0.50f
                        drawLine(semantic.blueprintWall, Offset(midX, houseTop), Offset(midX, houseBottom), strokeWidth = 4f)
                        drawLine(semantic.blueprintWall, Offset(houseLeft, midY), Offset(houseRight, midY), strokeWidth = 4f)

                        // Door opening gap highlight toward patio
                        drawLine(
                            color = semantic.alertOrange,
                            start = Offset(houseRight, houseTop + houseH * 0.38f),
                            end = Offset(houseRight, houseTop + houseH * 0.54f),
                            strokeWidth = 7f
                        )

                        drawRoomLabel(textMeasurer, "Sala / Comedor", Offset(houseLeft + houseW * 0.08f, houseTop + houseH * 0.18f), labelStyle)
                        drawRoomLabel(textMeasurer, "Cocina / Gas", Offset(midX + houseW * 0.07f, houseTop + houseH * 0.18f), labelStyle)
                        drawRoomLabel(textMeasurer, "Habitación 1", Offset(houseLeft + houseW * 0.08f, midY + houseH * 0.18f), labelStyle)
                        drawRoomLabel(textMeasurer, "Hab. 2 / Baño", Offset(midX + houseW * 0.07f, midY + houseH * 0.18f), labelStyle)
                        drawRoomLabel(textMeasurer, "Salida", Offset(houseRight - 36f, houseTop + houseH * 0.42f), labelStyle.copy(color = semantic.alertOrange))
                        drawRoomLabel(textMeasurer, "Patio /\nCalle", Offset(w * 0.77f, h * 0.42f), labelStyle.copy(color = semantic.safeGreen))
                    } else {
                        val splitX = houseLeft + houseW * 0.55f
                        val splitY = houseTop + houseH * 0.52f
                        drawLine(semantic.blueprintWall, Offset(splitX, houseTop), Offset(splitX, houseBottom), strokeWidth = 4f)
                        drawLine(semantic.blueprintWall, Offset(houseLeft, splitY), Offset(splitX, splitY), strokeWidth = 4f)
                        drawLine(semantic.blueprintWall, Offset(splitX, houseTop + houseH * 0.62f), Offset(houseRight, houseTop + houseH * 0.62f), strokeWidth = 4f)

                        drawLine(
                            color = semantic.alertOrange,
                            start = Offset(houseRight, houseTop + houseH * 0.72f),
                            end = Offset(houseRight, houseTop + houseH * 0.88f),
                            strokeWidth = 7f
                        )

                        drawRoomLabel(textMeasurer, "Sala / Balcón", Offset(houseLeft + houseW * 0.07f, houseTop + houseH * 0.18f), labelStyle)
                        drawRoomLabel(textMeasurer, "Cocina", Offset(houseLeft + houseW * 0.12f, splitY + houseH * 0.18f), labelStyle)
                        drawRoomLabel(textMeasurer, "Habitaciones", Offset(splitX + houseW * 0.06f, houseTop + houseH * 0.25f), labelStyle)
                        drawRoomLabel(textMeasurer, "Escaleras", Offset(splitX + houseW * 0.07f, houseTop + houseH * 0.74f), labelStyle.copy(color = semantic.alertOrange))
                        drawRoomLabel(textMeasurer, "Área\nAbierta", Offset(w * 0.77f, h * 0.42f), labelStyle.copy(color = semantic.safeGreen))
                    }
                }

                // Render interactive marker pins on top
                markers.forEach { marker ->
                    val type = runCatching { MapMarkerType.valueOf(marker.markerType) }
                        .getOrDefault(MapMarkerType.SAFE_ZONE)
                    val color = markerColor(type)
                    val pinRadiusPx = with(density) { 17.dp.toPx() }
                    val xPx = (marker.xFraction * widthPx - pinRadiusPx).roundToInt()
                    val yPx = (marker.yFraction * heightPx - pinRadiusPx).roundToInt()

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .offset { IntOffset(xPx, yPx) }
                            .clickable { onTapMarker(marker) }
                            .testTag("placed_marker_${marker.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = markerIcon(type),
                                contentDescription = marker.label,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Surface(
                            color = Color.Black.copy(alpha = 0.76f),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = marker.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRoomLabel(
    textMeasurer: TextMeasurer,
    text: String,
    topLeft: Offset,
    style: TextStyle
) {
    val result = textMeasurer.measure(text = text, style = style)
    drawText(textLayoutResult = result, topLeft = topLeft)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MarkerEditorDialog(
    draft: PendingMarkerDraft,
    onDismiss: () -> Unit,
    onSave: (MapMarkerType, String) -> Unit,
    onDelete: (() -> Unit)?
) {
    var selectedType by remember { mutableStateOf(draft.type) }
    var label by rememberSaveable { mutableStateOf(draft.label) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.EditLocationAlt,
                contentDescription = null,
                tint = markerColor(selectedType)
            )
        },
        title = {
            Text(
                text = if (draft.existingId == 0) "Colocar Marcador" else "Editar Marcador",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Tipo de marcador:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MapMarkerType.entries.forEach { t ->
                        FilterChip(
                            selected = selectedType == t,
                            onClick = {
                                if (label == selectedType.shortTitle || label.isBlank()) {
                                    label = t.shortTitle
                                }
                                selectedType = t
                            },
                            label = { Text(t.shortTitle, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Etiqueta en el croquis") },
                    placeholder = { Text(selectedType.defaultNote) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("marker_label_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedType, label) },
                modifier = Modifier.testTag("confirm_marker_button")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.testTag("delete_marker_button")
                    ) {
                        Text("Quitar")
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancelar") }
            }
        }
    )
}

@Composable
private fun markerColor(type: MapMarkerType): Color {
    val semantic = LocalResguardaColors.current
    return when (type) {
        MapMarkerType.SAFE_ZONE -> semantic.safeGreen
        MapMarkerType.UTILITY_SHUTOFF -> semantic.alertOrange
        MapMarkerType.EVACUATION_ROUTE -> semantic.navyAccent
        MapMarkerType.MEETING_POINT -> semantic.emergencyRed
    }
}

private fun markerIcon(type: MapMarkerType): ImageVector {
    return when (type) {
        MapMarkerType.SAFE_ZONE -> Icons.Filled.Shield
        MapMarkerType.UTILITY_SHUTOFF -> Icons.Filled.Bolt
        MapMarkerType.EVACUATION_ROUTE -> Icons.AutoMirrored.Filled.DirectionsRun
        MapMarkerType.MEETING_POINT -> Icons.Filled.Flag
    }
}
