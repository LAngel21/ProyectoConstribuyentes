package com.rfc.manager.views.lista

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rfc.manager.app.Cream
import com.rfc.manager.app.GreenDark
import com.rfc.manager.app.GreenMedium
import com.rfc.manager.app.GreenSoft
import com.rfc.manager.logic.model.Contribuyente
import com.rfc.manager.logic.model.TipoPersona
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaPantalla(
    irAFormulario: () -> Unit,
    irADetalle: (Long) -> Unit,
    vm: ListaViewModel = koinViewModel()
) {
    val estado by vm.uiState.collectAsState()
    var borrarTarget by remember { mutableStateOf<Contribuyente?>(null) }

    borrarTarget?.let { reg ->
        AlertDialog(
            onDismissRequest = { borrarTarget = null },
            title = { Text("Confirmar eliminación", fontWeight = FontWeight.Bold) },
            text = {
                Text("¿Eliminar el registro de ${reg.etiqueta.ifBlank { "este contribuyente" }}?")
            },
            confirmButton = {
                Button(
                    onClick = { vm.eliminar(reg.id); borrarTarget = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                OutlinedButton(onClick = { borrarTarget = null }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Gestion De Contribuyentes", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Cream)
                        Text("Gestión de Contribuyentes", fontSize = 12.sp, color = Cream.copy(alpha = 0.7f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenDark)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = irAFormulario,
                containerColor = GreenMedium,
                contentColor = GreenDark,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo registro")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))


            OutlinedTextField(
                value = estado.busqueda,
                onValueChange = vm::buscar,
                placeholder = { Text("Buscar por nombre, RFC...", fontSize = 14.sp) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary)
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GreenMedium,
                    focusedLabelColor  = GreenMedium
                )
            )

            Spacer(Modifier.height(16.dp))


            Text(
                text = "${estado.registros.size} registro(s) encontrado(s)",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))

            when {
                estado.cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Cream)
                }
                estado.registros.isEmpty() -> PantallaVacia()
                else -> TablaContribuyentes(
                    registros = estado.registros,
                    alPresionar = irADetalle,
                    alEliminar  = { borrarTarget = it }
                )
            }
        }
    }
}

@Composable
private fun PantallaVacia() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("📋", fontSize = 48.sp)
            Text("Sin registros aún", fontWeight = FontWeight.Bold, fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary)
            Text("Presiona + para agregar un contribuyente",
                fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TablaContribuyentes(
    registros: List<Contribuyente>,
    alPresionar: (Long) -> Unit,
    alEliminar: (Contribuyente) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GreenMedium)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("#",       color = Cream, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(32.dp))
                Text("Nombre / Razón Social", color = Cream, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text("RFC",     color = Cream, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(110.dp))
                Text("Tipo",    color = Cream, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(80.dp))
                Spacer(Modifier.width(36.dp))
            }

            HorizontalDivider(color = Cream.copy(alpha = 0.3f))

            LazyColumn {
                itemsIndexed(registros, key = { _, r -> r.id }) { index, reg ->
                    val bg = if (index % 2 == 0) Color.White else GreenDark.copy(alpha = 0.03f)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bg)
                            .clickable { alPresionar(reg.id) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${index + 1}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(32.dp)
                        )
                        Text(
                            text = reg.etiqueta.ifBlank { "—" },
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = reg.rfc.ifBlank { "—" },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(110.dp)
                        )
                        Box(
                            modifier = Modifier
                                .width(80.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (reg.tipo == TipoPersona.FISICA)
                                        GreenMedium.copy(alpha = 0.12f)
                                    else com.rfc.manager.app.GreenSoft
                                )
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (reg.tipo == TipoPersona.FISICA) "Física" else "Moral",
                                fontSize = 11.sp,
                                color = if (reg.tipo == TipoPersona.FISICA) GreenMedium else GreenDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(
                            onClick = { alEliminar(reg) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (index < registros.lastIndex)
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                }
            }
        }
    }
}
