package com.miempresa.citasmedicas;

import com.miempresa.citasmedicas.controller.CitaController;
import com.miempresa.citasmedicas.controller.UsuarioController;
import com.miempresa.citasmedicas.service.*;
import com.miempresa.citasmedicas.view.ConsolaView;

public class Main {
    public static void main(String[] args) {
        // crear servicios
        SesionService sesion = new SesionService();
        CitaService citaService = new CitaService();
        HistoriaClinicaService historia = new HistoriaClinicaService();
        NotificacionService noti = new NotificacionService();
        ReporteService reporte = new ReporteService();

        // controladores
        UsuarioController usuarioController = new UsuarioController(sesion);
        CitaController citaController = new CitaController(citaService);

        // vista
        ConsolaView view = new ConsolaView(usuarioController, citaController, historia, noti, reporte);
        view.iniciar();
    }
}
