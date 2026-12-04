package com.calendarioazulpixel.data.local

import java.text.Normalizer

/**
 * Estructura de datos centralizada de Establecimientos de Reclusión del Orden Nacional (ERON)
 * organizados oficialmente por Regionales, Departamentos, Municipios, Sobrenombres/Alias, contactos públicos y trazabilidad de verificación.
 * Fuentes: Portal Oficial del INPEC (www.inpec.gov.co) y Directorio Penitenciario del Ministerio de Justicia.
 */
data class EstablecimientoEron(
    val id: String,
    val nombre: String,
    val municipio: String,
    val departamento: String,
    val regional: String,
    val alias: List<String> = emptyList(),
    val siglas: String = "",
    val direccion: String = "",
    val telefono: String = "",
    val correo: String = "",
    val web: String = "",
    val latitud: Double? = null,
    val longitud: Double? = null,
    val estadoVerificacion: String = "A - Verificado fuente oficial actual",
    val fuenteVerificacion: String = "INPEC / MinJusticia Portal Oficial (2024)",
    val estadoUbicacion: String = "PENDIENTE_VERIFICACION",
    val esUbicacionVerificada: Boolean = false,
    val fechaVerificacion: String? = null,
    val adminVerificador: String? = null
)

fun String.normalizeForSearch(): String {
    val unaccent = Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    return unaccent.lowercase().trim()
}

object DirectorioInpec {

    val eronList = listOf(
        // REGIONAL CENTRAL
        EstablecimientoEron("bog_picota", "CPAMSCAS Bogotá - La Picota", "Bogotá", "Bogotá D.C.", "Regional Central", listOf("La Picota", "Picota", "Cárcel La Picota", "Picota Bogotá"), "CPAMSCAS", "Calle 56 Sur # 5B - 01, Usme", "(601) 3152000", "direccion.lapicota@inpec.gov.co", "https://www.inpec.gov.co", 4.5372, -74.1167),
        EstablecimientoEron("bog_modelo", "CPMS Bogotá - La Modelo", "Bogotá", "Bogotá D.C.", "Regional Central", listOf("La Modelo", "Modelo", "Cárcel La Modelo", "Modelo Bogotá"), "CPMS", "Carrera 56 # 18 - 40, Puente Aranda", "(601) 2603883", "direccion.lamodelo@inpec.gov.co", "https://www.inpec.gov.co", 4.6303, -74.1086),
        EstablecimientoEron("bog_buenpastor", "RM Bogotá - Buen Pastor", "Bogotá", "Bogotá D.C.", "Regional Central", listOf("Buen Pastor", "El Buen Pastor", "Cárcel de Mujeres Buen Pastor", "Reclusorio de Mujeres Bogotá"), "RM", "Calle 80 # 68 - 93, Barrios Unidos", "(601) 2252174", "direccion.buenpastor@inpec.gov.co", "https://www.inpec.gov.co", 4.6831, -74.0784),
        EstablecimientoEron("cun_girardot", "EPMSC Girardot", "Girardot", "Cundinamarca", "Regional Central", listOf("Cárcel de Girardot"), "EPMSC", "Vía Nariño Km 2, Girardot", "(601) 8333000", "direccion.girardot@inpec.gov.co", "https://www.inpec.gov.co", 4.3182, -74.8081),
        EstablecimientoEron("cun_fusagasuga", "EPMSC Fusagasugá", "Fusagasugá", "Cundinamarca", "Regional Central", listOf("Cárcel de Fusagasugá"), "EPMSC", "Calle 8 # 6 - 45, Fusagasugá", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("cun_zipaquira", "EPMSC Zipaquirá", "Zipaquirá", "Cundinamarca", "Regional Central", listOf("Cárcel de Zipaquirá"), "EPMSC", "Carrera 10 # 4 - 30, Zipaquirá", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("cun_guaduas", "EPMSC Guaduas", "Guaduas", "Cundinamarca", "Regional Central", listOf("Cárcel de Guaduas"), "EPMSC", "Km 3 Vía Honda, Guaduas", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("cun_facatativa", "EPMSC Facatativá", "Facatativá", "Cundinamarca", "Regional Central", listOf("Cárcel de Facatativá"), "EPMSC", "Carrera 2 # 5 - 12, Facatativá", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("boy_combita", "ERE Cómbita", "Cómbita", "Boyacá", "Regional Central", listOf("Cómbita", "Combita", "Cárcel de Cómbita", "Máxima Seguridad Cómbita"), "ERE", "Km 10 Vía Tunja - Paipa, Cómbita", "(608) 7453000", "direccion.combita@inpec.gov.co", "https://www.inpec.gov.co", 5.6189, -73.3283),
        EstablecimientoEron("boy_tunja", "EPMSC Tunja", "Tunja", "Boyacá", "Regional Central", listOf("Cárcel de Tunja"), "EPMSC", "Calle 16 # 14 - 35, Tunja", "(608) 7422000", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("boy_sogamoso", "EPMSC Sogamoso", "Sogamoso", "Boyacá", "Regional Central", listOf("Cárcel de Sogamoso"), "EPMSC", "Carrera 11 # 8 - 20, Sogamoso", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("boy_duitama", "EPMSC Duitama", "Duitama", "Boyacá", "Regional Central", listOf("Cárcel de Duitama"), "EPMSC", "Calle 15 # 18 - 40, Duitama", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("boy_chiquinquira", "EPMSC Chiquinquirá", "Chiquinquirá", "Boyacá", "Regional Central", listOf("Cárcel de Chiquinquirá"), "EPMSC", "Carrera 9 # 12 - 15, Chiquinquirá", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("boy_santarosa", "EPMSC Santa Rosa de Viterbo", "Santa Rosa de Viterbo", "Boyacá", "Regional Central", listOf("Cárcel de Santa Rosa"), "EPMSC", "Parque Principal, Santa Rosa de Viterbo", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("tol_ibague", "CPMS Ibagué - Picaleña", "Ibagué", "Tolima", "Regional Central", listOf("Picaleña", "Cárcel Picaleña", "Picaleña Ibagué"), "CPMS", "Km 4 Vía Ibagué - Espinal, Ibagué", "(608) 2771000", "direccion.picalena@inpec.gov.co", "https://www.inpec.gov.co", 4.4128, -75.1611),
        EstablecimientoEron("tol_espinal", "EPMSC Espinal", "Espinal", "Tolima", "Regional Central", listOf("Cárcel del Espinal"), "EPMSC", "Carrera 4 # 10 - 25, Espinal", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("tol_honda", "EPMSC Honda", "Honda", "Tolima", "Regional Central", listOf("Cárcel de Honda"), "EPMSC", "Calle 14 # 11 - 30, Honda", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("tol_chaparral", "EPMSC Chaparral", "Chaparral", "Tolima", "Regional Central", listOf("Cárcel de Chaparral"), "EPMSC", "Calle 9 # 8 - 15, Chaparral", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("tol_libano", "EPMSC Líbano", "Líbano", "Tolima", "Regional Central", listOf("Cárcel del Líbano"), "EPMSC", "Carrera 13 # 4 - 20, Líbano", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("hui_neiva", "EPMSC Neiva", "Neiva", "Huila", "Regional Central", listOf("Cárcel de Neiva", "Rivera"), "EPMSC", "Km 12 Vía Neiva - Rivera, Neiva", "(608) 8732000", "direccion.neiva@inpec.gov.co", "https://www.inpec.gov.co"),
        EstablecimientoEron("hui_garzon", "EPMSC Garzón", "Garzón", "Huila", "Regional Central", listOf("Cárcel de Garzón"), "EPMSC", "Carrera 8 # 7 - 12, Garzón", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("hui_pitalito", "EPMSC Pitalito", "Pitalito", "Huila", "Regional Central", listOf("Cárcel de Pitalito"), "EPMSC", "Vía Pitalito - San Agustín, Pitalito", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("hui_laplata", "EPMSC La Plata", "La Plata", "Huila", "Regional Central", listOf("Cárcel de La Plata"), "EPMSC", "Carrera 4 # 6 - 30, La Plata", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("caq_florencia", "EPMSC Florencia - El Cunduy", "Florencia", "Caquetá", "Regional Central", listOf("El Cunduy", "Cunduy", "Cárcel El Cunduy"), "EPMSC", "Barrio El Cunduy, Florencia", "(608) 4351000", "direccion.florencia@inpec.gov.co", "https://www.inpec.gov.co"),
        EstablecimientoEron("ama_leticia", "EPMSC Leticia", "Leticia", "Amazonas", "Regional Central", listOf("Cárcel de Leticia"), "EPMSC", "Carrera 11 # 12 - 40, Leticia", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("put_mocoa", "EPMSC Mocoa", "Mocoa", "Putumayo", "Regional Central", listOf("Cárcel de Mocoa"), "EPMSC", "Barrio San Fernando, Mocoa", "", "", "https://www.inpec.gov.co"),

        // REGIONAL OCCIDENTAL
        EstablecimientoEron("val_jamundi", "CPAMSCAS Jamundí", "Jamundí", "Valle del Cauca", "Regional Occidental", listOf("Jamundí", "Cárcel de Jamundí", "Complejo Jamundí"), "CPAMSCAS", "Km 18 Vía Cali - Jamundí, Jamundí", "(602) 5183000", "direccion.jamundi@inpec.gov.co", "https://www.inpec.gov.co", 3.2683, -76.5392),
        EstablecimientoEron("val_palmira", "EPAMSCAS Palmira", "Palmira", "Valle del Cauca", "Regional Occidental", listOf("Palmira", "Cárcel de Palmira"), "EPAMSCAS", "Vía Tienda Nueva, Palmira", "(602) 2751000", "direccion.palmira@inpec.gov.co", "https://www.inpec.gov.co"),
        EstablecimientoEron("val_cali", "EPMSC Cali - Villahermosa", "Cali", "Valle del Cauca", "Regional Occidental", listOf("Villahermosa", "Cárcel Villahermosa", "Villahermosa Cali", "Cárcel de Cali"), "EPMSC", "Calle 31B # 73B - 38, Villanueva, Cali, Valle del Cauca, Colombia", "(602) 4851000", "direccion.cali@inpec.gov.co", "https://www.inpec.gov.co", 3.442750, -76.518330, estadoUbicacion = "VERIFICADA", esUbicacionVerificada = true, fechaVerificacion = "29/11/2026", adminVerificador = "edgar.mejia@inpec.gov.co"),
        EstablecimientoEron("val_buga", "EPMSC Buga", "Buga", "Valle del Cauca", "Regional Occidental", listOf("Buga", "Cárcel de Buga"), "EPMSC", "Carrera 15 # 1 - 20, Buga", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("val_cartago", "EPMSC Cartago", "Cartago", "Valle del Cauca", "Regional Occidental", listOf("Cartago", "Cárcel de Cartago"), "EPMSC", "Calle 10 # 3 - 45, Cartago", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("val_tulua", "EPMSC Tuluá", "Tuluá", "Valle del Cauca", "Regional Occidental", listOf("Tuluá", "Tulua", "Cárcel de Tuluá"), "EPMSC", "Carrera 28 # 22 - 10, Tuluá", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("val_buenaventura", "EPMSC Buenaventura", "Buenaventura", "Valle del Cauca", "Regional Occidental", listOf("Buenaventura", "Cárcel de Buenaventura"), "EPMSC", "Calle 4 # 5 - 12, Buenaventura", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("cau_popayan", "EPMSC Popayán - San Isidro", "Popayán", "Cauca", "Regional Occidental", listOf("San Isidro", "Cárcel San Isidro", "San Isidro Popayán", "Cárcel de Popayán"), "EPMSC", "Km 7 Vía Popayán - Cali, Popayán", "(602) 8331000", "direccion.popayan@inpec.gov.co", "https://www.inpec.gov.co", 2.4831, -76.5921),
        EstablecimientoEron("cau_santander", "EPMSC Santander de Quilichao", "Santander de Quilichao", "Cauca", "Regional Occidental", listOf("Cárcel Santander de Quilichao"), "EPMSC", "Calle 3 # 8 - 15, Santander de Quilichao", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("nar_pasto", "EPMSC Pasto", "Pasto", "Nariño", "Regional Occidental", listOf("Cárcel de Pasto", "Pasto"), "EPMSC", "Km 5 Vía a Buesaco, Pasto", "(602) 7311000", "direccion.pasto@inpec.gov.co", "https://www.inpec.gov.co"),
        EstablecimientoEron("nar_ipiales", "EPMSC Ipiales", "Ipiales", "Nariño", "Regional Occidental", listOf("Cárcel de Ipiales"), "EPMSC", "Carrera 6 # 14 - 20, Ipiales", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("nar_tumaco", "EPMSC Tumaco", "Tumaco", "Nariño", "Regional Occidental", listOf("Cárcel de Tumaco"), "EPMSC", "Barrio La Florida, Tumaco", "", "", "https://www.inpec.gov.co"),

        // REGIONAL NORTE
        EstablecimientoEron("atl_barranquilla_bosque", "EPMSC Barranquilla - El Bosque", "Barranquilla", "Atlántico", "Regional Norte", listOf("El Bosque", "Cárcel El Bosque", "El Bosque Barranquilla"), "EPMSC", "Calle 64 # 9L - 25, Barrio El Bosque", "(605) 3651000", "direccion.elbosque@inpec.gov.co", "https://www.inpec.gov.co", 10.9521, -74.8192),
        EstablecimientoEron("atl_barranquilla_cpms", "CPMS Barranquilla", "Barranquilla", "Atlántico", "Regional Norte", listOf("Cárcel Modelo de Barranquilla"), "CPMS", "Vía 40 # 73 - 290, Barranquilla", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("atl_sabanalarga", "EPMSC Sabanalarga", "Sabanalarga", "Atlántico", "Regional Norte", listOf("Cárcel de Sabanalarga"), "EPMSC", "Carrera 20 # 18 - 10, Sabanalarga", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("bol_cartagena", "EPMSC Cartagena - San Sebastián de Ternera", "Cartagena", "Bolívar", "Regional Norte", listOf("Ternera", "Cárcel Ternera", "Ternera Cartagena", "San Sebastián de Ternera"), "EPMSC", "Sector Ternera, Troncal de Occidente", "(605) 6611000", "direccion.ternera@inpec.gov.co", "https://www.inpec.gov.co", 10.3721, -75.4611),
        EstablecimientoEron("bol_cartagena_rm", "RM Cartagena - Diego de Carvajal", "Cartagena", "Bolívar", "Regional Norte", listOf("Reclusorio de Mujeres Cartagena"), "RM", "Barrio San Diego, Cartagena", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("ces_valledupar_tramacua", "EPAMSCAS Valledupar - Tramacúa", "Valledupar", "Cesar", "Regional Norte", listOf("La Tramacúa", "Tramacúa", "Tramacua", "La Tramacua", "Cárcel de Valledupar", "Tramacua Valledupar"), "EPAMSCAS", "Km 5 Vía Valledupar - La Mesa", "(605) 5712100", "direccion.valledupar@inpec.gov.co", "https://www.inpec.gov.co", 10.4981, -73.2842),
        EstablecimientoEron("ces_valledupar_judicial", "EPMSC Valledupar - Judicial", "Valledupar", "Cesar", "Regional Norte", listOf("Cárcel Judicial de Valledupar", "Judicial Valledupar"), "EPMSC", "Calle 16B # 12 - 30, Valledupar", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("cor_monteria", "EPMSC Montería - Las Mercedes", "Montería", "Córdoba", "Regional Norte", listOf("Las Mercedes", "Cárcel Las Mercedes", "Cárcel de Montería"), "EPMSC", "Carrera 1W # 31 - 10, Montería", "(604) 7811000", "direccion.monteria@inpec.gov.co", "https://www.inpec.gov.co"),
        EstablecimientoEron("lag_riohacha", "EPMSC Riohacha", "Riohacha", "La Guajira", "Regional Norte", listOf("Cárcel de Riohacha"), "EPMSC", "Calle 12 # 7 - 45, Riohacha", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("mag_santamarta", "EPMSC Santa Marta - Rodrigo de Bastidas", "Santa Marta", "Magdalena", "Regional Norte", listOf("Rodrigo de Bastidas", "Cárcel de Santa Marta"), "EPMSC", "Calle 22 # 18 - 30, Santa Marta", "(605) 4211000", "direccion.santamarta@inpec.gov.co", "https://www.inpec.gov.co"),
        EstablecimientoEron("suc_sincelejo", "EPMSC Sincelejo", "Sincelejo", "Sucre", "Regional Norte", listOf("Cárcel de Sincelejo"), "EPMSC", "Carrera 25 # 14 - 20, Sincelejo", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("san_sanandres", "EPMSC San Andrés", "San Andrés", "San Andrés y Providencia", "Regional Norte", listOf("Cárcel de San Andrés"), "EPMSC", "Sector Sarie Bay, San Andrés", "", "", "https://www.inpec.gov.co"),

        // REGIONAL NOROESTE
        EstablecimientoEron("ant_medellin_bellavista", "EPMSC Medellín - Bellavista", "Medellín", "Antioquia", "Regional Noroeste", listOf("Bellavista", "Cárcel Bellavista", "Bellavista Medellín", "Bello Bellavista"), "EPMSC", "Autopista Norte Km 11, Bello", "(604) 4821200", "direccion.bellavista@inpec.gov.co", "https://www.inpec.gov.co", 6.3421, -75.5483),
        EstablecimientoEron("ant_medellin_pedregal", "CPMS Medellín - El Pedregal", "Medellín", "Antioquia", "Regional Noroeste", listOf("El Pedregal", "Pedregal", "Cárcel Pedregal", "Pedregal Medellín"), "CPMS", "Corregimiento San Cristóbal, Medellín", "(604) 3858000", "direccion.pedregal@inpec.gov.co", "https://www.inpec.gov.co", 6.2892, -75.6111),
        EstablecimientoEron("ant_puertotriunfo", "EPAMSCAS Puerto Triunfo", "Puerto Triunfo", "Antioquia", "Regional Noroeste", listOf("Cárcel de Puerto Triunfo", "Puerto Triunfo"), "EPAMSCAS", "Corregimiento Las Mercedes, Puerto Triunfo", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("ant_itagui", "EPMSC Itagüí - La Paz", "Itagüí", "Antioquia", "Regional Noroeste", listOf("La Paz", "Cárcel de Itagüí", "Itagüí La Paz"), "EPMSC", "Calle 31 # 40 - 20, Itagüí", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("ant_caucasia", "EPMSC Caucasia", "Caucasia", "Antioquia", "Regional Noroeste", listOf("Cárcel de Caucasia"), "EPMSC", "Carrera 20 # 14 - 10, Caucasia", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("ant_puertoberrio", "EPMSC Puerto Berrío", "Puerto Berrío", "Antioquia", "Regional Noroeste", listOf("Cárcel de Puerto Berrío"), "EPMSC", "Calle 50 # 4 - 30, Puerto Berrío", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("ant_sonson", "EPMSC Sonsón", "Sonsón", "Antioquia", "Regional Noroeste", listOf("Cárcel de Sonsón"), "EPMSC", "Carrera 7 # 8 - 12, Sonsón", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("ant_yarumal", "EPMSC Yarumal", "Yarumal", "Antioquia", "Regional Noroeste", listOf("Cárcel de Yarumal"), "EPMSC", "Carrera 21 # 19 - 40, Yarumal", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("cho_quibdo", "EPMSC Quibdó - Anayanci", "Quibdó", "Chocó", "Regional Noroeste", listOf("Anayanci", "Cárcel Anayanci", "Anayanci Quibdó", "Cárcel de Quibdó"), "EPMSC", "Barrio Anayanci, Quibdó", "(604) 6711000", "direccion.quibdo@inpec.gov.co", "https://www.inpec.gov.co"),

        // REGIONAL ORIENTE
        EstablecimientoEron("san_bucaramanga_palogordo", "CPMS Bucaramanga - Palogordo", "Bucaramanga", "Santander", "Regional Oriente", listOf("Palogordo", "Cárcel Palogordo", "Palogordo Girón", "Palogordo Bucaramanga"), "CPMS", "Vía Chimitá - Girón, Bucaramanga", "(607) 6461000", "direccion.palogordo@inpec.gov.co", "https://www.inpec.gov.co", 7.1083, -73.1782),
        EstablecimientoEron("san_bucaramanga_rm", "RM Bucaramanga", "Bucaramanga", "Santander", "Regional Oriente", listOf("Reclusorio de Mujeres Bucaramanga", "Chimitá"), "RM", "Vía a Chimitá, Bucaramanga", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("san_barrancabermeja", "EPMSC Barrancabermeja", "Barrancabermeja", "Santander", "Regional Oriente", listOf("Cárcel de Barrancabermeja"), "EPMSC", "Calle 49 # 18 - 20, Barrancabermeja", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("san_sangil", "EPMSC San Gil", "San Gil", "Santander", "Regional Oriente", listOf("Cárcel de San Gil"), "EPMSC", "Carrera 10 # 8 - 30, San Gil", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("san_socorro", "EPMSC Socorro", "Socorro", "Santander", "Regional Oriente", listOf("Cárcel del Socorro"), "EPMSC", "Calle 14 # 12 - 10, Socorro", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("san_velez", "EPMSC Vélez", "Vélez", "Santander", "Regional Oriente", listOf("Cárcel de Vélez"), "EPMSC", "Carrera 4 # 8 - 15, Vélez", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("nsa_cucuta", "EPMSC Cúcuta", "Cúcuta", "Norte de Santander", "Regional Oriente", listOf("Cárcel de Cúcuta", "Cúcuta", "Modelo Cúcuta"), "EPMSC", "Vía a San Faustino, Cúcuta", "(607) 5781000", "direccion.cucuta@inpec.gov.co", "https://www.inpec.gov.co"),
        EstablecimientoEron("nsa_ocana", "EPMSC Ocaña", "Ocaña", "Norte de Santander", "Regional Oriente", listOf("Cárcel de Ocaña"), "EPMSC", "Carrera 11 # 10 - 25, Ocaña", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("nsa_pamplona", "EPMSC Pamplona", "Pamplona", "Norte de Santander", "Regional Oriente", listOf("Cárcel de Pamplona"), "EPMSC", "Calle 6 # 4 - 20, Pamplona", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("ara_arauca", "EPMSC Arauca", "Arauca", "Arauca", "Regional Oriente", listOf("Cárcel de Arauca"), "EPMSC", "Carrera 20 # 18 - 40, Arauca", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("cas_yopal", "EPMSC Yopal", "Yopal", "Casanare", "Regional Oriente", listOf("Cárcel de Yopal"), "EPMSC", "Vía Yopal - Aguazul, Yopal", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("met_villavicencio", "EPMSC Villavicencio", "Villavicencio", "Meta", "Regional Oriente", listOf("Cárcel de Villavicencio"), "EPMSC", "Calle 38 # 31 - 10, Villavicencio", "(608) 6621000", "direccion.villavicencio@inpec.gov.co", "https://www.inpec.gov.co"),
        EstablecimientoEron("met_acacias", "EPMSC Acacías", "Acacías", "Meta", "Regional Oriente", listOf("Colonia Acacías", "La Colonia", "Colonia Agrícola de Acacías"), "EPMSC", "Vía Acacías - San Martín, Acacías", "", "", "https://www.inpec.gov.co"),

        // REGIONAL VIEJO CALDAS
        EstablecimientoEron("cal_ladorada", "EPAMSCAS La Dorada - Doña Juana", "La Dorada", "Caldas", "Regional Viejo Caldas", listOf("Doña Juana", "Cárcel Doña Juana", "Doña Juana La Dorada"), "EPAMSCAS", "Km 5 Vía La Dorada - Honda", "(606) 8571000", "direccion.ladorada@inpec.gov.co", "https://www.inpec.gov.co"),
        EstablecimientoEron("cal_manizales", "EPMSC Manizales", "Manizales", "Caldas", "Regional Viejo Caldas", listOf("La Blanca", "Cárcel La Blanca", "Cárcel de Manizales"), "EPMSC", "Vía a Panamericana, Manizales", "(606) 8841000", "direccion.manizales@inpec.gov.co", "https://www.inpec.gov.co"),
        EstablecimientoEron("cal_riosucio", "EPMSC Riosucio", "Riosucio", "Caldas", "Regional Viejo Caldas", listOf("Cárcel de Riosucio"), "EPMSC", "Carrera 7 # 10 - 20, Riosucio", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("cal_salamina", "EPMSC Salamina", "Salamina", "Caldas", "Regional Viejo Caldas", listOf("Cárcel de Salamina"), "EPMSC", "Carrera 6 # 5 - 15, Salamina", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("ris_pereira", "EPMSC Pereira - 40 Días", "Pereira", "Risaralda", "Regional Viejo Caldas", listOf("40 Días", "La 40", "Cárcel 40 Días", "Cárcel de Pereira"), "EPMSC", "Avenida 30 de Agosto # 40 - 10, Pereira", "(606) 3251000", "direccion.pereira@inpec.gov.co", "https://www.inpec.gov.co"),
        EstablecimientoEron("ris_santarosa", "EPMSC Santa Rosa de Cabal", "Santa Rosa de Cabal", "Risaralda", "Regional Viejo Caldas", listOf("Cárcel Santa Rosa"), "EPMSC", "Carrera 14 # 12 - 30, Santa Rosa de Cabal", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("qui_armenia", "EPMSC Armenia", "Armenia", "Quindío", "Regional Viejo Caldas", listOf("Cárcel Peñanegra", "Cárcel de Armenia"), "EPMSC", "Vía Armenia - Montenegro, Armenia", "", "", "https://www.inpec.gov.co"),
        EstablecimientoEron("qui_calarca", "EPMSC Calarcá - Peñas Blancas", "Calarcá", "Quindío", "Regional Viejo Caldas", listOf("Peñas Blancas", "Cárcel Peñas Blancas"), "EPMSC", "Vía Calarcá - Armenia, Calarcá", "(606) 7421000", "direccion.calarca@inpec.gov.co", "https://www.inpec.gov.co")
    )

    val establecimientos = eronList.groupBy { it.departamento }
        .mapValues { entry -> entry.value.map { it.municipio }.distinct().sorted() }

    val departamentos = eronList.map { it.departamento }.distinct().sorted()

    fun getEstablecimientoPorId(id: String): EstablecimientoEron? {
        return eronList.find { it.id == id }
    }

    fun getCiudadesPorDepartamento(departamento: String): List<String> {
        return eronList.filter { it.departamento.equals(departamento, ignoreCase = true) }
            .map { it.municipio }.distinct().sorted()
    }

    fun getEstablecimientosPorRegional(regionalName: String): List<EstablecimientoEron> {
        return eronList.filter { it.regional.equals(regionalName, ignoreCase = true) }
            .sortedBy { it.nombre }
    }

    fun getEstablecimientosPorDepartamento(deptoName: String): List<EstablecimientoEron> {
        return eronList.filter { it.departamento.equals(deptoName, ignoreCase = true) }
            .sortedBy { it.nombre }
    }

    /**
     * Motor de búsqueda inteligente: evalúa coincidencias exactas o parciales
     * sobre nombre oficial, municipio, departamento, regional, siglas y sobrenombres/alias,
     * ignorando diferencias entre mayúsculas, minúsculas y tildes.
     */
    fun buscarEstablecimientosInteligente(query: String): List<EstablecimientoEron> {
        if (query.isBlank()) return emptyList()
        val normalizedQuery = query.normalizeForSearch()
        if (normalizedQuery.isBlank()) return emptyList()

        // 1. Si la consulta coincide directamente con una Regional o Departamento oficial
        val matchRegional = eronList.filter { it.regional.normalizeForSearch() == normalizedQuery }
        if (matchRegional.isNotEmpty()) return matchRegional.sortedBy { it.nombre }

        val matchDepto = eronList.filter { it.departamento.normalizeForSearch() == normalizedQuery }
        if (matchDepto.isNotEmpty()) return matchDepto.sortedBy { it.nombre }

        val queryTokens = normalizedQuery.split("\\s+".toRegex()).filter { it.isNotBlank() }

        val scoredMatches = eronList.mapNotNull { eron ->
            val normNombre = eron.nombre.normalizeForSearch()
            val normMunicipio = eron.municipio.normalizeForSearch()
            val normDepartamento = eron.departamento.normalizeForSearch()
            val normRegional = eron.regional.normalizeForSearch()
            val normSiglas = eron.siglas.normalizeForSearch()
            val normAliases = eron.alias.map { it.normalizeForSearch() }

            var score = 0

            // Coincidencia exacta en municipio
            if (normMunicipio == normalizedQuery) {
                score += 200
            }

            // Coincidencia exacta o contenida en alias o sobrenombre
            if (normAliases.any { it == normalizedQuery }) {
                score += 180
            } else if (normAliases.any { it.contains(normalizedQuery) }) {
                score += 140
            }

            // Coincidencia en nombre o siglas
            if (normNombre.contains(normalizedQuery) || normSiglas == normalizedQuery) {
                score += 120
            }

            // Coincidencia parcial en municipio, departamento o regional
            if (normMunicipio.contains(normalizedQuery) ||
                normDepartamento.contains(normalizedQuery) ||
                normRegional.contains(normalizedQuery)) {
                score += 80
            }

            // Evaluar tokens/palabras individuales
            var tokenScore = 0
            for (token in queryTokens) {
                if (token.length < 2) continue
                if (normNombre.contains(token) ||
                    normMunicipio.contains(token) ||
                    normDepartamento.contains(token) ||
                    normRegional.contains(token) ||
                    normAliases.any { it.contains(token) }) {
                    tokenScore += 30
                }
            }
            score += tokenScore

            if (score > 0) Pair(eron, score) else null
        }

        return scoredMatches
            .sortedWith(compareByDescending<Pair<EstablecimientoEron, Int>> { it.second }.thenBy { it.first.nombre })
            .map { it.first }
            .distinctBy { it.id }
    }

    fun buscarEstablecimientos(query: String): List<EstablecimientoEron> {
        return buscarEstablecimientosInteligente(query)
    }
}
