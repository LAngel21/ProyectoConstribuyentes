package com.rfc.manager.logic.repository

import com.rfc.manager.logic.model.Contribuyente
import com.rfc.manager.logic.model.Estado
import com.rfc.manager.logic.model.Municipio
import kotlinx.coroutines.flow.Flow

interface RegistroRepository {
    fun listar(): Flow<List<Contribuyente>>
    fun buscar(query: String): Flow<List<Contribuyente>>
    suspend fun obtener(id: Long): Contribuyente?
    suspend fun guardar(c: Contribuyente)
    suspend fun actualizar(c: Contribuyente)
    suspend fun eliminar(id: Long)
}

interface EstadoRepository {
    fun listar(): Flow<List<Estado>>
    suspend fun obtener(id: Long): Estado?
}

interface MunicipioRepository {
    fun porEstado(estadoId: Long): Flow<List<Municipio>>
    suspend fun obtener(id: Long): Municipio?
}
