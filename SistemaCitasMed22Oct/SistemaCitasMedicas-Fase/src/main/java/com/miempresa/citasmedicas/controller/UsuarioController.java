package com.miempresa.citasmedicas.controller;

import com.miempresa.citasmedicas.model.Usuario;
import com.miempresa.citasmedicas.service.SesionService;

import java.util.List;
import java.util.Optional;

/**
 * Controlador para gestión básica de usuarios/sesiones.
 */
public class UsuarioController {
    private final SesionService sesionService;

    public UsuarioController(SesionService sesionService) {
        this.sesionService = sesionService;
    }

    public Optional<Usuario> login(String correo, String password) {
        return sesionService.login(correo, password);
    }

    public void crearUsuario(Usuario u, String password) {
        sesionService.agregarUsuario(u, password);
    }

    public List<Usuario> listarUsuarios() { return sesionService.listarUsuarios(); }
    public void bloquearUsuario(String id) { sesionService.bloquearUsuario(id); }
    public void activarUsuario(String id) { sesionService.activarUsuario(id); }

    public SesionService getSesionService() {
        return sesionService;
    }
}
