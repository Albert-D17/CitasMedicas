package com.miempresa.citasmedicas.controller;

import com.miempresa.citasmedicas.model.Cita;
import com.miempresa.citasmedicas.service.CitaService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Controlador para operaciones de cita.
 */
public class CitaController {
    private final CitaService service;

    public CitaController(CitaService service) { this.service = service; }

    public Optional<Cita> reservar( String citaId,String pacienteId, String medicoId, String consultorioId,
                                   LocalDateTime inicio, int duracionMin, String tipoIngreso) {
        return service.reservarCita(citaId, pacienteId, medicoId, consultorioId, inicio, duracionMin, tipoIngreso);
    }

    public Optional<Cita> cancelar(String citaId, String motivo) {
        return service.cancelarCita(citaId, motivo);
    }

    public Optional<Cita> reprogramar(String citaId, LocalDateTime nuevoInicio) { return service.reprogramarCita(citaId, nuevoInicio); }

    public List<Cita> listarPorPaciente(String pacienteId) { return service.listarPorPaciente(pacienteId); }

    public List<Cita> listarPorMedico(String medicoId) { return service.listarPorMedico(medicoId); }

    public List<com.miempresa.citasmedicas.model.Consultorio> buscarConsultoriosPorEspecialidad(String espId) {
        return service.buscarConsultoriosPorEspecialidad(espId);
    }

    public boolean medicoDisponible(String medicoId, LocalDateTime inicio, int duracionMin) {
        return service.medicoDisponible(medicoId, inicio, duracionMin);
    }

    public CitaService getService() { return service; }
}
