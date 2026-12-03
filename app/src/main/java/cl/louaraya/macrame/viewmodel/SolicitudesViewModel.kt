package cl.louaraya.macrame.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.louaraya.macrame.data.repository.SincronizadorRepository
import kotlinx.coroutines.launch

class SolicitudesViewModel(application: Application) : AndroidViewModel(application) {
    val sincronizador = SincronizadorRepository.get(application)
    val solicitudesFlow = sincronizador.solicitudesFlow
    val isSyncing = sincronizador.isSyncing
    val isOffline = sincronizador.isOffline

    fun crear(productoId: Int, unidades: Int, fecha: String, comentario: String,
        personalizada: Boolean, color: String, material: String, alTerminar: (String?) -> Unit) {
        viewModelScope.launch {
            val resultado = sincronizador.crearSolicitud(productoId, unidades, fecha, comentario, personalizada, color, material)
            alTerminar(if (resultado.isSuccess) null else resultado.exceptionOrNull()?.message ?: "Error al crear solicitud")
        }
    }
    fun cambiarEstado(id: String, nuevo: String, alTerminar: (String?) -> Unit) {
        viewModelScope.launch {
            val resultado = sincronizador.cambiarEstadoSolicitud(id, nuevo, "Estado actualizado desde la app")
            alTerminar(if (resultado.isSuccess) null else resultado.exceptionOrNull()?.message ?: "Error al cambiar estado")
        }
    }
    fun refrescar() { sincronizador.sincronizarTodo() }
}
