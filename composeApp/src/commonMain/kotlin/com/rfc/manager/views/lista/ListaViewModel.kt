package com.rfc.manager.views.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rfc.manager.logic.model.Contribuyente
import com.rfc.manager.logic.repository.RegistroRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ListaUiState(
    val registros: List<Contribuyente> = emptyList(),
    val busqueda: String = "",
    val cargando: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class ListaViewModel(private val repo: RegistroRepository) : ViewModel() {

    private val _busqueda = MutableStateFlow("")

    val uiState: StateFlow<ListaUiState> = _busqueda
        .debounce(300)
        .flatMapLatest { q -> if (q.isBlank()) repo.listar() else repo.buscar(q) }
        .combine(_busqueda) { lista, q ->
            ListaUiState(registros = lista, busqueda = q, cargando = false)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ListaUiState())

    fun buscar(q: String) { _busqueda.value = q }

    fun eliminar(id: Long) = viewModelScope.launch { repo.eliminar(id) }
}
