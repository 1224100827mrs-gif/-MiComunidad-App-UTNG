package mx.edu.utng.mrs.mycomunidad.presentacion.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import mx.edu.utng.mrs.mycomunidad.datos.modelo.RolUsuario
import mx.edu.utng.mrs.mycomunidad.presentacion.pantallas.*
import mx.edu.utng.mrs.mycomunidad.presentacion.pantallas.administrador.PantallaGestionUsuarios
import mx.edu.utng.mrs.mycomunidad.presentacion.pantallas.administrador.PantallaPanelAdministrador
import mx.edu.utng.mrs.mycomunidad.presentacion.pantallas.administrador.PantallaPerfilAdministrador
import mx.edu.utng.mrs.mycomunidad.presentacion.pantallas.administrador.PantallaReportesAprobados
import mx.edu.utng.mrs.mycomunidad.presentacion.pantallas.administrador.PantallaValidacionReportes
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelAutenticacion
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelEditarReporte
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelMisReportes
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelReportes

@Composable
fun NavegacionPrincipal(
    navController: NavHostController,
    viewModelAutenticacion: ViewModelAutenticacion = hiltViewModel()
) {
    val estadoSesion by viewModelAutenticacion.haySesionActiva.collectAsState()
    val usuarioActual by viewModelAutenticacion.usuarioActual.collectAsState()

    LaunchedEffect(estadoSesion) {
        if (!estadoSesion) {
            navController.navigate("visitante") {
                popUpTo(0)
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (estadoSesion) "principal" else "visitante"
    ) {

        composable("visitante") {
            PantallaBienvenida(
                onIniciarSesion = { navController.navigate("login") },
                onRegistrarse = { navController.navigate("registro") },
                onEntrarComoVisitante = { navController.navigate("mapa_publico") }
            )
        }

        composable("login") {
            PantallaInicioSesion(
                onInicioSesionExitoso = {
                    navController.navigate("principal") { popUpTo(0) }
                },
                onNavegarAPanelAdmin = {
                    navController.navigate("panel_administrador") { popUpTo(0) }
                },
                onNavegarAtras = { navController.popBackStack() },
                viewModel = viewModelAutenticacion
            )
        }

        composable("registro") {
            PantallaRegistro(
                onRegistroExitoso = {
                    navController.navigate("principal") { popUpTo(0) }
                },
                onNavegarAtras = { navController.popBackStack() },
                viewModel = viewModelAutenticacion
            )
        }

        composable("mapa_publico") {
            PantallaMapaPublico(
                onNavegarAtras = { navController.popBackStack() }
            )
        }

        composable("principal") {
            PantallaPrincipal(
                onCerrarSesion = {
                    viewModelAutenticacion.cerrarSesion()
                    navController.navigate("visitante") { popUpTo(0) }
                },
                onNavegarACrearReporte = { navController.navigate("crear_reporte") },
                onNavegarAMapa = { navController.navigate("mapa") },
                onNavegarAMisReportes = { navController.navigate("mis_reportes") },
                onNavegarAReportesComunidad = { navController.navigate("reportes_comunidad") },
                onNavegarAValidacion = { navController.navigate("validacion_reportes") },
                onNavegarAPerfil = { navController.navigate("perfil") },
                onNavegarANotificaciones = { navController.navigate("notificaciones") },
                onNavegarAEstadisticas = { navController.navigate("estadisticas") },
                esAdministrador = usuarioActual?.rol == RolUsuario.ADMINISTRADOR
            )
        }

        composable("notificaciones") {
            PantallaNotificaciones(
                onNavegarAtras = { navController.popBackStack() }
            )
        }

        composable("perfil") {
            PantallaPerfil(
                navController = navController
            )
        }

        // ================ NUEVA RUTA: ELIMINACIÓN DE CUENTA ================
        composable("eliminar_cuenta") {
            PantallaEliminarCuentaSimple(
                navController = navController
            )
        }
        // ================ FIN NUEVA RUTA ================

        composable("crear_reporte") {
            PantallaCrearReporte(
                navController = navController,
                onReporteCreado = {
                    navController.popBackStack()
                },
                onNavegarAtras = { navController.popBackStack() }
            )
        }

        composable(
            route = "editar_reporte/{reporteId}",
            arguments = listOf(navArgument("reporteId") { type = NavType.StringType })
        ) { backStackEntry ->
            val reporteId = backStackEntry.arguments?.getString("reporteId") ?: ""
            val viewModelEditarReporte: ViewModelEditarReporte = hiltViewModel()

            PantallaEditarReporte(
                reporteId = reporteId,
                onNavegarAtras = { navController.popBackStack() },
                onEdicionCompletada = {
                    navController.popBackStack()
                },
                viewModel = viewModelEditarReporte
            )
        }

        composable("mapa") {
            PantallaMapa(
                onNavegarAtras = { navController.popBackStack() },
                onNavegarADetalleReporte = { reporteId ->
                    navController.navigate("detalle_reporte/$reporteId")
                }
            )
        }

        composable("mis_reportes") {
            val viewModelMisReportes: ViewModelMisReportes = hiltViewModel()
            PantallaMisReportes(
                onNavegarAtras = { navController.popBackStack() },
                onNavegarACrearReporte = { navController.navigate("crear_reporte") },
                onNavegarADetalleReporte = { reporteId ->
                    navController.navigate("detalle_reporte/$reporteId")
                },
                onNavegarAEditarReporte = { reporteId ->
                    navController.navigate("editar_reporte/$reporteId")
                },
                viewModel = viewModelMisReportes
            )
        }

        composable("reportes_comunidad") {
            val viewModelReportes: ViewModelReportes = hiltViewModel()
            PantallaListaReportes(
                onNavegarACrearReporte = { navController.navigate("crear_reporte") },
                onNavegarADetalleReporte = { reporteId ->
                    navController.navigate("detalle_reporte/$reporteId")
                },
                onNavegarAEditarReporte = { reporteId ->
                    navController.navigate("editar_reporte/$reporteId")
                },
                onNavegarAtras = { navController.popBackStack() },
                viewModel = viewModelReportes
            )
        }

        composable(
            route = "detalle_reporte/{reporteId}",
            arguments = listOf(navArgument("reporteId") { type = NavType.StringType })
        ) { backStackEntry ->
            val reporteId = backStackEntry.arguments?.getString("reporteId") ?: ""
            PantallaDetalleReporte(
                reporteId = reporteId,
                onNavegarAtras = { navController.popBackStack() },
                onNavegarAEditarReporte = { reporteIdEditar ->
                    navController.navigate("editar_reporte/$reporteIdEditar")
                }
            )
        }

        composable("seleccion_ubicacion") {
            PantallaSeleccionUbicacionCompleta(
                navController = navController,
                onUbicacionSeleccionada = { ubicacion ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        "ubicacion_seleccionada",
                        ubicacion
                    )
                    navController.popBackStack()
                },
                onCancelar = { navController.popBackStack() }
            )
        }

        composable("input_coordenadas") {
            PantallaInputCoordenadas(
                onCoordenadasConfirmadas = { coordenadas ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        "ubicacion_seleccionada",
                        coordenadas
                    )
                    navController.popBackStack()
                },
                onCancelar = { navController.popBackStack() }
            )
        }

        composable("panel_administrador") {
            PantallaPanelAdministrador(
                onNavegarAValidacion = { navController.navigate("validacion_reportes") },
                onNavegarAGestionUsuarios = { navController.navigate("gestion_usuarios") },
                onNavegarAReportesAprobados = { navController.navigate("reportes_aprobados") },
                onNavegarAEstadisticas = { navController.navigate("estadisticas") },
                onNavegarAPerfil = { navController.navigate("perfil_administrador") },
                onCerrarSesion = {
                    viewModelAutenticacion.cerrarSesion()
                    navController.navigate("visitante") { popUpTo(0) }
                }
            )
        }

        composable("perfil_administrador") {
            PantallaPerfilAdministrador(
                onVolver = { navController.popBackStack() }
            )
        }

        composable("validacion_reportes") {
            PantallaValidacionReportes(
                onNavegarAtras = { navController.popBackStack() },
                onNavegarADetalleReporte = { reporteId ->
                    navController.navigate("detalle_reporte/$reporteId")
                }
            )
        }

        composable("gestion_usuarios") {
            PantallaGestionUsuarios(
                onNavegarAtras = { navController.popBackStack() }
            )
        }

        composable("reportes_aprobados") {
            PantallaReportesAprobados(
                onNavegarAtras = { navController.popBackStack() },
                onNavegarADetalleReporte = { reporteId ->
                    navController.navigate("detalle_reporte/$reporteId")
                }
            )
        }

        composable("estadisticas") {
            PantallaEstadisticas(
                onNavegarAtras = { navController.popBackStack() }
            )
        }
    }
}