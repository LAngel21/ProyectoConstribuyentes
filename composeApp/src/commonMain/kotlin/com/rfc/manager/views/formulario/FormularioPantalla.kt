package com.rfc.manager.views.formulario

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rfc.manager.app.Cream
import com.rfc.manager.app.GreenDark
import com.rfc.manager.app.GreenMedium
import com.rfc.manager.app.GreenSoft
import com.rfc.manager.logic.model.CatalogosSAT
import com.rfc.manager.logic.model.Estado
import com.rfc.manager.logic.model.Municipio
import com.rfc.manager.logic.model.TipoPersona
import com.rfc.manager.views.components.CampoTexto
import com.rfc.manager.views.components.SeccionEncabezado
import com.rfc.manager.views.components.Selector
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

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
                        fontWeight = FontWeight.Bold, color = Cream
                    )
                },
                navigationIcon = {
                    IconButton(onClick = irAtras) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = Cream)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenDark)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GreenSoft)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TipoPersona.entries.forEach { tipo ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = s.tipo == tipo,
                            onClick  = { vm.setTipo(tipo); tabIndex = 0 },
                            colors   = RadioButtonDefaults.colors(selectedColor = GreenDark)
                        )
                        Text(
                            if (tipo == TipoPersona.FISICA) "Persona Física" else "Persona Moral",
                            fontSize = 14.sp, fontWeight = FontWeight.Medium,
                            color = if (s.tipo == tipo) GreenDark else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            TabRow(
                selectedTabIndex = tabIndex,
                containerColor   = GreenMedium,
                contentColor     = Cream,
                indicator = { tabPositions ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .wrapContentSize(Alignment.BottomStart)
                            .offset(x = tabPositions[tabIndex].left)
                            .width(tabPositions[tabIndex].width)
                            .height(3.dp)
                            .background(Cream)
                    )
                }
            ) {
                tabs.forEachIndexed { i, titulo ->
                    Tab(
                        selected = tabIndex == i,
                        onClick  = { tabIndex = i },
                        text = {
                            Text(
                                titulo, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                                color = if (tabIndex == i) Cream else Cream.copy(alpha = 0.5f)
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
                    colors = ButtonDefaults.buttonColors(containerColor = GreenDark, contentColor = Cream)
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
    CampoTexto(
        etiqueta = "CURP",
        valor = s.curp,
        alCambiar = vm::setCurp,
        placeholder = "Ej: VECJ880326HMCRZB04",
        error = s.errores["curp"]
    )
    CampoTexto(
        etiqueta = "Nombre(s) y Apellidos",
        valor = s.nombreCompleto,
        alCambiar = vm::setNombre,
        placeholder = "Ej: Juan García López",
        error = s.errores["nombre"]
    )
    CampoTexto(
        etiqueta = "Fecha de Nacimiento",
        valor = s.fechaNacimiento,
        alCambiar = vm::setFechaNac,
        placeholder = "DD/MM/AAAA",
        error = s.errores["fechaNac"]
    )
    CampoTexto(
        etiqueta = "Correo Electrónico",
        valor = s.correo,
        alCambiar = vm::setCorreo,
        placeholder = "Ej: nombre@correo.com",
        error = s.errores["correo"]
    )
    CampoTexto(
        etiqueta = "Teléfono",
        valor = s.telefono,
        alCambiar = vm::setTelefono,
        placeholder = "10 dígitos sin espacios",
        error = s.errores["telefono"]
    )
}

@Composable
private fun TabMoral(s: FormularioUiState, vm: FormularioViewModel) {
    SeccionEncabezado("Datos de la Empresa")
    CampoTexto(
        etiqueta = "Denominación o Razón Social",
        valor = s.razonSocial,
        alCambiar = vm::setRazonSocial,
        placeholder = "Ej: EMPRESA COMERCIAL SA DE CV",
        error = s.errores["razonSocial"]
    )
    CampoTexto(
        etiqueta = "Fecha de Constitución",
        valor = s.fechaConstitucion,
        alCambiar = vm::setFechaConst,
        placeholder = "DD/MM/AAAA",
        error = s.errores["fechaConst"]
    )
    CampoTexto(
        etiqueta = "RFC del Representante Legal",
        valor = s.rfcRepresentante,
        alCambiar = vm::setRfcRep,
        placeholder = "Ej: VECJ880326XXX",
        error = s.errores["rfcRep"]
    )
    CampoTexto(
        etiqueta = "RFC de Socios/Accionistas",
        valor = s.rfcSocios,
        alCambiar = vm::setRfcSocios,
        placeholder = "Ej: GARJ900101XXX"
    )
    CampoTexto(
        etiqueta = "Número de Escritura/Póliza",
        valor = s.numEscritura,
        alCambiar = vm::setNumEscritura,
        placeholder = "Ej: 12345"
    )
    Selector(
        etiqueta = "Régimen de Capital",
        opciones = CatalogosSAT.regimenCapital,
        seleccionado = s.regimenCapital.ifBlank { null },
        alSeleccionar = vm::setRegCapital,
        mostrar = { it },
        error = s.errores["regCapital"]
    )
}

@Composable
private fun TabFiscal(s: FormularioUiState, vm: FormularioViewModel) {
    SeccionEncabezado("Información Fiscal")
    CampoTexto(
        etiqueta = "RFC",
        valor = s.rfc,
        alCambiar = vm::setRfc,
        placeholder = if (s.tipo == TipoPersona.FISICA) "Ej: VECJ880326XXX (13 caracteres)" else "Ej: SAT850101XXX (12 caracteres)",
        error = s.errores["rfc"]
    )
    Selector(
        etiqueta = "Actividad Económica",
        opciones = CatalogosSAT.actividades,
        seleccionado = s.actividad.ifBlank { null },
        alSeleccionar = vm::setActividad,
        mostrar = { it },
        error = s.errores["actividad"]
    )
    Selector(
        etiqueta = "Régimen Fiscal",
        opciones = CatalogosSAT.regimenFiscal,
        seleccionado = s.regimenFiscal.ifBlank { null },
        alSeleccionar = vm::setRegFiscal,
        mostrar = { it },
        error = s.errores["regFiscal"]
    )
}

@Composable
private fun TabDomicilio(s: FormularioUiState, vm: FormularioViewModel) {
    SeccionEncabezado("Domicilio Fiscal")
    CampoTexto(
        etiqueta = "Código Postal",
        valor = s.cp,
        alCambiar = vm::setCp,
        placeholder = "5 dígitos. Ej: 36600",
        error = s.errores["cp"]
    )
    Selector(
        etiqueta = "Estado / Entidad",
        opciones = s.estados,
        seleccionado = s.estadoSel,
        alSeleccionar = { e: Estado -> vm.setEstado(e) },
        mostrar = { it.nombre },
        error = s.errores["estado"]
    )
    Selector(
        etiqueta = "Municipio / Alcaldía",
        opciones = s.municipios,
        seleccionado = s.municipioSel,
        alSeleccionar = { m: Municipio -> vm.setMunicipio(m) },
        mostrar = { it.nombre },
        error = s.errores["municipio"]
    )
    CampoTexto("Localidad", s.localidad, vm::setLocalidad, placeholder = "Ej: San Antonio")
    CampoTexto("Colonia", s.colonia, vm::setColonia, placeholder = "Ej: Centro")
    Selector(
        etiqueta = "Tipo de Vialidad",
        opciones = CatalogosSAT.tiposVialidad,
        seleccionado = s.tipoVialidad.ifBlank { null },
        alSeleccionar = vm::setTipoVialidad,
        mostrar = { it },
        error = s.errores["tipoVialidad"]
    )
    CampoTexto(
        etiqueta = "Nombre de Vialidad",
        valor = s.vialidad,
        alCambiar = vm::setVialidad,
        placeholder = "Ej: Insurgentes",
        error = s.errores["vialidad"]
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CampoTexto(
            etiqueta = "Núm. Exterior",
            valor = s.numExt,
            alCambiar = vm::setNumExt,
            placeholder = "Ej: 45",
            error = s.errores["numExt"],
            modifier = Modifier.weight(1f)
        )
        CampoTexto(
            etiqueta = "Núm. Interior",
            valor = s.numInt,
            alCambiar = vm::setNumInt,
            placeholder = "Ej: 3B (opcional)",
            modifier = Modifier.weight(1f)
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CampoTexto("Entre calle 1", s.calle1, vm::setCalle1, placeholder = "Opcional", modifier = Modifier.weight(1f))
        CampoTexto("Entre calle 2", s.calle2, vm::setCalle2, placeholder = "Opcional", modifier = Modifier.weight(1f))
    }
    CampoTexto("Referencia adicional", s.referencia, vm::setReferencia, placeholder = "Ej: Frente al parque")
    CampoTexto(
        etiqueta = "Características del domicilio",
        valor = s.caracteristicas,
        alCambiar = vm::setCaracteristicas,
        placeholder = "Ej: Casa color beige con portón negro",
        lineaUnica = false,
        maxLineas = 3
    )
}
