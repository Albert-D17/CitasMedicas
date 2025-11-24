package com.miempresa.citasmedicas.service;

import com.miempresa.citasmedicas.model.*;

import java.util.*;


/**
 * Gestión básica de historias clínicas en memoria.
 */
public class HistoriaClinicaService {
    private final Map<String, HistoriaClinica> historias = new HashMap<>();

    public HistoriaClinica crearHistoria(Paciente paciente) {
        HistoriaClinica h = new HistoriaClinica(UUID.randomUUID().toString(), paciente);
        historias.put(paciente.getId(), h);
        return h;
    }

    public Optional<HistoriaClinica> obtenerPorPacienteId(String pacienteId) {
        return Optional.ofNullable(historias.get(pacienteId));
    }

    public void agregarRegistro(String pacienteId, String texto) {
        HistoriaClinica h = historias.get(pacienteId);
        if (h != null) h.agregarRegistro(texto);
    }

    public void agregarArchivo(String pacienteId, ArchivoMedico file) {
        HistoriaClinica h = historias.get(pacienteId);
        if (h != null) h.agregarArchivo(file);
    }

    public void agregarReceta(String pacienteId, RecetaMedica receta) {
        HistoriaClinica h = historias.get(pacienteId);
        if (h != null) h.agregarReceta(receta);
    }
}
