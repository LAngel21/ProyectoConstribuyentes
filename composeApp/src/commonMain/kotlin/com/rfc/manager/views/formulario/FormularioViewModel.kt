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
    val municipios: List<Municipio> = emptyList(),

    val errores: Map<String, String> = emptyMap()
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

    fun setTipo(v: TipoPersona)       = upd { copy(tipo = v, errores = emptyMap()) }
    fun setCurp(v: String)             = upd { copy(curp = v.uppercase(), errores = errores - "curp") }
    fun setNombre(v: String)           = upd { copy(nombreCompleto = v, errores = errores - "nombre") }
    fun setFechaNac(v: String)         = upd { copy(fechaNacimiento = v, errores = errores - "fechaNac") }
    fun setCorreo(v: String)           = upd { copy(correo = v, errores = errores - "correo") }
    fun setTelefono(v: String)         = upd { copy(telefono = v.filter { it.isDigit() }, errores = errores - "telefono") }
    fun setRazonSocial(v: String)      = upd { copy(razonSocial = v.uppercase(), errores = errores - "razonSocial") }
    fun setFechaConst(v: String)       = upd { copy(fechaConstitucion = v, errores = errores - "fechaConst") }
    fun setRfcRep(v: String)           = upd { copy(rfcRepresentante = v.uppercase(), errores = errores - "rfcRep") }
    fun setRfcSocios(v: String)        = upd { copy(rfcSocios = v.uppercase()) }
    fun setNumEscritura(v: String)     = upd { copy(numEscritura = v) }
    fun setRegCapital(v: String)       = upd { copy(regimenCapital = v, errores = errores - "regCapital") }
    fun setRfc(v: String)              = upd { copy(rfc = v.uppercase(), errores = errores - "rfc") }
    fun setActividad(v: String)        = upd { copy(actividad = v, errores = errores - "actividad") }
    fun setRegFiscal(v: String)        = upd { copy(regimenFiscal = v, errores = errores - "regFiscal") }
    fun setCp(v: String)               = upd { copy(cp = v.filter { it.isDigit() }.take(5), errores = errores - "cp") }
    fun setLocalidad(v: String)        = upd { copy(localidad = v) }
    fun setColonia(v: String)          = upd { copy(colonia = v) }
    fun setTipoVialidad(v: String)     = upd { copy(tipoVialidad = v, errores = errores - "tipoVialidad") }
    fun setVialidad(v: String)         = upd { copy(vialidad = v, errores = errores - "vialidad") }
    fun setNumExt(v: String)           = upd { copy(numExt = v, errores = errores - "numExt") }
    fun setNumInt(v: String)           = upd { copy(numInt = v) }
    fun setCalle1(v: String)           = upd { copy(calle1 = v) }
    fun setCalle2(v: String)           = upd { copy(calle2 = v) }
    fun setReferencia(v: String)       = upd { copy(referencia = v) }
    fun setCaracteristicas(v: String)  = upd { copy(caracteristicas = v) }

    fun setEstado(e: Estado?) {
        _estadoId.value = e?.id
        upd { copy(estadoSel = e, municipioSel = null, errores = errores - "estado") }
    }
    fun setMunicipio(m: Municipio?) = upd { copy(municipioSel = m, errores = errores - "municipio") }

    fun guardar() {
        val errores = validar()
        if (errores.isNotEmpty()) {
            upd { copy(errores = errores) }
            return
        }
        viewModelScope.launch {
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
    }

    private fun validar(): Map<String, String> {
        val s = _state.value
        val e = mutableMapOf<String, String>()

        if (s.tipo == TipoPersona.FISICA) {
            if (s.curp.isBlank())
                e["curp"] = "La CURP es obligatoria"
            else if (!Regex("^[A-Z]{4}[0-9]{6}[HM][A-Z]{5}[A-Z0-9]{2}$").matches(s.curp))
                e["curp"] = "Formato inválido. Ej: VECJ880326HMCRZB04"

            if (s.nombreCompleto.isBlank())
                e["nombre"] = "El nombre es obligatorio"
            else if (s.nombreCompleto.trim().split(" ").size < 2)
                e["nombre"] = "Ingresa nombre(s) y al menos un apellido"

            if (s.fechaNacimiento.isBlank())
                e["fechaNac"] = "La fecha de nacimiento es obligatoria"
            else if (!Regex("^\\d{2}/\\d{2}/\\d{4}$").matches(s.fechaNacimiento))
                e["fechaNac"] = "Formato inválido. Usa DD/MM/AAAA"

            if (s.correo.isNotBlank() && !Regex("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$").matches(s.correo))
                e["correo"] = "Correo inválido. Ej: nombre@dominio.com"

            if (s.telefono.isNotBlank() && s.telefono.length != 10)
                e["telefono"] = "El teléfono debe tener exactamente 10 dígitos"
        }

        if (s.tipo == TipoPersona.MORAL) {
            if (s.razonSocial.isBlank())
                e["razonSocial"] = "La razón social es obligatoria"

            if (s.fechaConstitucion.isNotBlank() && !Regex("^\\d{2}/\\d{2}/\\d{4}$").matches(s.fechaConstitucion))
                e["fechaConst"] = "Formato inválido. Usa DD/MM/AAAA"

            if (s.rfcRepresentante.isNotBlank() && !Regex("^[A-Z]{4}[0-9]{6}[A-Z0-9]{3}$").matches(s.rfcRepresentante))
                e["rfcRep"] = "RFC inválido. Ej: VECJ880326XXX"

            if (s.regimenCapital.isBlank())
                e["regCapital"] = "Selecciona el régimen de capital"
        }

        if (s.rfc.isBlank()) {
            e["rfc"] = "El RFC es obligatorio"
        } else {
            val rfcFisica = Regex("^[A-Z]{4}[0-9]{6}[A-Z0-9]{3}$")
            val rfcMoral  = Regex("^[A-Z]{3}[0-9]{6}[A-Z0-9]{3}$")
            val valido = if (s.tipo == TipoPersona.FISICA) rfcFisica.matches(s.rfc) else rfcMoral.matches(s.rfc)
            if (!valido) {
                e["rfc"] = if (s.tipo == TipoPersona.FISICA)
                    "RFC inválido. Ej: VECJ880326XXX (13 caracteres)"
                else
                    "RFC inválido. Ej: SAT850101XXX (12 caracteres)"
            }
        }

        if (s.actividad.isBlank())
            e["actividad"] = "Selecciona una actividad económica"

        if (s.regimenFiscal.isBlank())
            e["regFiscal"] = "Selecciona el régimen fiscal"

        if (s.cp.isNotBlank() && s.cp.length != 5)
            e["cp"] = "El código postal debe tener 5 dígitos"

        if (s.estadoSel == null)
            e["estado"] = "Selecciona un estado"

        if (s.estadoSel != null && s.municipioSel == null)
            e["municipio"] = "Selecciona un municipio"

        if (s.tipoVialidad.isBlank())
            e["tipoVialidad"] = "Selecciona el tipo de vialidad"

        if (s.vialidad.isBlank())
            e["vialidad"] = "El nombre de la vialidad es obligatorio"

        if (s.numExt.isBlank())
            e["numExt"] = "El número exterior es obligatorio"

        return e
    }

    private fun upd(block: FormularioUiState.() -> FormularioUiState) {
        _state.value = _state.value.block()
    }
}
