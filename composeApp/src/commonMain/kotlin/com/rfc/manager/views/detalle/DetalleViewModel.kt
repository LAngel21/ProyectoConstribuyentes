package com.rfc.manager.views.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rfc.manager.logic.model.Contribuyente
import com.rfc.manager.logic.repository.RegistroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class DetalleUiState(
    val registro: Contribuyente? = null,
    val cargando: Boolean = true,
    val confirmarBorrar: Boolean = false
)

class DetalleViewModel(
    private val repo: RegistroRepository,
    private val registroId: Long
) : ViewModel() {

    private val _state = MutableStateFlow(DetalleUiState())
    val uiState: StateFlow<DetalleUiState> = _state

    init { cargar() }

    private fun cargar() = viewModelScope.launch {
        _state.value = DetalleUiState(registro = repo.obtener(registroId), cargando = false)
    }

    fun mostrarConfirmacion() = _state.value.let { _state.value = it.copy(confirmarBorrar = true) }
    fun ocultarConfirmacion() = _state.value.let { _state.value = it.copy(confirmarBorrar = false) }

    fun eliminar(onListo: () -> Unit) = viewModelScope.launch {
        repo.eliminar(registroId)
        onListo()
    }
}
