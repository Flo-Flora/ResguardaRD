package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ResguardaDao {

    // Family Roles
    @Query("SELECT * FROM family_roles ORDER BY createdAt ASC")
    fun observeRoles(): Flow<List<FamilyRoleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRole(role: FamilyRoleEntity)

    @Update
    suspend fun updateRole(role: FamilyRoleEntity)

    @Query("DELETE FROM family_roles WHERE id = :id")
    suspend fun deleteRoleById(id: Int)

    // Emergency 72h Kit
    @Query("SELECT * FROM kit_items ORDER BY isChecked ASC, id ASC")
    fun observeKitItems(): Flow<List<KitItemEntity>>

    @Query("SELECT COUNT(*) FROM kit_items")
    suspend fun getKitItemCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKitItems(items: List<KitItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKitItem(item: KitItemEntity)

    @Query("UPDATE kit_items SET isChecked = :checked WHERE id = :id")
    suspend fun updateKitItemChecked(id: Int, checked: Boolean)

    @Query("DELETE FROM kit_items WHERE id = :id")
    suspend fun deleteKitItemById(id: Int)

    // Floorplan Markers
    @Query("SELECT * FROM map_markers ORDER BY createdAt ASC")
    fun observeMapMarkers(): Flow<List<MapMarkerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMapMarker(marker: MapMarkerEntity)

    @Update
    suspend fun updateMapMarker(marker: MapMarkerEntity)

    @Query("DELETE FROM map_markers WHERE id = :id")
    suspend fun deleteMapMarkerById(id: Int)

    @Query("DELETE FROM map_markers WHERE layoutType = :layoutType")
    suspend fun clearMarkersForLayout(layoutType: String)

    // Meeting Points
    @Query("SELECT * FROM meeting_points WHERE id = 1")
    fun observeMeetingPoints(): Flow<MeetingPointsEntity?>

    @Query("SELECT * FROM meeting_points WHERE id = 1")
    suspend fun getMeetingPointsOnce(): MeetingPointsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeetingPoints(config: MeetingPointsEntity)

    // Family Contacts & Medical Info
    @Query("SELECT * FROM family_contacts ORDER BY createdAt ASC")
    fun observeContacts(): Flow<List<FamilyContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: FamilyContactEntity)

    @Update
    suspend fun updateContact(contact: FamilyContactEntity)

    @Query("DELETE FROM family_contacts WHERE id = :id")
    suspend fun deleteContactById(id: Int)
}
