package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.EmergencyDataCatalog
import com.example.data.FloorplanLayout
import com.example.data.HazardType
import com.example.data.MapMarkerType
import com.example.data.ProtocolPhase
import com.example.ui.ResguardaUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object EmergencyActionsHelper {

    private var activePrintWebView: WebView? = null

    fun dialPhoneNumber(
        context: Context,
        phone: String,
        onError: (String) -> Unit
    ) {
        val sanitized = phone.filter { it.isDigit() || it == '+' }
        if (sanitized.isBlank()) {
            onError("Número telefónico no válido")
            return
        }
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$sanitized")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            onError("No se encontró una aplicación de teléfono en este dispositivo")
        }
    }

    fun printEmergencyPlan(
        context: Context,
        state: ResguardaUiState,
        onStarted: () -> Unit,
        onError: (String) -> Unit
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            onError("El servicio de impresión no está disponible en este dispositivo")
            return
        }

        val html = buildPrintableHtml(state)
        val webView = WebView(context)
        activePrintWebView = webView
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean = false

            override fun onPageFinished(view: WebView?, url: String?) {
                val jobName = "ResguardaRD - Plan Familiar de Emergencia"
                val adapter = webView.createPrintDocumentAdapter(jobName)
                printManager.print(
                    jobName,
                    adapter,
                    PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.NA_LETTER)
                        .build()
                )
                onStarted()
                activePrintWebView = null
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun buildPrintableHtml(state: ResguardaUiState): String {
        val dateText = SimpleDateFormat("dd/MM/yyyy", Locale("es", "DO")).format(Date())
        val primaryAddr = escapeHtml(
            state.meetingPoints.primaryAddress.ifBlank { "Sin definir (completar en el app)" }
        )
        val primaryNotes = escapeHtml(state.meetingPoints.primaryNotes)
        val secondaryAddr = escapeHtml(
            state.meetingPoints.secondaryAddress.ifBlank { "Sin definir (completar en el app)" }
        )
        val secondaryNotes = escapeHtml(state.meetingPoints.secondaryNotes)

        val rolesRows = if (state.roles.isEmpty()) {
            "<tr><td colspan='3' style='color:#475569;'>No hay roles familiares asignados todavía.</td></tr>"
        } else {
            state.roles.joinToString("") { r ->
                "<tr><td><strong>${escapeHtml(r.memberName)}</strong></td>" +
                    "<td>${escapeHtml(r.roleTitle)}</td>" +
                    "<td>${escapeHtml(r.details.ifBlank { "—" })}</td></tr>"
            }
        }

        val kitRows = state.kitItems.joinToString("") { item ->
            val mark = if (item.isChecked) "&#9745;" else "&#9744;"
            "<li class='${if (item.isChecked) "done" else ""}'>" +
                "<span class='chk'>$mark</span> ${escapeHtml(item.name)} " +
                "<span class='cat'>(${escapeHtml(item.category)})</span></li>"
        }

        val contactsRows = if (state.contacts.isEmpty()) {
            "<tr><td colspan='5' style='color:#475569;'>Sin contactos familiares registrados.</td></tr>"
        } else {
            state.contacts.joinToString("") { c ->
                "<tr><td><strong>${escapeHtml(c.name)}</strong></td>" +
                    "<td>${escapeHtml(c.relationship)}</td>" +
                    "<td>${escapeHtml(c.phone)}</td>" +
                    "<td><span class='blood'>${escapeHtml(c.bloodType)}</span></td>" +
                    "<td>${escapeHtml(c.allergies.ifBlank { "Ninguna reportada" })}</td></tr>"
            }
        }

        val officialCards = EmergencyDataCatalog.officialServices.joinToString("") { s ->
            val sec = if (s.secondaryDisplay != null) " · Alt: ${escapeHtml(s.secondaryDisplay)}" else ""
            "<div class='dir-item'><strong>${escapeHtml(s.acronym)}</strong>: ${escapeHtml(s.displayPhone)}$sec<br/><span>${escapeHtml(s.name)}</span></div>"
        }

        val svgMap = buildFloorplanSvg(state)

        val sismoDurante = EmergencyDataCatalog.getProtocols(HazardType.SISMOS, ProtocolPhase.DURANTE)
            .joinToString("") { "<li><strong>${escapeHtml(it.title)}:</strong> ${escapeHtml(it.instruction)}</li>" }
        val incendioDurante = EmergencyDataCatalog.getProtocols(HazardType.INCENDIOS, ProtocolPhase.DURANTE)
            .joinToString("") { "<li><strong>${escapeHtml(it.title)}:</strong> ${escapeHtml(it.instruction)}</li>" }

        return """
            <!DOCTYPE html>
            <html lang="es">
            <head>
              <meta charset="UTF-8" />
              <style>
                * { box-sizing: border-box; }
                body { font-family: sans-serif; color: #0f172a; margin: 14px; font-size: 11px; line-height: 1.38; }
                .header { background: #0f172a; color: #ffffff; padding: 12px 16px; border-radius: 8px; display: flex; justify-content: space-between; align-items: center; border-bottom: 4px solid #ea580c; }
                .header h1 { margin: 0; font-size: 18px; letter-spacing: 0.3px; }
                .header p { margin: 2px 0 0; font-size: 10px; color: #cbd5e1; }
                .badge-911 { background: #dc2626; color: #ffffff; font-weight: 800; padding: 6px 12px; border-radius: 6px; font-size: 14px; }
                .grid-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin-top: 10px; }
                .card { border: 1px solid #cbd5e1; border-radius: 6px; padding: 10px; background: #ffffff; page-break-inside: avoid; }
                .card h2 { margin: 0 0 6px; font-size: 12px; color: #1e3a8a; text-transform: uppercase; border-bottom: 2px solid #e2e8f0; padding-bottom: 3px; }
                .meeting-box { background: #f8fafc; border-left: 4px solid #ea580c; padding: 6px 8px; margin-bottom: 6px; }
                .meeting-box.sec { border-left-color: #1e3a8a; }
                table { width: 100%; border-collapse: collapse; margin-top: 4px; }
                th, td { border: 1px solid #cbd5e1; padding: 4px 6px; text-align: left; font-size: 10px; }
                th { background: #f1f5f9; color: #0f172a; font-weight: 700; }
                ul { margin: 4px 0 0; padding-left: 16px; }
                li { margin-bottom: 3px; }
                .kit-list { list-style: none; padding-left: 0; columns: 2; column-gap: 14px; }
                .kit-list li.done { color: #166534; }
                .chk { font-size: 12px; margin-right: 4px; }
                .cat { color: #64748b; font-size: 9px; }
                .dir-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 6px; }
                .dir-item { border: 1px solid #cbd5e1; border-radius: 4px; padding: 5px 7px; background: #f8fafc; font-size: 10px; }
                .dir-item span { color: #475569; font-size: 9px; }
                .blood { background: #fef2f2; color: #dc2626; border: 1px solid #fecaca; padding: 1px 5px; border-radius: 4px; font-weight: 700; }
                .map-wrap { text-align: center; }
                .legend { font-size: 9px; color: #334155; margin-top: 4px; }
                @media print {
                  body { margin: 8mm; }
                  .header { -webkit-print-color-adjust: exact; print-color-adjust: exact; }
                  .badge-911, .blood { -webkit-print-color-adjust: exact; print-color-adjust: exact; }
                }
              </style>
            </head>
            <body>
              <div class="header">
                <div>
                  <h1>ResguardaRD — Plan Familiar de Emergencia</h1>
                  <p>Sismos e Incendios · República Dominicana · Actualizado: $dateText</p>
                </div>
                <div class="badge-911">EMERGENCIAS: 9-1-1</div>
              </div>

              <div class="grid-2">
                <div class="card">
                  <h2>Puntos de Encuentro</h2>
                  <div class="meeting-box">
                    <strong>1. Punto Primario:</strong> $primaryAddr
                    ${if (primaryNotes.isNotBlank()) "<br/><span style='color:#475569;'>$primaryNotes</span>" else ""}
                  </div>
                  <div class="meeting-box sec">
                    <strong>2. Punto Secundario:</strong> $secondaryAddr
                    ${if (secondaryNotes.isNotBlank()) "<br/><span style='color:#475569;'>$secondaryNotes</span>" else ""}
                  </div>
                  <h2 style="margin-top:8px;">Roles Familiares</h2>
                  <table>
                    <thead><tr><th>Integrante</th><th>Responsabilidad</th><th>Detalle</th></tr></thead>
                    <tbody>$rolesRows</tbody>
                  </table>
                </div>

                <div class="card map-wrap">
                  <h2>Croquis del Hogar (${escapeHtml(state.activeLayout.title)})</h2>
                  $svgMap
                  <div class="legend">
                    ZS = Zona Segura · GL = Gas/Electricidad · RE = Ruta Evacuación · PE = Punto Externo
                  </div>
                </div>
              </div>

              <div class="grid-2">
                <div class="card">
                  <h2>Protocolo Rápido: Durante Sismo</h2>
                  <ol style="margin:4px 0 0;padding-left:16px;">$sismoDurante</ol>
                </div>
                <div class="card">
                  <h2>Protocolo Rápido: Durante Incendio</h2>
                  <ol style="margin:4px 0 0;padding-left:16px;">$incendioDurante</ol>
                </div>
              </div>

              <div class="card" style="margin-top:10px;">
                <h2>Mochila de Emergencia 72 Horas (${state.kitCheckedCount}/${state.kitTotalCount} listos)</h2>
                <ul class="kit-list">$kitRows</ul>
              </div>

              <div class="card" style="margin-top:10px;">
                <h2>Directorio de Emergencias — República Dominicana</h2>
                <div class="dir-grid">$officialCards</div>
              </div>

              <div class="card" style="margin-top:10px;">
                <h2>Agenda Familiar y Datos Médicos</h2>
                <table>
                  <thead><tr><th>Nombre</th><th>Vínculo</th><th>Teléfono</th><th>Sangre</th><th>Alergias / Condiciones</th></tr></thead>
                  <tbody>$contactsRows</tbody>
                </table>
              </div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun buildFloorplanSvg(state: ResguardaUiState): String {
        val markersSvg = state.activeMarkers.joinToString("") { m ->
            val type = runCatching { MapMarkerType.valueOf(m.markerType) }
                .getOrDefault(MapMarkerType.SAFE_ZONE)
            val color = when (type) {
                MapMarkerType.SAFE_ZONE -> "#16a34a"
                MapMarkerType.UTILITY_SHUTOFF -> "#ea580c"
                MapMarkerType.EVACUATION_ROUTE -> "#1e3a8a"
                MapMarkerType.MEETING_POINT -> "#dc2626"
            }
            val cx = (m.xFraction * 320f).toInt()
            val cy = (m.yFraction * 200f).toInt()
            "<circle cx='$cx' cy='$cy' r='10' fill='$color' stroke='#ffffff' stroke-width='2'/>" +
                "<text x='$cx' y='${cy + 3}' text-anchor='middle' font-size='8' font-weight='bold' fill='#ffffff'>${type.legendCode}</text>"
        }

        val layoutRooms = if (state.activeLayout == FloorplanLayout.CASA_UN_NIVEL) {
            """
            <rect x="16" y="16" width="200" height="148" fill="#ffffff" stroke="#0f172a" stroke-width="2.5"/>
            <line x1="115" y1="16" x2="115" y2="164" stroke="#0f172a" stroke-width="1.5"/>
            <line x1="16" y1="90" x2="216" y2="90" stroke="#0f172a" stroke-width="1.5"/>
            <text x="65" y="52" font-size="9" text-anchor="middle" fill="#334155">Sala / Comedor</text>
            <text x="165" y="52" font-size="9" text-anchor="middle" fill="#334155">Cocina / Gas</text>
            <text x="65" y="128" font-size="9" text-anchor="middle" fill="#334155">Habitación 1</text>
            <text x="165" y="128" font-size="9" text-anchor="middle" fill="#334155">Hab. 2 / Baño</text>
            <rect x="224" y="16" width="82" height="168" fill="#f0fdf4" stroke="#16a34a" stroke-dasharray="4,3"/>
            <text x="265" y="102" font-size="9" text-anchor="middle" fill="#166534">Patio / Calle</text>
            """.trimIndent()
        } else {
            """
            <rect x="16" y="16" width="205" height="156" fill="#ffffff" stroke="#0f172a" stroke-width="2.5"/>
            <line x1="120" y1="16" x2="120" y2="172" stroke="#0f172a" stroke-width="1.5"/>
            <line x1="16" y1="95" x2="120" y2="95" stroke="#0f172a" stroke-width="1.5"/>
            <text x="68" y="56" font-size="9" text-anchor="middle" fill="#334155">Sala / Balcón</text>
            <text x="68" y="136" font-size="9" text-anchor="middle" fill="#334155">Cocina</text>
            <text x="170" y="75" font-size="9" text-anchor="middle" fill="#334155">Habitaciones</text>
            <text x="170" y="145" font-size="9" text-anchor="middle" fill="#334155">Escaleras</text>
            <rect x="228" y="16" width="78" height="168" fill="#f0fdf4" stroke="#16a34a" stroke-dasharray="4,3"/>
            <text x="267" y="102" font-size="9" text-anchor="middle" fill="#166534">Área Abierta</text>
            """.trimIndent()
        }

        return """
            <svg viewBox="0 0 320 200" width="100%" style="max-height:170px;background:#eff6ff;border:1px solid #bfdbfe;border-radius:6px;">
              $layoutRooms
              $markersSvg
            </svg>
        """.trimIndent()
    }

    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
    }
}
