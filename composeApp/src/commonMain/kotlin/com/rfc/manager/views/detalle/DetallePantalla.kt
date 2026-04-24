package com.rfc.manager.views.detalle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rfc.manager.app.Cream
import com.rfc.manager.app.GreenSoft
import com.rfc.manager.app.GreenDark
import com.rfc.manager.app.GreenMedium
import com.rfc.manager.logic.model.Contribuyente
import com.rfc.manager.logic.model.TipoPersona
import com.rfc.manager.views.components.FilaDetalle
import com.rfc.manager.views.components.SeccionEncabezado
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePantalla(
    registroId: Long,
    irAtras: () -> Unit,
    irAEditar: () -> Unit,
    vm: DetalleViewModel = koinViewModel(parameters = { parametersOf(registroId) })
) {
    val s by vm.uiState.collectAsState()

    if (s.confirmarBorrar) {
        AlertDialog(
            onDismissRequest = vm::ocultarConfirmacion,
            title = { Text("Eliminar registro", fontWeight = FontWeight.Bold) },
            text  = { Text("Esta acción no se puede deshacer. ¿Continuar?") },
            confirmButton = {
                Button(
                    onClick = { vm.eliminar(irAtras) },
                    colors  = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Sí, eliminar") }
            },
            dismissButton = {
                OutlinedButton(onClick = vm::ocultarConfirmacion) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Registro", fontWeight = FontWeight.Bold, color = Cream) },
                navigationIcon = {
                    IconButton(onClick = irAtras) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = Cream)
                    }
                },
                actions = {
                    IconButton(onClick = irAEditar) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Cream)
                    }
                    IconButton(onClick = vm::mostrarConfirmacion) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = GreenSoft)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenDark)
            )
        }
    ) { padding ->
        when {
            s.cargando -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Cream)
            }
            s.registro == null -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Registro no encontrado")
            }
            else -> DetalleContenido(registro = s.registro!!, modifier = Modifier.padding(padding))
        }
    }
}

@Composable
private fun DetalleContenido(registro: Contribuyente, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Card(
            modifier   = Modifier.fillMaxWidth(),
            shape      = RoundedCornerShape(12.dp),
            colors     = CardDefaults.cardColors(containerColor = GreenMedium),
            elevation  = CardDefaults.cardElevation(6.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(GreenMedium),
                    contentAlignment = Alignment.Center
                ) {
                    val iniciales = registro.etiqueta
                        .split(" ")
                        .take(2)
                        .mapNotNull { it.firstOrNull()?.uppercase() }
                        .joinToString("")
                        .ifBlank { "?" }
                    Text(iniciales, color = GreenDark, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = registro.etiqueta.ifBlank { "Sin nombre" },
                        color = Cream, fontWeight = FontWeight.Bold, fontSize = 18.sp
                    )
                    if (registro.rfc.isNotBlank()) {
                        Text("RFC: ${registro.rfc}", color = Cream.copy(alpha = 0.8f), fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(GreenSoft)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            registro.tipoLabel,
                            color = GreenSoft, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        if (registro.tipo == TipoPersona.FISICA) {
            SeccionEncabezado("Datos Personales")
            FilaDetalle("Nombre completo",   registro.nombreCompleto)
            FilaDetalle("CURP",              registro.curp)
            FilaDetalle("Fecha nacimiento",  registro.fechaNacimiento)
            FilaDetalle("Correo",            registro.correo)
            FilaDetalle("Teléfono",          registro.telefono)
        } else {
            SeccionEncabezado("Datos de la Empresa")
            FilaDetalle("Razón Social",           registro.razonSocial)
            FilaDetalle("Fecha constitución",     registro.fechaConstitucion)
            FilaDetalle("RFC Representante Legal",registro.rfcRepresentante)
            FilaDetalle("RFC Socios",             registro.rfcSocios)
            FilaDetalle("Núm. Escritura/Póliza",  registro.numEscritura)
            FilaDetalle("Régimen de Capital",     registro.regimenCapital)
        }

        SeccionEncabezado("Información Fiscal")
        FilaDetalle("RFC",               registro.rfc)
        FilaDetalle("Actividad",         registro.actividad)
        FilaDetalle("Régimen Fiscal",    registro.regimenFiscal)

        SeccionEncabezado("Domicilio Fiscal")
        FilaDetalle("Código Postal",     registro.cp)
        FilaDetalle("Localidad",         registro.localidad)
        FilaDetalle("Colonia",           registro.colonia)
        FilaDetalle("Tipo de Vialidad",  registro.tipoVialidad)
        FilaDetalle("Vialidad",          registro.vialidad)
        FilaDetalle("Núm. Exterior",     registro.numExt)
        FilaDetalle("Núm. Interior",     registro.numInt)
        FilaDetalle("Entre calles",
            listOf(registro.calle1, registro.calle2).filter { it.isNotBlank() }.joinToString(" y "))
        FilaDetalle("Referencia",        registro.referencia)
        FilaDetalle("Características",   registro.caracteristicas)

        Spacer(Modifier.height(32.dp))
    }
}
