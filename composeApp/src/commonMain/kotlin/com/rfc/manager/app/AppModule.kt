package com.rfc.manager.app

import com.rfc.manager.database.*
import com.rfc.manager.logic.repository.EstadoRepository
import com.rfc.manager.logic.repository.MunicipioRepository
import com.rfc.manager.logic.repository.RegistroRepository
import com.rfc.manager.views.detalle.DetalleViewModel
import com.rfc.manager.views.formulario.FormularioViewModel
import com.rfc.manager.views.lista.ListaViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single<RFCDatabase> {
        val driver = get<DbDriverFactory>().build()
        val db = RFCDatabase(driver)
        DbSeeder.poblar(db)
        db
    }
    single<EstadoRepository>   { EstadoRepositoryImpl(get()) }
    single<MunicipioRepository> { MunicipioRepositoryImpl(get()) }
    single<RegistroRepository>  { RegistroRepositoryImpl(get()) }

    viewModelOf(::ListaViewModel)
    viewModel { params -> DetalleViewModel(get(), params.get()) }
    viewModel { params -> FormularioViewModel(get(), get(), get(), params.getOrNull()) }
}
