package com.miempresa.citasmedicas.model;

/**
 * Archivo médico (representación mínima).
 */
public class ArchivoMedico {
    private final String id;
    private final String nombre;
    private final String descripcion;

    public ArchivoMedico(String id, String nombre, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
}
