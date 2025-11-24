package com.miempresa.citasmedicas.view;

import com.miempresa.citasmedicas.controller.CitaController;
import com.miempresa.citasmedicas.controller.UsuarioController;
import com.miempresa.citasmedicas.model.*;
import com.miempresa.citasmedicas.service.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Vista por consola con login y menús por rol.
 */
public class ConsolaView {
    private final UsuarioController usuarioController;
    private final CitaController citaController;
    private final HistoriaClinicaService historiaService;
    private final NotificacionService notiService;
    private final ReporteService reporteService;

    private final Scanner scanner = new Scanner(System.in);
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public ConsolaView(UsuarioController usuarioController, CitaController citaController,
                       HistoriaClinicaService historiaService, NotificacionService notiService,
                       ReporteService reporteService) {
        this.usuarioController = usuarioController;
        this.citaController = citaController;
        this.historiaService = historiaService;
        this.notiService = notiService;
        this.reporteService = reporteService;
    }

    public void iniciar() {
        System.out.println("=== Sistema de Citas Médicas (Fase 2) ===");
        boolean salir = false;
        while (!salir) {
            System.out.println("\n1) Iniciar sesión  0) Salir");
            String op = scanner.nextLine().trim();
            switch (op) {
                case "1":
                    loginFlow();
                    break;
                case "0":
                    salir = true;
                    break;
                default:
                    System.out.println("Opción inválida");
            }
        }
        System.out.println("Saliendo...");
    }

    private void loginFlow() {
        System.out.print("Correo: ");
        String correo = scanner.nextLine().trim();
        System.out.print("Contraseña: ");
        String pwd = scanner.nextLine().trim();
        Optional<Usuario> opt = usuarioController.login(correo, pwd);
        if (opt.isEmpty()) {
            System.out.println("Credenciales incorrectas.");
            return;
        }
        Usuario u = opt.get();
        System.out.println("Bienvenido: " + u.getNombre() + " (" + u.getClass().getSimpleName() + ")");
        if (u instanceof Administrador) menuAdministrador((Administrador) u);
        else if (u instanceof Recepcionista) menuRecepcionista((Recepcionista) u);
        else if (u instanceof Paciente) menuPaciente((Paciente) u);
        else if (u instanceof Medico) menuMedico((Medico) u);
        else System.out.println("Rol no manejado en la vista.");
    }

    // Menú Administrador (crear/activar/bloquear usuarios y ver citas)
    private void menuAdministrador(Administrador admin) {
        boolean back = false;
        while (!back) {
            System.out.println("\n-- Menú Administrador --");
            System.out.println("1) Listar usuarios 2) Crear usuario simple 3) Activar usuario 4) Bloquear usuario 5) Ver resumen citas 0) Volver");
            String op = scanner.nextLine().trim();
            switch (op) {
                case "1":
                    usuarioController.listarUsuarios().forEach(u -> System.out.println(u.getId() + " - " + u.getNombre() + " (" + u.getClass().getSimpleName() + ") activo:" + u.isActivo()));
                    break;
                case "2":
                    crearUsuarioInteractivo();
                    break;
                case "3":
                    System.out.print("ID usuario a activar: ");
                    usuarioController.activarUsuario(scanner.nextLine().trim());
                    break;
                case "4":
                    System.out.print("ID usuario a bloquear: ");
                    usuarioController.bloquearUsuario(scanner.nextLine().trim());
                    break;
                case "5":
                    System.out.println("Resumen: " + reporteService.resumenPorEstado(citaController.getService().listarTodas()));
                    break;
                case "0": back = true; break;
                default: System.out.println("Opción inválida");
            }
        }
    }

    // Helper para crear usuario (muy simple)
    private void crearUsuarioInteractivo() {
        System.out.print("Tipo (paciente/medico/recepcionista/administrador): ");
        String tipo = scanner.nextLine().trim().toLowerCase();
        System.out.print("ID: "); String id = scanner.nextLine().trim();
        System.out.print("Nombre: "); String nombre = scanner.nextLine().trim();
        System.out.print("Correo: "); String correo = scanner.nextLine().trim();
        System.out.print("Contraseña: "); String pwd = scanner.nextLine().trim();
        Usuario u = null;
        switch (tipo) {
            case "paciente":
                u = new Paciente(id, nombre, correo, null, "", "");
                citaController.getService().agregarPaciente((Paciente) u);
                break;
            case "medico":
                u = new Medico(id, nombre, correo, "", List.of());
                citaController.getService().agregarMedico((Medico) u);
                break;
            case "recepcionista":
                u = new Recepcionista(id, nombre, correo);
                break;
            case "administrador":
                u = new Administrador(id, nombre, correo);
                break;
            default:
                System.out.println("Tipo inválido");
                return;
        }
        usuarioController.crearUsuario(u, pwd);
        System.out.println("Usuario creado.");
    }

    // Menú Recepcionista (registro paciente, agendar, modificar, cancelar, reportes sencillos)
    private void menuRecepcionista(Recepcionista r) {
        boolean back = false;
        while (!back) {
            System.out.println("\n-- Menú Recepcionista --");
            System.out.println("1) Registrar paciente 2) Agendar cita 3) Modificar cita 4) Cancelar cita 5) Consultar disponibilidad 6) Generar reporte simple 0) Volver");
            String op = scanner.nextLine().trim();
            switch (op) {
                case "1":
                    registrarPaciente();
                    break;
                case "2":
                    agendarCita(true);
                    break;
                case "3":
                    modificarCita();
                    break;
                case "4":
                    cancelarCita();
                    break;
                case "5":
                    consultarDisponibilidad();
                    break;
                case "6":
                    generarReporteSimple();
                    break;
                case "0": back = true; break;
                default: System.out.println("Opción inválida");
            }
        }
    }

    private void registrarPaciente() {
        System.out.print("ID: "); String id = scanner.nextLine().trim();
        System.out.print("Nombre: "); String nombre = scanner.nextLine().trim();
        System.out.print("Correo: "); String correo = scanner.nextLine().trim();
        Paciente p = new Paciente(id, nombre, correo, null, "", "");
        citaController.getService().agregarPaciente(p);
        usuarioController.crearUsuario(p, "password");
        System.out.println("Paciente registrado.");
    }

    // Paciente: ver historial, reservar, modificar, cancelar
    private void menuPaciente(Paciente p) {
        boolean back = false;
        while (!back) {
            System.out.println("\n-- Menú Paciente --");
            System.out.println("1) Ver mis citas 2) Reservar cita 3) Reprogramar cita 4) Cancelar cita 5) Ver historial clínico 0) Volver");
            String op = scanner.nextLine().trim();
            switch (op) {
                case "1":
                    listarCitasPaciente(p.getId());
                    break;
                case "2":
                    agendarCita(false);
                    break;
                case "3":
                    reprogramarCita();
                    break;
                case "4":
                    cancelarCita();
                    break;
                case "5":
                    verHistoria(p.getId());
                    break;
                case "0": back = true; break;
                default: System.out.println("Opción inválida");
            }
        }
    }

    // Médico: ver agenda, marcar atención, escribir historia/receta
    private void menuMedico(Medico m) {
        boolean back = false;
        while (!back) {
            System.out.println("\n-- Menú Médico --");
            System.out.println("1) Ver agenda 2) Marcar cita atendida/no asistió 3) Agregar registro al historial 0) Volver");
            String op = scanner.nextLine().trim();
            switch (op) {
                case "1":
                    citaController.listarPorMedico(m.getId()).forEach(System.out::println);
                    break;
                case "2":
                    System.out.print("ID cita: ");
                    String id = scanner.nextLine().trim();
                    System.out.print("Estado (ATENDIDA/NO_ASISTIO/PENDIENTE): ");
                    String e = scanner.nextLine().trim().toUpperCase();
                    Optional<Cita> oc = citaController.getService().listarTodas().stream().filter(c -> c.getId().equals(id)).findFirst();
                    if (oc.isPresent()) {
                        try { oc.get().setEstado(Cita.Estado.valueOf(e)); System.out.println("Estado actualizado."); }
                        catch (Exception ex) { System.out.println("Estado inválido"); }
                    } else System.out.println("Cita no encontrada.");
                    break;
                case "3":
                    System.out.print("ID paciente: "); String pid = scanner.nextLine().trim();
                    System.out.print("Texto registro: "); String txt = scanner.nextLine().trim();
                    historiaService.agregarRegistro(pid, txt);
                    System.out.println("Registro agregado.");
                    break;
                case "0": back = true; break;
                default: System.out.println("Opción inválida");
            }
        }
    }

    // Implementaciones de acciones reutilizables
    private void listarCitasPaciente(String pid) {
        List<Cita> citas = citaController.listarPorPaciente(pid);
        if (citas.isEmpty()) System.out.println("No hay citas.");
        else citas.forEach(System.out::println);
    }

    private void agendarCita(boolean porRecepcionista) {
        System.out.print("ID Cita Medica: "); String ciid = scanner.nextLine().trim();
        System.out.print("ID Paciente: "); String pid = scanner.nextLine().trim();
        System.out.print("ID Médico: "); String mid = scanner.nextLine().trim();
        System.out.print("ID Consultorio: "); String cid = scanner.nextLine().trim();
        System.out.print("Inicio (YYYY-MM-DD HH:mm): "); String fecha = scanner.nextLine().trim();
        LocalDateTime inicio;
        try { inicio = LocalDateTime.parse(fecha, fmt); }
        catch (Exception e) { System.out.println("Formato inválido"); return; }
        String tipo = "Consulta";
        Optional<Cita> opt = citaController.reservar(ciid,pid, mid, cid, inicio, CitaService.DURACION_ESTANDAR_MIN, tipo);
        if (opt.isPresent()) {
            Cita c = opt.get();
            notiService.enviarCorreo(c.getPaciente().getCorreo(), "Confirmación de cita", "Su cita fue creada: " + c);
            System.out.println("Reserva confirmada: " + c);
        } else System.out.println("No fue posible reservar (conflicto/fecha pasada).");
    }

    private void modificarCita() {
        System.out.print("ID cita a reprogramar: "); String id = scanner.nextLine().trim();
        System.out.print("Nueva fecha (YYYY-MM-DD HH:mm): "); String f = scanner.nextLine().trim();
        LocalDateTime nInicio;
        try { nInicio = LocalDateTime.parse(f, fmt); }
        catch (Exception e) { System.out.println("Formato inválido"); return; }
        Optional<Cita> res = citaController.reprogramar(id, nInicio);
        if (res.isPresent()) {
            notiService.enviarCorreo(res.get().getPaciente().getCorreo(), "Reprogramación cita", "Su cita fue reprogramada: " + res.get());
            System.out.println("Cita reprogramada: " + res.get());
        } else System.out.println("No se pudo reprogramar.");
    }

    private void reprogramarCita() { modificarCita(); }

    private void cancelarCita() {
        System.out.print("ID cita a cancelar: "); String id = scanner.nextLine().trim();
        Optional<Cita> res = citaController.cancelar(id, "Cancelado por usuario");
        if (res.isPresent()) {
            notiService.enviarCorreo(res.get().getPaciente().getCorreo(), "Cancelación de cita", "Su cita fue cancelada: " + res.get());
            System.out.println("Cita cancelada.");
        } else System.out.println("No se encontró la cita.");
    }

    private void consultarDisponibilidad() {
        System.out.print("ID Médico: "); String mid = scanner.nextLine().trim();
        System.out.print("Fecha inicio (YYYY-MM-DD HH:mm): "); String f = scanner.nextLine().trim();
        LocalDateTime inicio;
        try { inicio = LocalDateTime.parse(f, fmt); }
        catch (Exception e) { System.out.println("Formato inválido"); return; }
        boolean disp = citaController.medicoDisponible(mid, inicio, CitaService.DURACION_ESTANDAR_MIN);
        System.out.println("Médico disponible? " + disp);
    }

    private void generarReporteSimple() {
        var resumen = reporteService.resumenPorEstado(citaController.getService().listarTodas());
        System.out.println("Reporte (por estado): " + resumen);
    }

    private void verHistoria(String pacienteId) {
        var opt = historiaService.obtenerPorPacienteId(pacienteId);
        if (opt.isEmpty()) System.out.println("No existe historia clínica para ese paciente.");
        else {
            HistoriaClinica h = opt.get();
            System.out.println("Registros: " + h.getRegistros());
            System.out.println("Archivos: " + h.getArchivos().stream().map(a -> a.getNombre()).toList());
            System.out.println("Recetas: " + h.getRecetas().size());
        }
    }
}
