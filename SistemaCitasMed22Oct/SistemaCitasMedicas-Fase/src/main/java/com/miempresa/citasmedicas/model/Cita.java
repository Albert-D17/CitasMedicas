package com.miempresa.citasmedicas.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Cita médica.
 */
public class Cita {
    public enum Estado { PROGRAMADA, CANCELADA, ATENDIDO, NO_ASISTIO, PENDIENTE }

    private final String id;
    private final Paciente paciente;
    private final Medico medico;
    private Consultorio consultorio;
    private LocalDateTime inicio;
    private int duracionMin;
    private Estado estado;
    private String tipoIngreso; // consulta, urgencia, cirugía...

    public Cita(String id, Paciente paciente, Medico medico, Consultorio consultorio,
                LocalDateTime inicio, int duracionMin, String tipoIngreso) {
        this.id = id;
        this.paciente = paciente;
        this.medico = medico;
        this.consultorio = consultorio;
        this.inicio = inicio;
        this.duracionMin = duracionMin;
        this.estado = Estado.PROGRAMADA;
        this.tipoIngreso = tipoIngreso;
    }

    public String getId() { return id; }
    public Paciente getPaciente() { return paciente; }
    public Medico getMedico() { return medico; }
    public Consultorio getConsultorio() { return consultorio; }
    public void setConsultorio(Consultorio consultorio) { this.consultorio = consultorio; }
    public LocalDateTime getInicio() { return inicio; }
    public void setInicio(LocalDateTime inicio) { this.inicio = inicio; }
    public int getDuracionMin() { return duracionMin; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public String getTipoIngreso() { return tipoIngreso; }
    public void setTipoIngreso(String tipoIngreso) { this.tipoIngreso = tipoIngreso; }

    public boolean overlapsWith(Cita otra) {
        LocalDateTime thisEnd = inicio.plusMinutes(duracionMin);
        LocalDateTime otherEnd = otra.inicio.plusMinutes(otra.duracionMin);
        return inicio.isBefore(otherEnd) && otra.inicio.isBefore(thisEnd);
    }

    @Override
    public String toString() {
        return String.format("Cita[%s] Paciente:%s Médico:%s Consultorio:%s Inicio:%s Dur:%d estado:%s tipo:%s",
                id, paciente.getNombre(), medico.getNombre(),
                consultorio != null ? consultorio.getNumero() : "Sin asignar",
                inicio, duracionMin, estado, tipoIngreso);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cita)) return false;
        Cita cita = (Cita) o;
        return Objects.equals(id, cita.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
