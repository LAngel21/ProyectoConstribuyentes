package com.rfc.manager.views.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.rfc.manager.views.detalle.DetallePantalla
import com.rfc.manager.views.formulario.FormularioPantalla
import com.rfc.manager.views.lista.ListaPantalla

@Composable
fun RFCNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Ruta.Lista.path) {

        composable(Ruta.Lista.path) {
            ListaPantalla(
                irAFormulario = { navController.navigate(Ruta.Formulario.ir()) },
                irADetalle    = { id -> navController.navigate(Ruta.Detalle.ir(id)) }
            )
        }

        composable(Ruta.Formulario.path, Ruta.Formulario.args) { back ->
            val id = back.arguments?.getLong("id")?.takeIf { it != -1L }
            FormularioPantalla(
                registroId  = id,
                irAtras     = { navController.popBackStack() }
            )
        }

        composable(Ruta.Detalle.path, Ruta.Detalle.args) { back ->
            val id = back.arguments?.getLong("id") ?: return@composable
            DetallePantalla(
                registroId  = id,
                irAtras     = { navController.popBackStack() },
                irAEditar   = { navController.navigate(Ruta.Formulario.ir(id)) }
            )
        }
    }
}
