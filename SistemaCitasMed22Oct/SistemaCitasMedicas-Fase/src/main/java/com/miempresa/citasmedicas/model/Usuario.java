package com.miempresa.citasmedicas.model;

/**
 * Usuario base del sistema.
 */
public class Usuario {
    protected final String id;
    protected String nombre;
    protected String correo;
    protected boolean activo = true;

    public Usuario(String id, String nombre, String correo) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String toCSV(){
        return this.id + ";" + this.nombre + ";" + this.correo + ";";
    }

    public static Usuario fromCSV(String linea){
        String[] partes = linea.split(";");
        return new Usuario(partes[0], partes[1], partes[2]);
    }

    public String toString(){
        return this.nombre;
    }
}
