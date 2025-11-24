package com.miempresa.citasmedicas.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Historia clínica simple: registros, archivos y recetas.
 */
public class HistoriaClinica {
    private final String id;
    private final Paciente paciente;
    private final List<String> registros = new ArrayList<>();
    private final List<ArchivoMedico> archivos = new ArrayList<>();
    private final List<RecetaMedica> recetas = new ArrayList<>();

    public HistoriaClinica(String id, Paciente paciente) {
        this.id = id;
        this.paciente = paciente;
    }

    public String getId() { return id; }
    public Paciente getPaciente() { return paciente; }

    public List<String> getRegistros() { return registros; }
    public List<ArchivoMedico> getArchivos() { return archivos; }
    public List<RecetaMedica> getRecetas() { return recetas; }

    public void agregarRegistro(String texto) { registros.add(texto); }
    public void agregarArchivo(ArchivoMedico archivo) { archivos.add(archivo); }
    public void agregarReceta(RecetaMedica receta) { recetas.add(receta); }
}
