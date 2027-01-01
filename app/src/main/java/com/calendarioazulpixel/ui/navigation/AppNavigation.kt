package com.calendarioazulpixel.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.calendarioazulpixel.ui.screens.*
import com.calendarioazulpixel.ui.screens.calendar.CalendarioScreen
import com.calendarioazulpixel.ui.screens.home.InicioScreen
import com.calendarioazulpixel.ui.screens.profile.PerfilScreen
import com.calendarioazulpixel.ui.screens.profile.TemasScreen
import com.calendarioazulpixel.ui.screens.profile.MiCuentaScreen
import com.calendarioazulpixel.ui.screens.profile.MisPreferenciasScreen
import com.calendarioazulpixel.ui.screens.profile.SeguridadScreen
import com.calendarioazulpixel.ui.screens.profile.AcercaDeScreen
import com.calendarioazulpixel.ui.screens.profile.CentroAtencionScreen
import com.calendarioazulpixel.ui.screens.profile.ContactarSoporteScreen
import com.calendarioazulpixel.ui.screens.profile.BuzonSugerenciasScreen
import com.calendarioazulpixel.ui.screens.profile.TamanoLetraPantallaScreen
import com.calendarioazulpixel.ui.screens.sos.*
import com.calendarioazulpixel.ui.screens.cuadrante.CuadranteZonaScreen
import com.calendarioazulpixel.ui.screens.shifts.MisTurnosScreen
import com.calendarioazulpixel.ui.theme.BluePrimary
import com.calendarioazulpixel.ui.theme.BlueSecondary

import com.calendarioazulpixel.ui.screens.ConfiguracionScreen
import com.calendarioazulpixel.ui.screens.AuthScreen
import com.google.firebase.auth.FirebaseAuth

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Auth : Screen("auth", "Autenticación")
    // Bottom Navigation Screens
    object Inicio : Screen("inicio", "Inicio", Icons.Default.Home)
    object Calendario : Screen("calendario", "Calendario", Icons.Default.DateRange)
    object Turnos : Screen("turnos", "Mis turnos", Icons.Default.List)
    object Perfil : Screen("perfil", "Mi perfil", Icons.Default.Person)
    
    // Otras pantallas secundarias (accesibles desde "Más")
    object Compensatorios : Screen("compensatorios", "Compensatorios")
    object Novedades : Screen("novedades", "Novedades")
    object Servicios : Screen("servicios", "Servicios")
    object Contactos : Screen("contactos", "Contactos")
    object Chats : Screen("chats", "Chats")
    object Alarmas : Screen("alarmas", "Alarma")
    object Clima : Screen("clima", "Clima")
    object Ayuda : Screen("ayuda", "Ayuda")
    object GestionInstitucional : Screen("gestion_institucional", "Gestión Institucional")
    object DesprendiblePago : Screen("desprendible_pago", "Desprendible de Pago")
    object DirectorioEstablecimientos : Screen("directorio_establecimientos", "Directorio de Establecimientos")
    object CuadranteZona : Screen("cuadrante_zona", "CAI en mi Zona")
    object MasOpciones : Screen("mas_opciones", "Más opciones")
    object Configuracion : Screen("configuracion", "Configuración")
    object TamanoLetraPantalla : Screen("tamano_letra_pantalla", "Tamaño de letra y pantalla")
    object Administracion : Screen("administracion", "Administración")
    object Permutas : Screen("permutas", "Permutas")
    object RegistroPermuta : Screen("registro_permuta", "Registro de Permuta")
    object PermutasDisponibles : Screen("permutas_disponibles", "Permutas Disponibles")
    object PermutasRegistradas : Screen("permutas_registradas", "Permutas Registradas")
    object MisConversaciones : Screen("mis_conversaciones", "Mis Conversaciones")
    object Chat : Screen("chat/{permutaId}/{creatorUid}/{origen}/{destino}/{fecha}/{info}", "Chat") {
        fun createRoute(permutaId: String, creatorUid: String, origen: String, destino: String, fecha: String, info: String): String {
            val encPermutaId = android.net.Uri.encode(permutaId)
            val encCreatorUid = android.net.Uri.encode(creatorUid)
            val encOrigen = android.net.Uri.encode(origen)
            val encDestino = android.net.Uri.encode(destino)
            val encFecha = android.net.Uri.encode(fecha)
            val encInfo = if (info.isBlank()) "sin_info" else android.net.Uri.encode(info)
            return "chat/$encPermutaId/$encCreatorUid/$encOrigen/$encDestino/$encFecha/$encInfo"
        }
    }
    
    // Pantallas del Módulo Mi Perfil
    object PersonalizarAccesos : Screen("personalizar_accesos", "Personalizar Accesos")
    object Temas : Screen("temas", "Temas")
    object MiCuenta : Screen("mi_cuenta", "Mi cuenta")
    object MisPreferencias : Screen("mis_preferencias", "Mis preferencias")
    object SeguridadProfile : Screen("seguridad_profile", "Seguridad")
    object AcercaDe : Screen("acerca_de", "Acerca de Turno Azul")
    object CentroAtencion : Screen("centro_atencion", "Centro de atención")
    object ContactarSoporte : Screen("contactar_soporte", "Contactar soporte")
    object BuzonSugerencias : Screen("buzon_sugerencias", "Buzón de sugerencias")
    object TemasPersonalizacion : Screen("temas_personalizacion", "Temas y personalización")

    // Pantallas del Módulo ACTIVAR RESPALDO
    object ConfiguracionSos : Screen("configuracion_sos", "ACTIVAR RESPALDO")
    object ContactosEmergenciaSos : Screen("contactos_emergencia_sos", "AGREGAR DESTINATARIOS DE RESPALDO")
    object MensajeSos : Screen("mensaje_sos", "Mensaje de emergencia")
    object MetodoEnvioSos : Screen("metodo_envio_sos", "Método de envío")
    object TamanoBotonSos : Screen("tamano_boton_sos", "Tamaño del botón RESPALDO")
    object ProbarSos : Screen("probar_sos", "Prueba de ACTIVAR RESPALDO")
    object ResultadoEmergenciaSos : Screen("resultado_emergencia_sos", "Resultado de ACTIVAR RESPALDO")

    object MapaEstablecimiento : Screen("mapa_establecimiento/{eronId}", "Mapa del Establecimiento")
    object AdminUbicaciones : Screen("admin_ubicaciones", "Administración de Ubicaciones")
}

val itemsNav = listOf(
    Screen.Inicio,
    Screen.Calendario,
    Screen.Turnos,
    Screen.Perfil
)

@Composable
fun AppNavigation(initialRoute: String? = null) {
    val navController = rememberNavController()
    val auth = remember { FirebaseAuth.getInstance() }
    
    // Si hay una ruta inicial desde una notificación, arrancamos ahí. Si no, usamos Inicio o Auth
    val startDestination = initialRoute ?: (if (auth.currentUser != null) Screen.Inicio.route else Screen.Auth.route)

    val bottomNavRoutes = remember { itemsNav.map { it.route } }

    val appColors = com.calendarioazulpixel.ui.theme.LocalAppColors.current

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            if (currentRoute in bottomNavRoutes) {
                NavigationBar(
                    containerColor = androidx.compose.ui.graphics.Color.White
                ) {
                    val currentDestination = navBackStackEntry?.destination

                    itemsNav.forEach { screen ->
                        NavigationBarItem(
                            icon = { screen.icon?.let { Icon(it, contentDescription = screen.title) } },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BluePrimary,
                                selectedTextColor = BluePrimary,
                                indicatorColor = BlueSecondary.copy(alpha = 0.2f),
                                unselectedIconColor = androidx.compose.ui.graphics.Color.Gray,
                                unselectedTextColor = androidx.compose.ui.graphics.Color.Gray
                            ),
                            onClick = {
                                navController.navigate(screen.route) {
                                    if (screen.route == Screen.Inicio.route) {
                                        // Si toca Inicio, limpiamos toda la pila de navegación para no apilar subpantallas
                                        popUpTo(Screen.Inicio.route) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                        // No restauramos estado para forzar una pantalla limpia
                                        restoreState = false
                                    } else {
                                        // Comportamiento normal para las demás pestañas
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Auth.route) {
                AuthScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.Inicio.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    }
                )
            }
            // Pantallas Principales
            composable(Screen.Inicio.route) { 
                InicioScreen(onNavigate = { ruta -> navController.navigate(ruta) }) 
            }
            composable(Screen.Calendario.route) { CalendarioScreen() }
            composable(Screen.Turnos.route) { 
                MisTurnosScreen(onNavigateToCalendar = { navController.navigate(Screen.Calendario.route) }) 
            }
            composable(Screen.Perfil.route) { 
                PerfilScreen(
                    onNavigateToMiCuenta = { navController.navigate(Screen.MiCuenta.route) },
                    onNavigateToMisPreferencias = { navController.navigate(Screen.MisPreferencias.route) },
                    onNavigateToSeguridad = { navController.navigate(Screen.SeguridadProfile.route) },
                    onNavigateToAcercaDe = { navController.navigate(Screen.AcercaDe.route) }
                ) 
            }
            
            // Pantallas Secundarias (Provisionales)
            composable(Screen.Compensatorios.route) { 
                com.calendarioazulpixel.ui.screens.CompensatoriosScreen(
                    onNavigateBack = { navController.popBackStack() }
                ) 
            }
            composable(Screen.Novedades.route) { NovedadesScreen(onNavigateBack = { navController.popBackStack() }) }
            composable(Screen.Servicios.route) { ServiciosScreen(onNavigateBack = { navController.popBackStack() }) }
            composable(Screen.Contactos.route) { ContactosScreen(onNavigateBack = { navController.popBackStack() }) }
            composable(Screen.Chats.route) { ChatsScreen(onNavigateBack = { navController.popBackStack() }) }
            composable(Screen.Alarmas.route) { 
                com.calendarioazulpixel.ui.screens.AlarmasScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToConfig = { tipoAlarma ->
                        navController.navigate("configurar_alarma/$tipoAlarma")
                    }
                ) 
            }
            
            composable(
                route = "configurar_alarma/{tipoAlarma}",
                arguments = listOf(navArgument("tipoAlarma") { type = NavType.StringType })
            ) { backStackEntry ->
                val tipoAlarma = backStackEntry.arguments?.getString("tipoAlarma") ?: "general"
                com.calendarioazulpixel.ui.screens.ConfigurarAlarmaScreen(
                    tipoAlarma = tipoAlarma,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToConfig = { target -> navController.navigate("configurar_alarma/$target") }
                )
            }
            composable(Screen.Clima.route) { ClimaScreen(onNavigateBack = { navController.popBackStack() }) }
            composable(Screen.Ayuda.route) { AyudaScreen(onNavigateBack = { navController.popBackStack() }) }
            composable(Screen.GestionInstitucional.route) { 
                GestionInstitucionalScreen(onNavigateBack = { navController.popBackStack() }) 
            }
            composable(Screen.DesprendiblePago.route) { 
                com.calendarioazulpixel.ui.screens.DesprendiblePagoScreen(onNavigateBack = { navController.popBackStack() }) 
            }
            composable(Screen.DirectorioEstablecimientos.route) { 
                com.calendarioazulpixel.ui.screens.DirectorioEstablecimientosScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToSearch = { query ->
                        val enc = android.net.Uri.encode(query)
                        navController.navigate("directorio_regional/$enc/busqueda")
                    },
                    onNavigateToRegional = { regional ->
                        val enc = android.net.Uri.encode(regional)
                        navController.navigate("directorio_regional/$enc/regional")
                    },
                    onNavigateToDepartamento = { depto ->
                        val enc = android.net.Uri.encode(depto)
                        navController.navigate("directorio_regional/$enc/departamento")
                    },
                    onNavigateToAdminUbicaciones = {
                        navController.navigate("admin_ubicaciones")
                    }
                ) 
            }
            composable(
                route = "directorio_regional/{tituloFiltro}/{tipoFiltro}",
                arguments = listOf(
                    navArgument("tituloFiltro") { type = NavType.StringType },
                    navArgument("tipoFiltro") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val tituloFiltro = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("tituloFiltro") ?: "", "UTF-8")
                val tipoFiltro = backStackEntry.arguments?.getString("tipoFiltro") ?: "regional"
                com.calendarioazulpixel.ui.screens.EstablecimientosPorRegionalScreen(
                    tituloFiltro = tituloFiltro,
                    tipoFiltro = tipoFiltro,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToFicha = { eronId ->
                        navController.navigate("ficha_establecimiento/$eronId")
                    }
                )
            }
            composable(
                route = "ficha_establecimiento/{eronId}",
                arguments = listOf(
                    navArgument("eronId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val eronId = backStackEntry.arguments?.getString("eronId") ?: ""
                com.calendarioazulpixel.ui.screens.FichaEstablecimientoScreen(
                    eronId = eronId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToMapa = { id ->
                        navController.navigate("mapa_establecimiento/$id")
                    }
                )
            }
            composable(
                route = "mapa_establecimiento/{eronId}",
                arguments = listOf(
                    navArgument("eronId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val eronId = backStackEntry.arguments?.getString("eronId") ?: ""
                com.calendarioazulpixel.ui.screens.MapaEstablecimientoScreen(
                    eronId = eronId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.MasOpciones.route) {
                com.calendarioazulpixel.ui.screens.home.MasOpcionesScreen(
                    onNavigate = { ruta -> navController.navigate(ruta) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Permutas.route) { com.calendarioazulpixel.ui.screens.PermutasScreen(onNavigate = { ruta -> navController.navigate(ruta) }, onNavigateBack = { navController.popBackStack() }) }
            composable(Screen.RegistroPermuta.route) { 
                com.calendarioazulpixel.ui.screens.RegistroPermutaScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDisponibles = { 
                        navController.navigate(Screen.PermutasDisponibles.route) {
                            popUpTo(Screen.Permutas.route)
                        }
                    }
                ) 
            }
            composable(Screen.PermutasDisponibles.route) { 
                com.calendarioazulpixel.ui.screens.PermutasDisponiblesScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToChat = { route -> navController.navigate(route) }
                )
            }
            composable(Screen.PermutasRegistradas.route) {
                com.calendarioazulpixel.ui.screens.PermutasRegistradasScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.MisConversaciones.route) {
                com.calendarioazulpixel.ui.screens.MisConversacionesScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToChat = { route -> navController.navigate(route) }
                )
            }
            composable(
                route = Screen.Chat.route,
                arguments = listOf(
                    navArgument("permutaId") { type = NavType.StringType },
                    navArgument("creatorUid") { type = NavType.StringType },
                    navArgument("origen") { type = NavType.StringType },
                    navArgument("destino") { type = NavType.StringType },
                    navArgument("fecha") { type = NavType.StringType },
                    navArgument("info") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val permutaId = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("permutaId") ?: "", "UTF-8")
                val creatorUid = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("creatorUid") ?: "", "UTF-8")
                val origen = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("origen") ?: "", "UTF-8")
                val destino = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("destino") ?: "", "UTF-8")
                val fecha = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("fecha") ?: "", "UTF-8")
                val infoRaw = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("info") ?: "", "UTF-8")
                val info = if (infoRaw == "sin_info") "" else infoRaw
                
                com.calendarioazulpixel.ui.screens.ChatScreen(
                    onNavigateBack = { navController.popBackStack() },
                    permutaId = permutaId,
                    creatorUid = creatorUid,
                    origen = origen,
                    destino = destino,
                    fecha = fecha,
                    info = info
                )
            }
            composable(Screen.Configuracion.route) { 
                ConfiguracionScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToTamanoLetraPantalla = { navController.navigate(Screen.TamanoLetraPantalla.route) }
                ) 
            }
            composable(Screen.TamanoLetraPantalla.route) {
                TamanoLetraPantallaScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Administracion.route) { 
                AdministracionScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigate = { route -> navController.navigate(route) }
                ) 
            }
            composable("admin_ubicaciones") {
                com.calendarioazulpixel.ui.screens.AdminUbicacionesScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            // Pantalla de configuración de accesos rápidos
            composable(Screen.PersonalizarAccesos.route) { 
                com.calendarioazulpixel.ui.screens.home.PersonalizarAccesosScreen(
                    onNavigateBack = { navController.popBackStack() }
                ) 
            }
            
            // Pantalla de Selección de Temas
            composable(Screen.Temas.route) {
                TemasScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.TemasPersonalizacion.route) {
                com.calendarioazulpixel.ui.screens.profile.TemasPersonalizacionScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Sub-pantallas del Módulo Mi Perfil
            composable(Screen.MiCuenta.route) {
                MiCuentaScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onSignOut = {
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.MisPreferencias.route) {
                MisPreferenciasScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToTemas = { navController.navigate(Screen.Temas.route) },
                    onNavigateToPersonalizarAccesos = { navController.navigate(Screen.PersonalizarAccesos.route) },
                    onNavigateToTemasPersonalizacion = { navController.navigate(Screen.TemasPersonalizacion.route) }
                )
            }

            composable(Screen.SeguridadProfile.route) {
                SeguridadScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AcercaDe.route) {
                AcercaDeScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCentroAtencion = { navController.navigate(Screen.CentroAtencion.route) }
                )
            }

            composable(Screen.CentroAtencion.route) {
                CentroAtencionScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToContactarSoporte = { navController.navigate(Screen.ContactarSoporte.route) },
                    onNavigateToBuzonSugerencias = { navController.navigate(Screen.BuzonSugerencias.route) }
                )
            }

            composable(Screen.ContactarSoporte.route) {
                ContactarSoporteScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.BuzonSugerencias.route) {
                BuzonSugerenciasScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // CONTACTOS DE EMERGENCIA UNIFICADO
            composable(Screen.ConfiguracionSos.route) {
                com.calendarioazulpixel.ui.screens.sos.ContactosEmergenciaScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ContactosEmergenciaSos.route) {
                com.calendarioazulpixel.ui.screens.sos.ContactosEmergenciaScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.MensajeSos.route) {
                MensajeSosScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.MetodoEnvioSos.route) {
                MetodoEnvioSosScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.TamanoBotonSos.route) {
                TamanoBotonSosScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ProbarSos.route) {
                ProbarSosScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ResultadoEmergenciaSos.route) {
                ResultadoEmergenciaSosScreen(
                    locationResult = com.calendarioazulpixel.util.SosManager.lastLocationResult,
                    dispatchResultsList = com.calendarioazulpixel.util.SosManager.lastDispatchResults,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // PANTALLA CAI EN MI ZONA
            composable(Screen.CuadranteZona.route) {
                CuadranteZonaScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
