package com.miempresa.citasmedicas;

import com.miempresa.citasmedicas.controller.CitaController;
import com.miempresa.citasmedicas.controller.UsuarioController;
import com.miempresa.citasmedicas.model.Usuario;
import com.miempresa.citasmedicas.service.*;
import com.miempresa.citasmedicas.view.SwingView;

import javax.swing.SwingUtilities;
import java.util.Map;

public class MainSwing {
    public static void main(String[] args) {

        // -------------------------
        // 1. Crear servicio base
        // -------------------------
        SesionService sesion = new SesionService();

        // -------------------------
        // 3. Otros servicios
        CitaService citaService = new CitaService();
        HistoriaClinicaService historia = new HistoriaClinicaService();
        NotificacionService noti = new NotificacionService();
        ReporteService reporte = new ReporteService();

        // -------------------------
        // 4. Controladores
        // -------------------------
        UsuarioController usuarioController = new UsuarioController(sesion);
        CitaController citaController = new CitaController(citaService);

        // -------------------------
        // 5. Lanzar la interfaz
        // -------------------------
        SwingUtilities.invokeLater(() -> {
            SwingView view = new SwingView(usuarioController, citaController, historia, noti, reporte);
        });
    }
}
