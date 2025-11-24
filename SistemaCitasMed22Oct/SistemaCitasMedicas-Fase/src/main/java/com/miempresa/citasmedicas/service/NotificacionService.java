package com.miempresa.citasmedicas.service;

/**
 * Servicio que simula el envío de notificaciones por consola.
 */
public class NotificacionService {

    public void enviarCorreo(String correo, String asunto, String cuerpo) {
        System.out.println("[EMAIL] Para: " + correo + " | Asunto: " + asunto + " | " + cuerpo);
    }

    public void enviarSMS(String telefono, String mensaje) {
        System.out.println("[SMS] Para: " + telefono + " | " + mensaje);
    }
}
