package com.rfc.manager.database

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.rfc.manager.logic.model.Contribuyente
import com.rfc.manager.logic.model.Estado
import com.rfc.manager.logic.model.Municipio
import com.rfc.manager.logic.model.TipoPersona
import com.rfc.manager.logic.repository.EstadoRepository
import com.rfc.manager.logic.repository.MunicipioRepository
import com.rfc.manager.logic.repository.RegistroRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.rfc.manager.database.Estado as DbEstado
import com.rfc.manager.database.Municipio as DbMunicipio
import com.rfc.manager.database.Contribuyente as DbContribuyente

private fun DbEstado.toDomain() = Estado(id, nombre, clave)
private fun DbMunicipio.toDomain() = Municipio(id, nombre, estadoId)
private fun DbContribuyente.toDomain() = Contribuyente(
    id = id, tipo = TipoPersona.valueOf(tipo),
    curp = curp ?: "", nombreCompleto = nombreCompleto ?: "",
    fechaNacimiento = fechaNacimiento ?: "", correo = correo ?: "", telefono = telefono ?: "",
    razonSocial = razonSocial ?: "", fechaConstitucion = fechaConstitucion ?: "",
    rfcRepresentante = rfcRepresentante ?: "", rfcSocios = rfcSocios ?: "",
    numEscritura = numEscritura ?: "", regimenCapital = regimenCapital ?: "",
    rfc = rfc ?: "", actividad = actividad ?: "", regimenFiscal = regimenFiscal ?: "",
    cp = cp ?: "", estadoId = estadoId, municipioId = municipioId,
    localidad = localidad ?: "", colonia = colonia ?: "",
    tipoVialidad = tipoVialidad ?: "", vialidad = vialidad ?: "",
    numExt = numExt ?: "", numInt = numInt ?: "",
    calle1 = calle1 ?: "", calle2 = calle2 ?: "",
    referencia = referencia ?: "", caracteristicas = caracteristicas ?: ""
)

class EstadoRepositoryImpl(private val db: RFCDatabase) : EstadoRepository {
    override fun listar(): Flow<List<Estado>> =
        db.estadoQueries.getAll().asFlow().mapToList(Dispatchers.Default).map { it.map { e -> e.toDomain() } }
    override suspend fun obtener(id: Long) =
        db.estadoQueries.getById(id).executeAsOneOrNull()?.toDomain()
}

class MunicipioRepositoryImpl(private val db: RFCDatabase) : MunicipioRepository {
    override fun porEstado(estadoId: Long): Flow<List<Municipio>> =
        db.municipioQueries.getByEstado(estadoId).asFlow().mapToList(Dispatchers.Default).map { it.map { m -> m.toDomain() } }
    override suspend fun obtener(id: Long) =
        db.municipioQueries.getById(id).executeAsOneOrNull()?.toDomain()
}

class RegistroRepositoryImpl(private val db: RFCDatabase) : RegistroRepository {
    override fun listar(): Flow<List<Contribuyente>> =
        db.contribuyenteQueries.getAll().asFlow().mapToList(Dispatchers.Default).map { it.map { c -> c.toDomain() } }
    override fun buscar(q: String): Flow<List<Contribuyente>> =
        db.contribuyenteQueries.buscar(q).asFlow().mapToList(Dispatchers.Default).map { it.map { c -> c.toDomain() } }
    override suspend fun obtener(id: Long) =
        db.contribuyenteQueries.getById(id).executeAsOneOrNull()?.toDomain()

    private fun Contribuyente.nullIfBlank(s: String) = s.ifBlank { null }

    override suspend fun guardar(c: Contribuyente) = db.contribuyenteQueries.add(
        c.tipo.name, c.curp.ifBlank{null}, c.nombreCompleto.ifBlank{null},
        c.fechaNacimiento.ifBlank{null}, c.correo.ifBlank{null}, c.telefono.ifBlank{null},
        c.razonSocial.ifBlank{null}, c.fechaConstitucion.ifBlank{null}, c.rfcRepresentante.ifBlank{null},
        c.rfcSocios.ifBlank{null}, c.numEscritura.ifBlank{null}, c.regimenCapital.ifBlank{null},
        c.rfc.ifBlank{null}, c.actividad.ifBlank{null}, c.regimenFiscal.ifBlank{null},
        c.cp.ifBlank{null}, c.estadoId, c.municipioId,
        c.localidad.ifBlank{null}, c.colonia.ifBlank{null}, c.tipoVialidad.ifBlank{null},
        c.vialidad.ifBlank{null}, c.numExt.ifBlank{null}, c.numInt.ifBlank{null},
        c.calle1.ifBlank{null}, c.calle2.ifBlank{null}, c.referencia.ifBlank{null}, c.caracteristicas.ifBlank{null}
    )

    override suspend fun actualizar(c: Contribuyente) = db.contribuyenteQueries.edit(
        c.tipo.name, c.curp.ifBlank{null}, c.nombreCompleto.ifBlank{null},
        c.fechaNacimiento.ifBlank{null}, c.correo.ifBlank{null}, c.telefono.ifBlank{null},
        c.razonSocial.ifBlank{null}, c.fechaConstitucion.ifBlank{null}, c.rfcRepresentante.ifBlank{null},
        c.rfcSocios.ifBlank{null}, c.numEscritura.ifBlank{null}, c.regimenCapital.ifBlank{null},
        c.rfc.ifBlank{null}, c.actividad.ifBlank{null}, c.regimenFiscal.ifBlank{null},
        c.cp.ifBlank{null}, c.estadoId, c.municipioId,
        c.localidad.ifBlank{null}, c.colonia.ifBlank{null}, c.tipoVialidad.ifBlank{null},
        c.vialidad.ifBlank{null}, c.numExt.ifBlank{null}, c.numInt.ifBlank{null},
        c.calle1.ifBlank{null}, c.calle2.ifBlank{null}, c.referencia.ifBlank{null},
        c.caracteristicas.ifBlank{null}, c.id
    )

    override suspend fun eliminar(id: Long) = db.contribuyenteQueries.remove(id)
}
