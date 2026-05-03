package com.gestorAhorros.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

/**
 * Modelo de categoría.
 * Anotado con @Entity para que Room lo gestione como tabla local.
 */
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey
    @SerializedName("id")        val id: Int,
    @SerializedName("nombre")    val nombre: String,
    @SerializedName("tipo")      val tipo: String,     // "INGRESO" o "GASTO"
    @SerializedName("icono")     val icono: String,
    @SerializedName("colorHex")  val colorHex: String
)
