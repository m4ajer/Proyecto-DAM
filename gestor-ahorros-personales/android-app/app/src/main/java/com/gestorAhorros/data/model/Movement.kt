package com.gestorAhorros.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

/**
 * Modelo de movimiento económico (ingreso o gasto).
 * La anotación @Entity permite que Room lo gestione en SQLite local.
 */
@Entity(
    tableName = "movements",
    foreignKeys = [ForeignKey(
        entity = Category::class,
        parentColumns = ["id"],
        childColumns = ["categoryId"],
        onDelete = ForeignKey.RESTRICT
    )],
    indices = [Index("categoryId"), Index("fecha")]
)
data class Movement(
    @PrimaryKey(autoGenerate = true)
    @SerializedName("id")               val id: Int = 0,

    @SerializedName("userId")           val userId: Int,
    @SerializedName("categoryId")       val categoryId: Int,
    @SerializedName("descripcion")      val descripcion: String,
    @SerializedName("importe")          val importe: Double,
    @SerializedName("tipo")             val tipo: String,    // "INGRESO" o "GASTO"
    @SerializedName("fecha")            val fecha: String,   // formato yyyy-MM-dd
    @SerializedName("notas")            val notas: String = "",

    // Campos adicionales del JOIN en la API (ignorados por Room, nullable)
    @SerializedName("categoriaNombre")  val categoriaNombre: String? = null,
    @SerializedName("categoriaIcono")   val categoriaIcono: String? = null,
    @SerializedName("categoriaColor")   val categoriaColor: String? = null
)

/** DTO para crear/actualizar un movimiento (sin id ni campos enriquecidos) */
data class MovementRequest(
    @SerializedName("categoryId")  val categoryId: Int,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("importe")     val importe: Double,
    @SerializedName("tipo")        val tipo: String,
    @SerializedName("fecha")       val fecha: String,
    @SerializedName("notas")       val notas: String = ""
)
