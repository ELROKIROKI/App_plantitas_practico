package com.example.greentrack.model

import com.example.greentrack.R

object ImagenesPlanta {
    const val GENERICA = "ic_plant"

    val referencias = listOf(
        GENERICA,
        "planta_monstera",
        "planta_sansevieria",
        "planta_pothos",
        "planta_ficus",
        "planta_cactus"
    )

    fun imagenDrawable(nombre: String): String = nombre

    fun recurso(imagen: String): Int = when (imagen) {
        "planta_monstera" -> R.drawable.planta_monstera
        "planta_sansevieria" -> R.drawable.planta_sansevieria
        "planta_pothos" -> R.drawable.planta_pothos
        "planta_ficus" -> R.drawable.planta_ficus
        "planta_cactus" -> R.drawable.planta_cactus
        else -> R.drawable.ic_plant
    }
}
