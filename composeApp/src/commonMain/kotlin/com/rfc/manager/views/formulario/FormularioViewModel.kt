package com.rfc.manager.views.formulario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rfc.manager.logic.model.*
import com.rfc.manager.logic.repository.EstadoRepository
import com.rfc.manager.logic.repository.MunicipioRepository
import com.rfc.manager.logic.repository.RegistroRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FormularioUiState(
    val esEdicion: Boolean = false,
    val guardado: Boolean = false,
    val tipo: TipoPersona = TipoPersona.FISICA,

    val curp: String = "", val nombreCompleto: String = "",
    val fechaNacimiento: String = "", val correo: String = "", val telefono: String = "",

    val razonSocial: String = "", val fechaConstitucion: String = "",
    val rfcRepresentante: String = "", val rfcSocios: String = "",
    val numEscritura: String = "", val regimenCapital: String = "",

    val rfc: String = "", val actividad: String = "", val regimenFiscal: String = "",

    val cp: String = "", val estadoSel: Estado? = null, val municipioSel: Municipio? = null,
    val localidad: String = "", val colonia: String = "", val tipoVialidad: String = "",
    val vialidad: String = "", val numExt: String = "", val numInt: String = "",
    val calle1: String = "", val calle2: String = "",
    val referencia: String = "", val caracteristicas: String = "",

    val estados: List<Estado> = emptyList(),
    val municipios: List<Municipio> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class FormularioViewModel(
    private val registroRepo: RegistroRepository,
    private val estadoRepo: EstadoRepository,
    private val municipioRepo: MunicipioRepository,
    private val registroId: Long?
) : ViewModel() {

    private val _state = MutableStateFlow(FormularioUiState(esEdicion = registroId != null))
    val uiState: StateFlow<FormularioUiState> = _state

    private val _estadoId = MutableStateFlow<Long?>(null)

    init {
        viewModelScope.launch {
            estadoRepo.listar().collect { _state.value = _state.value.copy(estados = it) }
        }
        viewModelScope.launch {
            _estadoId.flatMapLatest { id ->
                if (id != null) municipioRepo.porEstado(id) else flowOf(emptyList())
            }.collect { _state.value = _state.value.copy(municipios = it) }
        }
        if (registroId != null) {
            viewModelScope.launch {
                val c = registroRepo.obtener(registroId) ?: return@launch
                val estado = c.estadoId?.let { estadoRepo.obtener(it) }
                val municipio = c.municipioId?.let { municipioRepo.obtener(it) }
                _estadoId.value = estado?.id
                _state.value = _state.value.copy(
                    tipo = c.tipo, curp = c.curp, nombreCompleto = c.nombreCompleto,
                    fechaNacimiento = c.fechaNacimiento, correo = c.correo, telefono = c.telefono,
                    razonSocial = c.razonSocial, fechaConstitucion = c.fechaConstitucion,
                    rfcRepresentante = c.rfcRepresentante, rfcSocios = c.rfcSocios,
                    numEscritura = c.numEscritura, regimenCapital = c.regimenCapital,
                    rfc = c.rfc, actividad = c.actividad, regimenFiscal = c.regimenFiscal,
                    cp = c.cp, estadoSel = estado, municipioSel = municipio,
                    localidad = c.localidad, colonia = c.colonia,
                    tipoVialidad = c.tipoVialidad, vialidad = c.vialidad,
                    numExt = c.numExt, numInt = c.numInt,
                    calle1 = c.calle1, calle2 = c.calle2,
                    referencia = c.referencia, caracteristicas = c.caracteristicas
                )
            }
        }
    }

    fun setTipo(v: TipoPersona)  = upd { copy(tipo = v) }
    fun setCurp(v: String)        = upd { copy(curp = v) }
    fun setNombre(v: String)      = upd { copy(nombreCompleto = v) }
    fun setFechaNac(v: String)    = upd { copy(fechaNacimiento = v) }
    fun setCorreo(v: String)      = upd { copy(correo = v) }
    fun setTelefono(v: String)    = upd { copy(telefono = v) }
    fun setRazonSocial(v: String) = upd { copy(razonSocial = v) }
    fun setFechaConst(v: String)  = upd { copy(fechaConstitucion = v) }
    fun setRfcRep(v: String)      = upd { copy(rfcRepresentante = v) }
    fun setRfcSocios(v: String)   = upd { copy(rfcSocios = v) }
    fun setNumEscritura(v: String)= upd { copy(numEscritura = v) }
    fun setRegCapital(v: String)  = upd { copy(regimenCapital = v) }
    fun setRfc(v: String)         = upd { copy(rfc = v) }
    fun setActividad(v: String)   = upd { copy(actividad = v) }
    fun setRegFiscal(v: String)   = upd { copy(regimenFiscal = v) }
    fun setCp(v: String)          = upd { copy(cp = v) }
    fun setLocalidad(v: String)   = upd { copy(localidad = v) }
    fun setColonia(v: String)     = upd { copy(colonia = v) }
    fun setTipoVialidad(v: String)= upd { copy(tipoVialidad = v) }
    fun setVialidad(v: String)    = upd { copy(vialidad = v) }
    fun setNumExt(v: String)      = upd { copy(numExt = v) }
    fun setNumInt(v: String)      = upd { copy(numInt = v) }
    fun setCalle1(v: String)      = upd { copy(calle1 = v) }
    fun setCalle2(v: String)      = upd { copy(calle2 = v) }
    fun setReferencia(v: String)  = upd { copy(referencia = v) }
    fun setCaracteristicas(v: String) = upd { copy(caracteristicas = v) }

    fun setEstado(e: Estado?) {
        _estadoId.value = e?.id
        upd { copy(estadoSel = e, municipioSel = null) }
    }
    fun setMunicipio(m: Municipio?) = upd { copy(municipioSel = m) }

    fun guardar() = viewModelScope.launch {
        val s = _state.value
        val c = Contribuyente(
            id = registroId ?: 0L, tipo = s.tipo,
            curp = s.curp, nombreCompleto = s.nombreCompleto,
            fechaNacimiento = s.fechaNacimiento, correo = s.correo, telefono = s.telefono,
            razonSocial = s.razonSocial, fechaConstitucion = s.fechaConstitucion,
            rfcRepresentante = s.rfcRepresentante, rfcSocios = s.rfcSocios,
            numEscritura = s.numEscritura, regimenCapital = s.regimenCapital,
            rfc = s.rfc, actividad = s.actividad, regimenFiscal = s.regimenFiscal,
            cp = s.cp, estadoId = s.estadoSel?.id, municipioId = s.municipioSel?.id,
            localidad = s.localidad, colonia = s.colonia,
            tipoVialidad = s.tipoVialidad, vialidad = s.vialidad,
            numExt = s.numExt, numInt = s.numInt, calle1 = s.calle1, calle2 = s.calle2,
            referencia = s.referencia, caracteristicas = s.caracteristicas
        )
        if (s.esEdicion) registroRepo.actualizar(c) else registroRepo.guardar(c)
        upd { copy(guardado = true) }
    }

    private fun upd(block: FormularioUiState.() -> FormularioUiState) {
        _state.value = _state.value.block()
    }
}
