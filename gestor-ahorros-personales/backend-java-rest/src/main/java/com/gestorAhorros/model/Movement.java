package com.gestorAhorros.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Modelo de movimiento económico (ingreso o gasto).
 * Corresponde a la tabla 'movements' de la base de datos.
 */
public class Movement {

    private int id;
    private int userId;
    private int categoryId;
    private String descripcion;
    private BigDecimal importe;    // positivo = ingreso, negativo = gasto
    private String tipo;           // "INGRESO" o "GASTO"
    private LocalDate fecha;
    private String notas;

    // Datos enriquecidos para respuesta al cliente (JOIN)
    private String categoriaNombre;
    private String categoriaIcono;
    private String categoriaColor;

    public Movement() {}

    public Movement(int id, int userId, int categoryId, String descripcion,
                    BigDecimal importe, String tipo, LocalDate fecha, String notas) {
        this.id = id;
        this.userId = userId;
        this.categoryId = categoryId;
        this.descripcion = descripcion;
        this.importe = importe;
        this.tipo = tipo;
        this.fecha = fecha;
        this.notas = notas;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public BigDecimal getImporte() { return importe; }
    public void setImporte(BigDecimal importe) { this.importe = importe; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

    public String getCategoriaIcono() { return categoriaIcono; }
    public void setCategoriaIcono(String categoriaIcono) { this.categoriaIcono = categoriaIcono; }

    public String getCategoriaColor() { return categoriaColor; }
    public void setCategoriaColor(String categoriaColor) { this.categoriaColor = categoriaColor; }

    @Override
    public String toString() {
        return "Movement{id=" + id + ", tipo='" + tipo + "', importe=" + importe + ", fecha=" + fecha + "}";
    }
}
