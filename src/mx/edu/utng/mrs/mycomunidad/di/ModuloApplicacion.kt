package mx.edu.utng.mrs.mycomunidad.di

import android.app.Application
import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import mx.edu.utng.mrs.mycomunidad.datos.fuente_datos.ServicioFirebase
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioComentarios
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioNotificaciones
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import mx.edu.utng.mrs.mycomunidad.servicios.AdministradorNotificaciones
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ModuloAplicacion {

    @Provides
    @Singleton
    fun proporcionarContext(application: Application): Context {
        return application.applicationContext
    }

    @Provides
    @Singleton
    fun proporcionarFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun proporcionarServicioFirebase(
        @ApplicationContext context: Context
    ): ServicioFirebase {
        return ServicioFirebase(context)
    }

    @Provides
    @Singleton
    fun proporcionarRepositorioComentarios(): RepositorioComentarios {
        return RepositorioComentarios()
    }

    @Provides
    @Singleton
    fun proporcionarRepositorioNotificaciones(): RepositorioNotificaciones {
        return RepositorioNotificaciones()
    }

    @Provides
    @Singleton
    fun proporcionarAdministradorNotificaciones(): AdministradorNotificaciones {
        return AdministradorNotificaciones()
    }

    @Provides
    @Singleton
    fun proporcionarRepositorioReportes(
        servicioFirebase: ServicioFirebase
    ): RepositorioReportes {
        return RepositorioReportes(servicioFirebase)
    }
}