package com.miempresa.citasmedicas.service;

import com.miempresa.citasmedicas.model.Cita;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Reportes muy básicos sobre una lista de citas.
 */
public class ReporteService {

    public Map<Cita.Estado, Long> resumenPorEstado(List<Cita> todas) {
        return todas.stream().collect(Collectors.groupingBy(Cita::getEstado, Collectors.counting()));
    }

    public long contarPorMedico(List<Cita> todas, String medicoId) {
        return todas.stream().filter(c -> c.getMedico().getId().equals(medicoId)).count();
    }
}
