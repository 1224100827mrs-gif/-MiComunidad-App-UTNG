package mx.edu.utng.mrs.mycomunidad.di


import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import mx.edu.utng.mrs.mycomunidad.servicios.ServicioUbicacionManager
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ModuloUbicacion {

    @Provides
    @Singleton
    fun proporcionarServicioUbicacionManager(
        @ApplicationContext context: Context
    ): ServicioUbicacionManager {
        return ServicioUbicacionManager(context)
    }
}