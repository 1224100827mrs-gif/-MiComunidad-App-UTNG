package mx.edu.utng.mrs.mycomunidad.utilidades

import java.util.concurrent.TimeUnit

object FormateadorTiempo {

    fun obtenerTiempoTranscurrido(tiempoMillis: Long): String {
        val ahora = System.currentTimeMillis()
        val diferencia = ahora - tiempoMillis

        return when {
            diferencia < TimeUnit.MINUTES.toMillis(1) -> "Hace un momento"
            diferencia < TimeUnit.HOURS.toMillis(1) -> {
                val minutos = TimeUnit.MILLISECONDS.toMinutes(diferencia)
                "Hace $minutos minuto${if (minutos > 1) "s" else ""}"
            }
            diferencia < TimeUnit.DAYS.toMillis(1) -> {
                val horas = TimeUnit.MILLISECONDS.toHours(diferencia)
                "Hace $horas hora${if (horas > 1) "s" else ""}"
            }
            diferencia < TimeUnit.DAYS.toMillis(7) -> {
                val dias = TimeUnit.MILLISECONDS.toDays(diferencia)
                "Hace $dias día${if (dias > 1) "s" else ""}"
            }
            else -> "Hace más de una semana"
        }
    }
}