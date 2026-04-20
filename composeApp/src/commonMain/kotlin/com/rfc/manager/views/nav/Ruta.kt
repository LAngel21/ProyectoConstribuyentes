package com.rfc.manager.views.nav

import androidx.navigation.NavType
import androidx.navigation.navArgument

sealed class Ruta(val path: String) {
    object Lista : Ruta("lista")
    object Formulario : Ruta("formulario?id={id}") {
        fun ir(id: Long? = null) = if (id != null) "formulario?id=$id" else "formulario"
        val args = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
    }
    object Detalle : Ruta("detalle/{id}") {
        fun ir(id: Long) = "detalle/$id"
        val args = listOf(navArgument("id") { type = NavType.LongType })
    }
}
