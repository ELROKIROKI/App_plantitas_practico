package com.example.greentrack.model

import java.io.Serializable

data class Planta(
    val id: String,
    val nombre: String,
    val ubicacion: String,
    val notas: String,
    val fechaUltimoRiego: String,
    val horaUltimoRiego: String,
    val estadoSalud: EstadoSalud,
    val imagen: String
) : Serializable {

    fun riegoFormateado(): String =
        fechaUltimoRiego.split("-").reversed().joinToString("/") + " · " + horaUltimoRiego
}
