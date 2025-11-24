package com.miempresa.citasmedicas.service;

import com.miempresa.citasmedicas.model.*;

import java.time.LocalDate;
import java.util.*;

/**
 * Servicio simple de sesiones/usuarios en memoria.
 * Ahora SIN usuarios predefinidos.
 */
public class SesionService {
    private final Map<String, String> credenciales = new HashMap<>(); // userId -> password
    private final Map<String, Usuario> usuarios = new HashMap<>();
    private final Map<String, Especialidad> especialidades = new HashMap<>();

    public SesionService() {
        // YA NO HAY USUARIOS PREDEFINIDOS
    }

    /** Nuevo método: registrar usuario */
    public boolean registrarUsuario(Usuario u, String password) {
        if (usuarios.containsKey(u.getId())) return false; // ya existe
        usuarios.put(u.getId(), u);
        credenciales.put(u.getId(), password);
        return true;
    }

    public Optional<Usuario> login(String correo, String password) {
        return usuarios.values().stream()
                .filter(u -> u.getCorreo().equalsIgnoreCase(correo)
                        && credenciales.getOrDefault(u.getId(), "").equals(password))
                .findFirst();
    }

    public void agregarUsuario(Usuario u, String password) {
        usuarios.put(u.getId(), u);
        credenciales.put(u.getId(), password);
    }

    public Optional<Usuario> findById(String id) {
        return Optional.ofNullable(usuarios.get(id));
    }

    public List<Usuario> listarUsuarios() { return new ArrayList<>(usuarios.values()); }

    public void modificarUsuario(Usuario u) { usuarios.put(u.getId(), u); }

    public void bloquearUsuario(String id) {
        Usuario u = usuarios.get(id);
        if (u != null) u.setActivo(false);
    }

    public void activarUsuario(String id) {
        Usuario u = usuarios.get(id);
        if (u != null) u.setActivo(true);
    }

    /** Registrar una nueva especialidad médica */
    public boolean crearEspecialidad(Especialidad e) {
        if (especialidades.containsKey(e.getId())) {
            return false; // Ya existe una especialidad con ese ID
        }
        especialidades.put(e.getId(), e);
        return true;
    }

    /** Asignar una especialidad a un médico */
    public boolean asignarEspecialidadAMedico(String medicoId, String especialidadId) {

        // Verificar que la especialidad exista
        if (!especialidades.containsKey(especialidadId)) {
            return false;
        }

        // Verificar que el usuario exista y sea médico
        Usuario u = usuarios.get(medicoId);
        if (u == null || !(u instanceof Medico)) {
            return false;
        }

        Medico medicoActual = (Medico) u;

        // Crear un nuevo médico con la especialidad actualizada
        Medico medicoActualizado = new Medico(
                medicoActual.getId(),
                medicoActual.getNombre(),
                medicoActual.getCorreo(),
                especialidadId,              // ← Se asigna la especialidad
                medicoActual.getHorarios()
        );

        // Reemplazar el médico en el mapa
        usuarios.put(medicoActualizado.getId(), medicoActualizado);

        return true;
    }

    public List<Especialidad> listarEspecialidades() {
        return new ArrayList<>(especialidades.values());
    }
}

