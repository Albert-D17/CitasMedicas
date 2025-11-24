package com.miempresa.citasmedicas.model;

import java.time.LocalDate;

/**
 * Paciente del sistema.
 */
public class Paciente extends Usuario {
    private LocalDate fechaNacimiento;
    private String telefono;
    private String direccion;

    public Paciente(String id, String nombre, String correo, LocalDate fechaNacimiento,
                    String telefono, String direccion) {
        super(id, nombre, correo);
        this.fechaNacimiento = fechaNacimiento;
        this.telefono = telefono;
        this.direccion = direccion;
    }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public String getTelefono() { return telefono; }
    public String getDireccion() { return direccion; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}
