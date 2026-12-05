package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FamilyContactEntity
import com.example.data.FamilyRoleEntity
import com.example.data.FloorplanLayout
import com.example.data.HazardType
import com.example.data.KitItemEntity
import com.example.data.MapMarkerEntity
import com.example.data.MapMarkerType
import com.example.data.MeetingPointsEntity
import com.example.data.ProtocolPhase
import com.example.data.ResguardaDatabase
import com.example.data.ResguardaRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ToastTone {
    INFO,
    SUCCESS,
    WARNING,
    ERROR
}

data class ToastMessage(
    val id: Long = System.currentTimeMillis(),
    val text: String,
    val tone: ToastTone = ToastTone.INFO
)

data class ResguardaUiState(
    val selectedHazard: HazardType = HazardType.SISMOS,
    val selectedPhase: ProtocolPhase = ProtocolPhase.DURANTE,
    val selectedMarkerTool: MapMarkerType = MapMarkerType.SAFE_ZONE,
    val roles: List<FamilyRoleEntity> = emptyList(),
    val kitItems: List<KitItemEntity> = emptyList(),
    val mapMarkers: List<MapMarkerEntity> = emptyList(),
    val meetingPoints: MeetingPointsEntity = MeetingPointsEntity(),
    val contacts: List<FamilyContactEntity> = emptyList(),
    val toast: ToastMessage? = null
) {
    val activeLayout: FloorplanLayout
        get() = runCatching {
            FloorplanLayout.valueOf(meetingPoints.selectedLayout)
        }.getOrDefault(FloorplanLayout.CASA_UN_NIVEL)

    val activeMarkers: List<MapMarkerEntity>
        get() = mapMarkers.filter { it.layoutType == activeLayout.name }

    val kitCheckedCount: Int
        get() = kitItems.count { it.isChecked }

    val kitTotalCount: Int
        get() = kitItems.size

    val kitProgress: Float
        get() = if (kitItems.isEmpty()) 0f else kitCheckedCount.toFloat() / kitItems.size.toFloat()
}

class ResguardaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ResguardaRepository(
        ResguardaDatabase.getInstance(application).resguardaDao()
    )

    private val selectedHazard = MutableStateFlow(HazardType.SISMOS)
    private val selectedPhase = MutableStateFlow(ProtocolPhase.DURANTE)
    private val selectedMarkerTool = MutableStateFlow(MapMarkerType.SAFE_ZONE)
    private val toastState = MutableStateFlow<ToastMessage?>(null)

    private val selectionFlow = combine(
        selectedHazard,
        selectedPhase,
        selectedMarkerTool,
        toastState
    ) { hazard, phase, tool, toast ->
        SelectionState(hazard, phase, tool, toast)
    }

    private val dataFlow = combine(
        repository.roles,
        repository.kitItems,
        repository.mapMarkers,
        repository.meetingPoints,
        repository.contacts
    ) { roles, kit, markers, meeting, contacts ->
        DataSnapshot(roles, kit, markers, meeting, contacts)
    }

    val uiState: StateFlow<ResguardaUiState> = combine(selectionFlow, dataFlow) { sel, data ->
        ResguardaUiState(
            selectedHazard = sel.hazard,
            selectedPhase = sel.phase,
            selectedMarkerTool = sel.tool,
            roles = data.roles,
            kitItems = data.kit,
            mapMarkers = data.markers,
            meetingPoints = data.meeting,
            contacts = data.contacts,
            toast = sel.toast
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ResguardaUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectHazard(hazard: HazardType) {
        selectedHazard.value = hazard
    }

    fun selectPhase(phase: ProtocolPhase) {
        selectedPhase.value = phase
    }

    fun selectMarkerTool(tool: MapMarkerType) {
        selectedMarkerTool.value = tool
    }

    fun showToast(text: String, tone: ToastTone = ToastTone.INFO) {
        val msg = ToastMessage(text = text, tone = tone)
        toastState.value = msg
        viewModelScope.launch {
            delay(3200)
            if (toastState.value?.id == msg.id) {
                toastState.value = null
            }
        }
    }

    fun dismissToast() {
        toastState.value = null
    }

    // Roles
    fun saveRole(id: Int, memberName: String, roleTitle: String, details: String) {
        viewModelScope.launch {
            repository.saveRole(
                FamilyRoleEntity(
                    id = id,
                    memberName = memberName.trim(),
                    roleTitle = roleTitle.trim(),
                    details = details.trim()
                )
            )
            showToast(
                if (id == 0) "Rol familiar agregado" else "Rol familiar actualizado",
                ToastTone.SUCCESS
            )
        }
    }

    fun deleteRole(id: Int) {
        viewModelScope.launch {
            repository.deleteRole(id)
            showToast("Rol eliminado del plan", ToastTone.INFO)
        }
    }

    // Kit 72h
    fun toggleKitItem(id: Int, checked: Boolean) {
        viewModelScope.launch {
            repository.toggleKitItem(id, checked)
        }
    }

    fun addCustomKitItem(name: String, category: String) {
        viewModelScope.launch {
            repository.addCustomKitItem(name, category)
            showToast("Artículo agregado a la mochila 72h", ToastTone.SUCCESS)
        }
    }

    fun deleteKitItem(id: Int) {
        viewModelScope.launch {
            repository.deleteKitItem(id)
            showToast("Artículo quitado de la lista", ToastTone.INFO)
        }
    }

    // Map Markers & Meeting Points
    fun placeOrUpdateMarker(
        id: Int,
        type: MapMarkerType,
        xFraction: Float,
        yFraction: Float,
        label: String,
        layout: FloorplanLayout
    ) {
        viewModelScope.launch {
            repository.saveMapMarker(
                MapMarkerEntity(
                    id = id,
                    markerType = type.name,
                    xFraction = xFraction.coerceIn(0.05f, 0.95f),
                    yFraction = yFraction.coerceIn(0.05f, 0.95f),
                    label = label.trim().ifEmpty { type.shortTitle },
                    layoutType = layout.name
                )
            )
            showToast(
                if (id == 0) "Marcador '${type.shortTitle}' colocado" else "Marcador actualizado",
                ToastTone.SUCCESS
            )
        }
    }

    fun deleteMarker(id: Int) {
        viewModelScope.launch {
            repository.deleteMapMarker(id)
            showToast("Marcador eliminado del croquis", ToastTone.INFO)
        }
    }

    fun clearMarkersForActiveLayout() {
        viewModelScope.launch {
            repository.clearMarkersForLayout(uiState.value.activeLayout)
            showToast("Marcadores del plano limpiados", ToastTone.WARNING)
        }
    }

    fun selectFloorplanLayout(layout: FloorplanLayout) {
        viewModelScope.launch {
            repository.updateSelectedLayout(layout)
            showToast("Plano cambiado a ${layout.title}", ToastTone.INFO)
        }
    }

    fun saveMeetingPoints(
        primaryAddress: String,
        primaryNotes: String,
        secondaryAddress: String,
        secondaryNotes: String
    ) {
        viewModelScope.launch {
            repository.saveMeetingPoints(
                primaryAddress = primaryAddress,
                primaryNotes = primaryNotes,
                secondaryAddress = secondaryAddress,
                secondaryNotes = secondaryNotes,
                selectedLayout = uiState.value.activeLayout
            )
            showToast("Puntos de encuentro guardados", ToastTone.SUCCESS)
        }
    }

    // Family Contacts & Medical Info
    fun saveContact(
        id: Int,
        name: String,
        relationship: String,
        phone: String,
        bloodType: String,
        allergies: String
    ) {
        viewModelScope.launch {
            repository.saveContact(
                FamilyContactEntity(
                    id = id,
                    name = name.trim(),
                    relationship = relationship.trim(),
                    phone = phone.trim(),
                    bloodType = bloodType,
                    allergies = allergies.trim()
                )
            )
            showToast(
                if (id == 0) "Contacto familiar guardado" else "Contacto actualizado",
                ToastTone.SUCCESS
            )
        }
    }

    fun deleteContact(id: Int) {
        viewModelScope.launch {
            repository.deleteContact(id)
            showToast("Contacto eliminado de la agenda", ToastTone.INFO)
        }
    }

    private data class SelectionState(
        val hazard: HazardType,
        val phase: ProtocolPhase,
        val tool: MapMarkerType,
        val toast: ToastMessage?
    )

    private data class DataSnapshot(
        val roles: List<FamilyRoleEntity>,
        val kit: List<KitItemEntity>,
        val markers: List<MapMarkerEntity>,
        val meeting: MeetingPointsEntity,
        val contacts: List<FamilyContactEntity>
    )
}
