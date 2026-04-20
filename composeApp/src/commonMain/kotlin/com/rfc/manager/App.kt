package com.rfc.manager

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.rfc.manager.app.RFCManagerTheme
import com.rfc.manager.views.nav.RFCNavHost

@Composable
fun App() {
    RFCManagerTheme {
        val nav = rememberNavController()
        RFCNavHost(navController = nav)
    }
}
