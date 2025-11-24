package com.miempresa.citasmedicas.model;

import java.time.LocalTime;

/**
 * Horario simple de atención del médico.
 */
public class HorarioMedico {
    private final LocalTime inicio;
    private final LocalTime fin;

    public HorarioMedico(LocalTime inicio, LocalTime fin) {
        this.inicio = inicio;
        this.fin = fin;
    }

    public LocalTime getInicio() { return inicio; }
    public LocalTime getFin() { return fin; }

    public boolean dentroHorario(java.time.LocalTime hora) {
        return !hora.isBefore(inicio) && !hora.isAfter(fin);
    }
}
