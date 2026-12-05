package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ResguardaRepository(private val dao: ResguardaDao) {

    val roles: Flow<List<FamilyRoleEntity>> = dao.observeRoles()
    val kitItems: Flow<List<KitItemEntity>> = dao.observeKitItems()
    val mapMarkers: Flow<List<MapMarkerEntity>> = dao.observeMapMarkers()
    val meetingPoints: Flow<MeetingPointsEntity> = dao.observeMeetingPoints().map {
        it ?: MeetingPointsEntity()
    }
    val contacts: Flow<List<FamilyContactEntity>> = dao.observeContacts()

    suspend fun ensureSeeded() {
        if (dao.getKitItemCount() == 0) {
            val defaults = EmergencyDataCatalog.defaultKitItems.map {
                KitItemEntity(
                    name = it.name,
                    category = it.category,
                    isChecked = false,
                    isCustom = false
                )
            }
            dao.insertKitItems(defaults)
        }
        if (dao.getMeetingPointsOnce() == null) {
            dao.upsertMeetingPoints(MeetingPointsEntity())
        }
    }

    suspend fun saveRole(role: FamilyRoleEntity) {
        if (role.id == 0) dao.insertRole(role) else dao.updateRole(role)
    }

    suspend fun deleteRole(id: Int) = dao.deleteRoleById(id)

    suspend fun toggleKitItem(id: Int, isChecked: Boolean) =
        dao.updateKitItemChecked(id, isChecked)

    suspend fun addCustomKitItem(name: String, category: String) {
        dao.insertKitItem(
            KitItemEntity(
                name = name.trim(),
                category = category.trim().ifEmpty { "Personalizado" },
                isChecked = false,
                isCustom = true
            )
        )
    }

    suspend fun deleteKitItem(id: Int) = dao.deleteKitItemById(id)

    suspend fun saveMapMarker(marker: MapMarkerEntity) {
        if (marker.id == 0) dao.insertMapMarker(marker) else dao.updateMapMarker(marker)
    }

    suspend fun deleteMapMarker(id: Int) = dao.deleteMapMarkerById(id)

    suspend fun clearMarkersForLayout(layout: FloorplanLayout) =
        dao.clearMarkersForLayout(layout.name)

    suspend fun saveMeetingPoints(
        primaryAddress: String,
        primaryNotes: String,
        secondaryAddress: String,
        secondaryNotes: String,
        selectedLayout: FloorplanLayout
    ) {
        dao.upsertMeetingPoints(
            MeetingPointsEntity(
                id = 1,
                primaryAddress = primaryAddress.trim(),
                primaryNotes = primaryNotes.trim(),
                secondaryAddress = secondaryAddress.trim(),
                secondaryNotes = secondaryNotes.trim(),
                selectedLayout = selectedLayout.name
            )
        )
    }

    suspend fun updateSelectedLayout(layout: FloorplanLayout) {
        val current = dao.getMeetingPointsOnce() ?: MeetingPointsEntity()
        dao.upsertMeetingPoints(current.copy(selectedLayout = layout.name))
    }

    suspend fun saveContact(contact: FamilyContactEntity) {
        if (contact.id == 0) dao.insertContact(contact) else dao.updateContact(contact)
    }

    suspend fun deleteContact(id: Int) = dao.deleteContactById(id)
}
