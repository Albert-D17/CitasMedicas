package com.miempresa.citasmedicas.model;

/**
 * Consultorio con número, especialidad y sede (simple).
 */
public class Consultorio {
    private final String id;
    private final String numero;
    private final String especialidadId;
    private String sede;

    public Consultorio(String id, String numero, String especialidadId, String sede) {
        this.id = id;
        this.numero = numero;
        this.especialidadId = especialidadId;
        this.sede = sede;
    }

    public String getId() { return id; }
    public String getNumero() { return numero; }
    public String getEspecialidadId() { return especialidadId; }
    public String getSede() { return sede; }
    public void setSede(String sede) { this.sede = sede; }
}
