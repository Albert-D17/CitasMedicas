package com.miempresa.citasmedicas.model;

import java.time.LocalDate;

/**
 * Receta médica simple.
 */
public class RecetaMedica {
    private final String id;
    private final String texto;
    private final String medicoId;
    private final LocalDate fecha;

    public RecetaMedica(String id, String texto, String medicoId, LocalDate fecha) {
        this.id = id;
        this.texto = texto;
        this.medicoId = medicoId;
        this.fecha = fecha;
    }

    public String getId() { return id; }
    public String getTexto() { return texto; }
    public String getMedicoId() { return medicoId; }
    public LocalDate getFecha() { return fecha; }
}
