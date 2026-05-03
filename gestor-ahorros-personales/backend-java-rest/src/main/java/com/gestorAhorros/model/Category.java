package com.gestorAhorros.model;

/**
 * Modelo de categoría de movimiento.
 * Corresponde a la tabla 'categories' de la base de datos.
 */
public class Category {

    private int id;
    private String nombre;
    private String tipo;        // "INGRESO" o "GASTO"
    private String icono;       // nombre del icono (p. ej. "ic_comida")
    private String colorHex;    // color en formato #RRGGBB

    public Category() {}

    public Category(int id, String nombre, String tipo, String icono, String colorHex) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.icono = icono;
        this.colorHex = colorHex;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getIcono() { return icono; }
    public void setIcono(String icono) { this.icono = icono; }

    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }

    @Override
    public String toString() {
        return "Category{id=" + id + ", nombre='" + nombre + "', tipo='" + tipo + "'}";
    }
}
