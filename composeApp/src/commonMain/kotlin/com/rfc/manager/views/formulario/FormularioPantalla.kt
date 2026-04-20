package com.rfc.manager.views.formulario

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rfc.manager.app.Gold
import com.rfc.manager.app.NavyDark
import com.rfc.manager.app.NavyMedium
import com.rfc.manager.logic.model.CatalogosSAT
import com.rfc.manager.logic.model.Estado
import com.rfc.manager.logic.model.Municipio
import com.rfc.manager.logic.model.TipoPersona
import com.rfc.manager.views.components.CampoTexto
import com.rfc.manager.views.components.SeccionEncabezado
import com.rfc.manager.views.components.Selector
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioPantalla(
    registroId: Long?,
    irAtras: () -> Unit,
    vm: FormularioViewModel = koinViewModel(parameters = { parametersOf(registroId) })
) {
    val s by vm.uiState.collectAsState()
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = if (s.tipo == TipoPersona.FISICA)
        listOf("Persona Física", "Fiscal", "Domicilio")
    else
        listOf("Persona Moral", "Fiscal", "Domicilio")

    LaunchedEffect(s.guardado) { if (s.guardado) irAtras() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (s.esEdicion) "Editar Contribuyente" else "Nuevo Contribuyente",
                        fontWeight = FontWeight.Bold, color = Gold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = irAtras) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = Gold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyDark)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // ── Selector tipo (RadioButtons) ──────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                TipoPersona.entries.forEach { tipo ->
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        RadioButton(
                            selected = s.tipo == tipo,
                            onClick  = { vm.setTipo(tipo); tabIndex = 0 },
                            colors   = RadioButtonDefaults.colors(selectedColor = Gold)
                        )
                        Text(
                            if (tipo == TipoPersona.FISICA) "Persona Física" else "Persona Moral",
                            fontSize = 14.sp, fontWeight = FontWeight.Medium,
                            color = if (s.tipo == tipo) NavyMedium else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ── Tabs ──────────────────────────────────────────────────────
            TabRow(
                selectedTabIndex = tabIndex,
                containerColor   = NavyMedium,
                contentColor     = Gold,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[tabIndex]),
                        color = Gold, height = 3.dp
                    )
                }
            ) {
                tabs.forEachIndexed { i, titulo ->
                    Tab(
                        selected  = tabIndex == i,
                        onClick   = { tabIndex = i },
                        text      = {
                            Text(
                                titulo, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                                color = if (tabIndex == i) Gold else Gold.copy(alpha = 0.5f)
                            )
                        }
                    )
                }
            }


            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (tabIndex) {
                    0 -> if (s.tipo == TipoPersona.FISICA) TabFisica(s, vm) else TabMoral(s, vm)
                    1 -> TabFiscal(s, vm)
                    2 -> TabDomicilio(s, vm)
                }
                Spacer(Modifier.height(8.dp))
            }


            Surface(shadowElevation = 8.dp) {
                Button(
                    onClick = vm::guardar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(50.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyMedium, contentColor = Gold)
                ) {
                    Text(
                        if (s.esEdicion) "Actualizar Registro" else "Guardar Registro",
                        fontSize = 16.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TabFisica(s: FormularioUiState, vm: FormularioViewModel) {
    SeccionEncabezado("Datos Personales")
    CampoTexto("CURP (18 caracteres)", s.curp, vm::setCurp)
    CampoTexto("Nombre(s) y Apellidos", s.nombreCompleto, vm::setNombre)
    CampoTexto("Fecha de Nacimiento (DD/MM/AAAA)", s.fechaNacimiento, vm::setFechaNac)
    CampoTexto("Correo Electrónico", s.correo, vm::setCorreo)
    CampoTexto("Teléfono (10 dígitos)", s.telefono, vm::setTelefono)
}

@Composable
private fun TabMoral(s: FormularioUiState, vm: FormularioViewModel) {
    SeccionEncabezado("Datos de la Empresa")
    CampoTexto("Denominación o Razón Social", s.razonSocial, vm::setRazonSocial)
    CampoTexto("Fecha de Constitución (DD/MM/AAAA)", s.fechaConstitucion, vm::setFechaConst)
    CampoTexto("RFC del Representante Legal", s.rfcRepresentante, vm::setRfcRep)
    CampoTexto("RFC de Socios/Accionistas", s.rfcSocios, vm::setRfcSocios)
    CampoTexto("Número de Escritura/Póliza", s.numEscritura, vm::setNumEscritura)
    Selector(
        etiqueta = "Régimen de Capital",
        opciones = CatalogosSAT.regimenCapital,
        seleccionado = s.regimenCapital.ifBlank { null },
        alSeleccionar = vm::setRegCapital,
        mostrar = { it }
    )
}

@Composable
private fun TabFiscal(s: FormularioUiState, vm: FormularioViewModel) {
    SeccionEncabezado("Información Fiscal")
    CampoTexto("RFC", s.rfc, vm::setRfc)
    Selector(
        etiqueta = "Actividad Económica",
        opciones = CatalogosSAT.actividades,
        seleccionado = s.actividad.ifBlank { null },
        alSeleccionar = vm::setActividad,
        mostrar = { it }
    )
    Selector(
        etiqueta = "Régimen Fiscal",
        opciones = CatalogosSAT.regimenFiscal,
        seleccionado = s.regimenFiscal.ifBlank { null },
        alSeleccionar = vm::setRegFiscal,
        mostrar = { it }
    )
}

@Composable
private fun TabDomicilio(s: FormularioUiState, vm: FormularioViewModel) {
    SeccionEncabezado("Domicilio Fiscal")
    CampoTexto("Código Postal (5 dígitos)", s.cp, vm::setCp)

    Selector(
        etiqueta     = "Estado / Entidad",
        opciones     = s.estados,
        seleccionado = s.estadoSel,
        alSeleccionar = { e: Estado -> vm.setEstado(e) },
        mostrar      = { it.nombre }
    )
    Selector(
        etiqueta     = "Municipio / Alcaldía",
        opciones     = s.municipios,
        seleccionado = s.municipioSel,
        alSeleccionar = { m: Municipio -> vm.setMunicipio(m) },
        mostrar      = { it.nombre }
    )

    CampoTexto("Localidad", s.localidad, vm::setLocalidad)
    CampoTexto("Colonia", s.colonia, vm::setColonia)

    Selector(
        etiqueta     = "Tipo de Vialidad",
        opciones     = CatalogosSAT.tiposVialidad,
        seleccionado = s.tipoVialidad.ifBlank { null },
        alSeleccionar = vm::setTipoVialidad,
        mostrar      = { it }
    )

    CampoTexto("Nombre de Vialidad (calle)", s.vialidad, vm::setVialidad)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CampoTexto("Núm. Exterior", s.numExt, vm::setNumExt, modifier = Modifier.weight(1f))
        CampoTexto("Núm. Interior", s.numInt, vm::setNumInt, modifier = Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CampoTexto("Entre calle 1", s.calle1, vm::setCalle1, modifier = Modifier.weight(1f))
        CampoTexto("Entre calle 2", s.calle2, vm::setCalle2, modifier = Modifier.weight(1f))
    }
    CampoTexto("Referencia adicional", s.referencia, vm::setReferencia)
    CampoTexto(
        etiqueta    = "Características del domicilio",
        valor       = s.caracteristicas,
        alCambiar   = vm::setCaracteristicas,
        lineaUnica  = false,
        maxLineas   = 3
    )
}
