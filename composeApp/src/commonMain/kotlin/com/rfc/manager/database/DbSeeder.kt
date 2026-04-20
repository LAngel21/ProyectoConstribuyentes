package com.rfc.manager.database

import com.rfc.manager.database.RFCDatabase

object DbSeeder {
    fun poblar(db: RFCDatabase) {
        if (db.estadoQueries.getAll().executeAsList().isNotEmpty()) return
        sembrarEstados(db)
        sembrarMunicipios(db)
    }

    private fun sembrarEstados(db: RFCDatabase) {
        listOf(
            "Aguascalientes" to "AG", "Baja California" to "BC",
            "Baja California Sur" to "BS", "Campeche" to "CM",
            "Chiapas" to "CS", "Chihuahua" to "CH",
            "Ciudad de México" to "DF", "Coahuila" to "CO",
            "Colima" to "CL", "Durango" to "DG",
            "Guanajuato" to "GT", "Guerrero" to "GR",
            "Hidalgo" to "HG", "Jalisco" to "JA",
            "México" to "ME", "Michoacán" to "MI",
            "Morelos" to "MO", "Nayarit" to "NA",
            "Nuevo León" to "NL", "Oaxaca" to "OA",
            "Puebla" to "PU", "Querétaro" to "QT",
            "Quintana Roo" to "QR", "San Luis Potosí" to "SL",
            "Sinaloa" to "SI", "Sonora" to "SO",
            "Tabasco" to "TB", "Tamaulipas" to "TM",
            "Tlaxcala" to "TL", "Veracruz" to "VE",
            "Yucatán" to "YU", "Zacatecas" to "ZA"
        ).forEach { (n, c) -> db.estadoQueries.add(n, c) }
    }

    private fun sembrarMunicipios(db: RFCDatabase) {
        val mapa = db.estadoQueries.getAll().executeAsList().associate { it.nombre to it.id }
        fun add(estado: String, municipios: List<String>) {
            val eid = mapa[estado] ?: return
            municipios.forEach { db.municipioQueries.add(it, eid) }
        }
        add("Aguascalientes", listOf("Aguascalientes","Calvillo","Jesús María","Pabellón de Arteaga","Rincón de Romos"))
        add("Baja California", listOf("Ensenada","Mexicali","Playas de Rosarito","Tecate","Tijuana"))
        add("Baja California Sur", listOf("Comondú","La Paz","Loreto","Los Cabos","Mulegé"))
        add("Campeche", listOf("Calkiní","Campeche","Carmen","Champotón","Escárcega"))
        add("Chiapas", listOf("Berriozábal","Chiapa de Corzo","Comitán de Domínguez","San Cristóbal de las Casas","Tapachula","Tuxtla Gutiérrez"))
        add("Chihuahua", listOf("Chihuahua","Ciudad Juárez","Cuauhtémoc","Delicias","Hidalgo del Parral"))
        add("Ciudad de México", listOf("Álvaro Obregón","Azcapotzalco","Benito Juárez","Coyoacán","Cuauhtémoc","Gustavo A. Madero","Iztapalapa","Miguel Hidalgo","Tlalpan","Xochimilco"))
        add("Coahuila", listOf("Acuña","Monclova","Piedras Negras","Saltillo","Torreón"))
        add("Colima", listOf("Colima","Manzanillo","Tecomán","Villa de Álvarez"))
        add("Durango", listOf("Durango","Gómez Palacio","Lerdo","Santiago Papasquiaro"))
        add("Guanajuato", listOf("Celaya","Guanajuato","Irapuato","León","Salamanca","San Miguel de Allende","Silao","Uriangato","Yuriria", "Moroleon"))
        add("Guerrero", listOf("Acapulco de Juárez","Chilpancingo de los Bravo","Iguala de la Independencia","Taxco de Alarcón"))
        add("Hidalgo", listOf("Actopan","Huejutla de Reyes","Pachuca de Soto","Tula de Allende","Tulancingo de Bravo"))
        add("Jalisco", listOf("Guadalajara","Puerto Vallarta","Tlajomulco de Zúñiga","Tlaquepaque","Tonalá","Zapopan"))
        add("México", listOf("Atizapán de Zaragoza","Ecatepec de Morelos","Ixtapaluca","Naucalpan de Juárez","Nezahualcóyotl","Tlalnepantla de Baz","Toluca","Tultitlán"))
        add("Michoacán", listOf("Apatzingán","Lázaro Cárdenas","Morelia","Uruapan","Zamora"))
        add("Morelos", listOf("Cuernavaca","Cuautla","Jiutepec","Temixco","Yautepec"))
        add("Nayarit", listOf("Bahía de Banderas","Compostela","Tepic","Xalisco"))
        add("Nuevo León", listOf("Apodaca","Guadalupe","Monterrey","San Nicolás de los Garza","San Pedro Garza García","Santa Catarina"))
        add("Oaxaca", listOf("Oaxaca de Juárez","Salina Cruz","San Juan Bautista Tuxtepec","Juchitán de Zaragoza"))
        add("Puebla", listOf("Cholula","Puebla","San Andrés Cholula","Tehuacán"))
        add("Querétaro", listOf("Corregidora","El Marqués","Querétaro","San Juan del Río"))
        add("Quintana Roo", listOf("Benito Juárez","Cozumel","Othón P. Blanco","Solidaridad","Tulum"))
        add("San Luis Potosí", listOf("Ciudad Valles","Matehuala","San Luis Potosí","Soledad de Graciano Sánchez"))
        add("Sinaloa", listOf("Ahome","Culiacán","Guasave","Mazatlán","Navolato"))
        add("Sonora", listOf("Cajeme","Guaymas","Hermosillo","Navojoa","Nogales"))
        add("Tabasco", listOf("Cárdenas","Centro","Comalcalco","Paraíso"))
        add("Tamaulipas", listOf("Altamira","Ciudad Madero","Ciudad Victoria","Matamoros","Nuevo Laredo","Reynosa","Tampico"))
        add("Tlaxcala", listOf("Apizaco","Chiautempan","Huamantla","Tlaxcala"))
        add("Veracruz", listOf("Boca del Río","Coatzacoalcos","Córdoba","Orizaba","Veracruz","Xalapa"))
        add("Yucatán", listOf("Kanasín","Mérida","Progreso","Valladolid"))
        add("Zacatecas", listOf("Fresnillo","Guadalupe","Jerez","Zacatecas"))
    }
}
