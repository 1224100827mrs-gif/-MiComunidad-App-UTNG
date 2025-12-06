package mx.edu.utng.mrs.mycomunidad.presentacion.navegacion


sealed class Rutas(val ruta: String) {
    object Bienvenida : Rutas("bienvenida")
    object InicioSesion : Rutas("inicio_sesion")
    object Registro : Rutas("registro")
    object ListaReportes : Rutas("lista_reportes")
    object CrearReporte : Rutas("crear_reporte")
    object DetalleReporte : Rutas("detalle_reporte")
    object Mapa : Rutas("mapa")

    // Rutas de administrador
    object PanelAdministrador : Rutas("panel_administrador")
    object ValidacionReportes : Rutas("validacion_reportes")
    object GestionUsuarios : Rutas("gestion_usuarios")
    object ReportesAprobados : Rutas("reportes_aprobados")

    // Rutas de visitante
    object Visitante : Rutas("visitante")

    fun conArgumentos(vararg argumentos: String): String {
        return buildString {
            append(ruta)
            argumentos.forEach { arg ->
                append("/$arg")
            }
        }
    }

}
