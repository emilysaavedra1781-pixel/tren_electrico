package com.example.trenpagodigital.core.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Registro : Screen("registro")
    object Home : Screen("home")
    object Recarga : Screen("recarga/{tarjetaId}") {
        fun createRoute(tarjetaId: String) = "recarga/$tarjetaId"
    }
    object Historial : Screen("historial/{tarjetaId}") {
        fun createRoute(tarjetaId: String) = "historial/$tarjetaId"
    }
    object Perfil : Screen("perfil")
    object Estaciones : Screen("estaciones")
    object Faq : Screen("faq")
    object Ayuda : Screen("ayuda")
}
