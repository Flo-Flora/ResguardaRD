package com.example.data

enum class HazardType(val label: String) {
    SISMOS("Sismos"),
    INCENDIOS("Incendios")
}

enum class ProtocolPhase(val label: String) {
    ANTES("Antes"),
    DURANTE("Durante"),
    DESPUES("Después")
}

enum class MapMarkerType(
    val title: String,
    val shortTitle: String,
    val defaultNote: String,
    val legendCode: String
) {
    SAFE_ZONE(
        title = "Zona Segura Interna",
        shortTitle = "Zona Segura",
        defaultNote = "Bajo viga estructural o mesa firme",
        legendCode = "ZS"
    ),
    UTILITY_SHUTOFF(
        title = "Llaves de Gas / Electricidad",
        shortTitle = "Gas / Luz",
        defaultNote = "Cilindro de gas o caja de breakers",
        legendCode = "GL"
    ),
    EVACUATION_ROUTE(
        title = "Ruta de Evacuación",
        shortTitle = "Ruta Evac.",
        defaultNote = "Pasillo despejado hacia salida",
        legendCode = "RE"
    ),
    MEETING_POINT(
        title = "Punto de Encuentro Externo",
        shortTitle = "Punto Ext.",
        defaultNote = "Área abierta lejos de cables",
        legendCode = "PE"
    )
}

enum class FloorplanLayout(val title: String) {
    CASA_UN_NIVEL("Casa 1 Nivel"),
    APARTAMENTO("Apartamento")
}

data class ProtocolStep(
    val number: Int,
    val title: String,
    val instruction: String,
    val isCritical: Boolean = false
)

data class OfficialEmergencyService(
    val id: String,
    val name: String,
    val acronym: String,
    val description: String,
    val primaryPhone: String,
    val displayPhone: String,
    val secondaryPhone: String? = null,
    val secondaryDisplay: String? = null,
    val isPrimary911: Boolean = false
)

data class DefaultKitSeed(
    val name: String,
    val category: String
)

object EmergencyDataCatalog {

    val bloodTypes = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-", "No sé")

    val roleSuggestions = listOf(
        "Cerrar llave de gas y breakers",
        "Tomar mochila de emergencia 72h",
        "Asistir a niños o adultos mayores",
        "Resguardar mascotas y llaves",
        "Guiar evacuación al punto externo",
        "Botiquín y conteo familiar"
    )

    val officialServices = listOf(
        OfficialEmergencyService(
            id = "911",
            name = "Sistema Nacional de Atención a Emergencias",
            acronym = "9-1-1",
            description = "Policía, ambulancia, bomberos y rescate inmediato en todo el territorio cubierto.",
            primaryPhone = "911",
            displayPhone = "9-1-1",
            isPrimary911 = true
        ),
        OfficialEmergencyService(
            id = "bomberos",
            name = "Cuerpo de Bomberos",
            acronym = "BOMBEROS",
            description = "Control de incendios estructurales, fugas de gas GLP y rescate urbano.",
            primaryPhone = "911",
            displayPhone = "9-1-1",
            secondaryPhone = "8096822000",
            secondaryDisplay = "809-682-2000 (Central SD)"
        ),
        OfficialEmergencyService(
            id = "defensa_civil",
            name = "Defensa Civil Dominicana",
            acronym = "DEFENSA CIVIL",
            description = "Búsqueda y rescate, evaluación de daños, albergues y protección comunitaria.",
            primaryPhone = "8094728614",
            displayPhone = "809-472-8614"
        ),
        OfficialEmergencyService(
            id = "coe",
            name = "Centro de Operaciones de Emergencias",
            acronym = "COE",
            description = "Alertas oficiales ante sismos, huracanes e incidentes mayores en República Dominicana.",
            primaryPhone = "8094720909",
            displayPhone = "809-472-0909"
        ),
        OfficialEmergencyService(
            id = "cruz_roja",
            name = "Cruz Roja Dominicana",
            acronym = "CRUZ ROJA",
            description = "Atención prehospitalaria, primeros auxilios y asistencia humanitaria.",
            primaryPhone = "8093344545",
            displayPhone = "809-334-4545"
        )
    )

    val defaultKitItems = listOf(
        DefaultKitSeed("Agua potable (3 litros por persona/día)", "Hidratación y Alimentos"),
        DefaultKitSeed("Alimentos no perecederos y abrelatas", "Hidratación y Alimentos"),
        DefaultKitSeed("Botiquín de primeros auxilios y alcohol", "Salud"),
        DefaultKitSeed("Medicamentos personales (recetas 72h)", "Salud"),
        DefaultKitSeed("Linterna LED y pilas de repuesto", "Herramientas"),
        DefaultKitSeed("Radio portátil AM/FM con baterías", "Comunicación"),
        DefaultKitSeed("Cargador portátil (power bank) cargado", "Comunicación"),
        DefaultKitSeed("Silbato de emergencia para pedir ayuda", "Herramientas"),
        DefaultKitSeed("Copia de cédulas y pólizas en bolsa hermética", "Documentos"),
        DefaultKitSeed("Dinero en efectivo en billetes pequeños", "Documentos"),
        DefaultKitSeed("Mascarillas N95 o quirúrgicas y gel alcohol", "Salud"),
        DefaultKitSeed("Manta térmica, impermeable y muda de ropa", "Abrigo")
    )

    fun getProtocols(hazard: HazardType, phase: ProtocolPhase): List<ProtocolStep> {
        return when (hazard) {
            HazardType.SISMOS -> when (phase) {
                ProtocolPhase.ANTES -> listOf(
                    ProtocolStep(1, "Fija muebles pesados", "Asegura estantes, televisores y tanques de gas GLP a la pared para evitar que caigan.", true),
                    ProtocolStep(2, "Identifica zonas seguras", "Ubica columnas estructurales, vigas firmes y áreas lejos de ventanas y vidrios."),
                    ProtocolStep(3, "Despeja pasillos y salidas", "Mantén llaves accesibles en un lugar fijo y rutas libres de obstáculos."),
                    ProtocolStep(4, "Revisa la mochila de 72h", "Verifica cada 3 meses la vigencia del agua, baterías y medicamentos.")
                )
                ProtocolPhase.DURANTE -> listOf(
                    ProtocolStep(1, "Agáchate, Cúbrete y Agárrate", "Colócate debajo de una mesa sólida o junto a un muro estructural protegiendo cabeza y cuello.", true),
                    ProtocolStep(2, "Aléjate de ventanas y espejos", "Evita fachadas de vidrio, lámparas colgantes, cocinas y cables eléctricos."),
                    ProtocolStep(3, "NO uses ascensores", "Si estás en edificio, permanece en zona segura interna hasta que pare el movimiento.", true),
                    ProtocolStep(4, "No corras por escaleras", "La mayoría de lesiones ocurren al intentar salir corriendo mientras tiembla.")
                )
                ProtocolPhase.DESPUES -> listOf(
                    ProtocolStep(1, "Evacúa con calma al punto externo", "Usa escaleras, ponte calzado cerrado y dirígete al punto de encuentro.", true),
                    ProtocolStep(2, "Cierra gas y baja breakers", "Si detectas olor a gas o chispas, cierra el cilindro y corta la energía sin encender fósforos.", true),
                    ProtocolStep(3, "Prepárate para réplicas", "No regreses a la vivienda si observas grietas profundas en columnas o vigas."),
                    ProtocolStep(4, "Usa mensajes SMS o datos breves", "Evita saturar las líneas telefónicas; llama al 9-1-1 solo ante heridos o atrapados.")
                )
            }
            HazardType.INCENDIOS -> when (phase) {
                ProtocolPhase.ANTES -> listOf(
                    ProtocolStep(1, "Revisa manguera y regulador de gas", "Comprueba fugas con agua jabonosa; nunca uses velas o encendedores cerca del tanque.", true),
                    ProtocolStep(2, "No sobrecargues regletas", "Evita conectar múltiples electrodomésticos de alto consumo en un mismo tomacorriente."),
                    ProtocolStep(3, "Ten extintor ABC accesible", "Ubícalo cerca de la cocina o pasillo y verifica que la aguja esté en zona verde."),
                    ProtocolStep(4, "Define dos rutas de salida", "Asegura que todos sepan cómo abrir rejas y puertas sin demora.")
                )
                ProtocolPhase.DURANTE -> listOf(
                    ProtocolStep(1, "Alarma y evacúa de inmediato", "Grita '¡Fuego!', sal con tu familia y no pierdas tiempo recogiendo objetos.", true),
                    ProtocolStep(2, "Desplázate agachado bajo el humo", "El aire más limpio y fresco está a nivel del suelo; cubre nariz y boca con tela húmeda.", true),
                    ProtocolStep(3, "Toca las puertas antes de abrir", "Usa el dorso de la mano; si está caliente, no la abras y usa otra salida."),
                    ProtocolStep(4, "Si tu ropa arde: Detente, Tírate y Rueda", "Cubre tu rostro con las manos y rueda en el suelo para apagar las llamas.")
                )
                ProtocolPhase.DESPUES -> listOf(
                    ProtocolStep(1, "Llama al 9-1-1 desde afuera", "Una vez en el punto de encuentro, confirma que todos salieron y pide ayuda.", true),
                    ProtocolStep(2, "Nunca reingreses al inmueble", "No vuelvas por mascotas ni pertenencias hasta que los Bomberos autoricen.", true),
                    ProtocolStep(3, "Atiende quemaduras con agua fresca", "Enfría quemaduras leves con agua limpia por 10-15 minutos; no apliques cremas ni hielo."),
                    ProtocolStep(4, "Reporta daños eléctricos o de gas", "Solicita inspección técnica antes de reconectar la electricidad o el cilindro GLP.")
                )
            }
        }
    }
}
