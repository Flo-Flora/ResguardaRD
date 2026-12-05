package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "family_roles")
data class FamilyRoleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberName: String,
    val roleTitle: String,
    val details: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "kit_items")
data class KitItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val isChecked: Boolean = false,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "map_markers")
data class MapMarkerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val markerType: String,
    val xFraction: Float,
    val yFraction: Float,
    val label: String,
    val layoutType: String = FloorplanLayout.CASA_UN_NIVEL.name,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "meeting_points")
data class MeetingPointsEntity(
    @PrimaryKey val id: Int = 1,
    val primaryAddress: String = "",
    val primaryNotes: String = "",
    val secondaryAddress: String = "",
    val secondaryNotes: String = "",
    val selectedLayout: String = FloorplanLayout.CASA_UN_NIVEL.name
)

@Entity(tableName = "family_contacts")
data class FamilyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val relationship: String,
    val phone: String,
    val bloodType: String,
    val allergies: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
