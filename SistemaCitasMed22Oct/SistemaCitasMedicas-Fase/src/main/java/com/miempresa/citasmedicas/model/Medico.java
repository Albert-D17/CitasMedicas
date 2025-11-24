package com.miempresa.citasmedicas.model;

import java.util.List;

/**
 * Médico del sistema.
 */
public class Medico extends Usuario {
    private final String especialidadId;
    private final List<HorarioMedico> horarios; // horarios de atención

    public Medico(String id, String nombre, String correo, String especialidadId, List<HorarioMedico> horarios) {
        super(id, nombre, correo);
        this.especialidadId = especialidadId;
        this.horarios = horarios;
    }

    public String getEspecialidadId() { return especialidadId; }
    public List<HorarioMedico> getHorarios() { return horarios; }
}
