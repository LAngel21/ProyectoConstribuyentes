package com.rfc.manager.logic.model

enum class TipoPersona { FISICA, MORAL }

data class Estado(val id: Long, val nombre: String, val clave: String)

data class Municipio(val id: Long, val nombre: String, val estadoId: Long)

data class Contribuyente(
    val id: Long = 0,
    val tipo: TipoPersona = TipoPersona.FISICA,

    val curp: String = "",
    val nombreCompleto: String = "",
    val fechaNacimiento: String = "",
    val correo: String = "",
    val telefono: String = "",

    val razonSocial: String = "",
    val fechaConstitucion: String = "",
    val rfcRepresentante: String = "",
    val rfcSocios: String = "",
    val numEscritura: String = "",
    val regimenCapital: String = "",

    val rfc: String = "",
    val actividad: String = "",
    val regimenFiscal: String = "",

    val cp: String = "",
    val estadoId: Long? = null,
    val municipioId: Long? = null,
    val localidad: String = "",
    val colonia: String = "",
    val tipoVialidad: String = "",
    val vialidad: String = "",
    val numExt: String = "",
    val numInt: String = "",
    val calle1: String = "",
    val calle2: String = "",
    val referencia: String = "",
    val caracteristicas: String = ""
) {
    val etiqueta get() = if (tipo == TipoPersona.FISICA) nombreCompleto else razonSocial
    val tipoLabel get() = if (tipo == TipoPersona.FISICA) "Persona Física" else "Persona Moral"
}

object CatalogosSAT {
    val tiposVialidad = listOf(
        "Andador","Avenida","Boulevard","Calle","Callejón","Calzada",
        "Carretera","Circuito","Circunvalación","Corredor","Diagonal",
        "Eje Vial","Pasaje","Paseo","Periférico","Privada",
        "Prolongación","Retorno","Viaducto"
    )
    val regimenCapital = listOf(
        "S.A. de C.V.","S. de R.L. de C.V.","S.A.S.","S.C.",
        "A.C.","A.R.","S.N.C.","S. en C.","S. en C. por A.","S.A.","S. de R.L."
    )
    val actividades = listOf(
        "Agricultura, cría y explotación de animales",
        "Comercio al por mayor","Comercio al por menor","Construcción",
        "Fabricación de alimentos","Fabricación de equipo de computación",
        "Industria manufacturera","Información en medios masivos","Minería",
        "Servicios de apoyo a negocios","Servicios de salud",
        "Servicios educativos","Servicios financieros y de seguros",
        "Servicios inmobiliarios","Servicios profesionales, científicos y técnicos",
        "Transportes, correos y almacenamiento","Otras actividades"
    )
    val regimenFiscal = listOf(
        "601 - General de Ley Personas Morales",
        "603 - Personas Morales con Fines no Lucrativos",
        "605 - Sueldos y Salarios e Ingresos Asimilados",
        "606 - Arrendamiento",
        "607 - Régimen de Enajenación o Adquisición de Bienes",
        "608 - Demás Ingresos",
        "612 - Personas Físicas con Actividades Empresariales",
        "616 - Sin Obligaciones Fiscales",
        "621 - Incorporación Fiscal",
        "622 - Actividades Agrícolas, Ganaderas, Silvícolas y Pesqueras",
        "625 - Actividades Empresariales por Plataformas Tecnológicas",
        "626 - Régimen Simplificado de Confianza"
    )
}
