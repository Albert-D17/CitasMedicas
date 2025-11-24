package com.miempresa.citasmedicas.model;

/**
 * Especialidad médica simple.
 */
public class Especialidad {
    private final String id;
    private final String nombre;

    public Especialidad(String id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
}
