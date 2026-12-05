package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.FamilyContactEntity
import com.example.data.FamilyRoleEntity
import com.example.data.FloorplanLayout
import com.example.data.HazardType
import com.example.data.MapMarkerEntity
import com.example.data.MapMarkerType
import com.example.data.ProtocolPhase
import com.example.data.EmergencyDataCatalog
import com.example.data.ResguardaDatabase
import com.example.data.ResguardaRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: ResguardaDatabase
    private lateinit var repository: ResguardaRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, ResguardaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ResguardaRepository(db.resguardaDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name matches ResguardaRD`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ResguardaRD", appName)
    }

    @Test
    fun `protocols cover sismos and incendios across all phases`() {
        HazardType.entries.forEach { hazard ->
            ProtocolPhase.entries.forEach { phase ->
                val steps = EmergencyDataCatalog.getProtocols(hazard, phase)
                assertTrue("Expected steps for $hazard/$phase", steps.isNotEmpty())
            }
        }
    }

    @Test
    fun `repository seeds kit items and persists roles markers meeting points and contacts`() = runBlocking {
        repository.ensureSeeded()
        val initialKit = repository.kitItems.first()
        assertEquals(12, initialKit.size)

        repository.toggleKitItem(initialKit.first().id, true)
        val updatedKit = repository.kitItems.first()
        assertEquals(1, updatedKit.count { it.isChecked })

        repository.saveRole(
            FamilyRoleEntity(
                memberName = "Carlos",
                roleTitle = "Cerrar llave de gas y breakers",
                details = "Cocina y pasillo"
            )
        )
        assertEquals("Carlos", repository.roles.first().first().memberName)

        repository.saveMapMarker(
            MapMarkerEntity(
                markerType = MapMarkerType.UTILITY_SHUTOFF.name,
                xFraction = 0.5f,
                yFraction = 0.3f,
                label = "Tanque GLP",
                layoutType = FloorplanLayout.CASA_UN_NIVEL.name
            )
        )
        assertEquals(1, repository.mapMarkers.first().size)

        repository.saveMeetingPoints(
            primaryAddress = "Parque frente a la casa",
            primaryNotes = "Debajo del letrero",
            secondaryAddress = "Casa de Tía Ana, Calle 8",
            secondaryNotes = "809-555-0101",
            selectedLayout = FloorplanLayout.CASA_UN_NIVEL
        )
        assertEquals("Parque frente a la casa", repository.meetingPoints.first().primaryAddress)

        repository.saveContact(
            FamilyContactEntity(
                name = "Ana Pérez",
                relationship = "Madre",
                phone = "809-555-0199",
                bloodType = "O+",
                allergies = "Penicilina"
            )
        )
        assertEquals("O+", repository.contacts.first().first().bloodType)
    }
}
