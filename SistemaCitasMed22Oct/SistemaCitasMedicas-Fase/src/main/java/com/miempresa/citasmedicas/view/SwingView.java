package com.miempresa.citasmedicas.view;

import com.miempresa.citasmedicas.controller.CitaController;
import com.miempresa.citasmedicas.controller.UsuarioController;
import com.miempresa.citasmedicas.model.*;
import com.miempresa.citasmedicas.service.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Vista gráfica con Java Swing, replicando ConsolaView.java.
 */

/*
    Para recepcionistas, sigue pidiendo ID Consultorio y fecha con hora completa.
    Para pacientes, pide solo fecha y asigna consultorio por defecto "C1" y hora 9:00 AM.
 */
public class SwingView extends JFrame {
    private final UsuarioController usuarioController;
    private final CitaController citaController;
    private final HistoriaClinicaService historiaService;
    private final NotificacionService notiService;
    private final ReporteService reporteService;

    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private JTextField txtCorreo, txtPwd;
    private JButton btnLogin;
    private JTextArea txtOutput;
    private JPanel panelLogin, panelMenu;
    private Usuario usuarioActual;

    public SwingView(UsuarioController usuarioController, CitaController citaController,
                     HistoriaClinicaService historiaService, NotificacionService notiService,
                     ReporteService reporteService) {
        this.usuarioController = usuarioController;
        this.citaController = citaController;
        this.historiaService = historiaService;
        this.notiService = notiService;
        this.reporteService = reporteService;

        setTitle("Sistema de Citas Médicas - Swing");
        setSize(750, 825);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initLoginPanel();
        add(panelLogin, BorderLayout.NORTH);
        txtOutput = new JTextArea();
        txtOutput.setEditable(false);
        add(new JScrollPane(txtOutput), BorderLayout.CENTER);

        setVisible(true);
    }

    private void initLoginPanel() {
        panelLogin = new JPanel();
        panelLogin.add(new JLabel("Correo:"));
        txtCorreo = new JTextField(15);
        panelLogin.add(txtCorreo);
        panelLogin.add(new JLabel("Contraseña:"));
        txtPwd = new JPasswordField(15);
        panelLogin.add(txtPwd);
        btnLogin = new JButton("Iniciar Sesión");
        btnLogin.addActionListener(new LoginListener());
        panelLogin.add(btnLogin);
        JButton btnRegistrar = new JButton("Registrar Usuario");
        btnRegistrar.addActionListener(e -> registrarUsuarioDialog());  // ← SIN ActionListener
        panelLogin.add(btnRegistrar);
    }

    private void registrarUsuarioDialog() {

        JDialog dialog = new JDialog(this, "Registrar Usuario", true);
        dialog.setLayout(new GridLayout(6, 2, 5, 5));

        JTextField txtTipo = new JTextField();
        JTextField txtId = new JTextField();
        JTextField txtNombre = new JTextField();
        JTextField txtCorreo = new JTextField();
        JTextField txtPwd = new JTextField();

        dialog.add(new JLabel("Tipo (paciente/medico/recepcionista/administrador):"));
        dialog.add(txtTipo);

        dialog.add(new JLabel("ID:"));
        dialog.add(txtId);

        dialog.add(new JLabel("Nombre:"));
        dialog.add(txtNombre);

        dialog.add(new JLabel("Correo:"));
        dialog.add(txtCorreo);

        dialog.add(new JLabel("Contraseña:"));
        dialog.add(txtPwd);

        JButton btnCrear = new JButton("Registrar");
        dialog.add(btnCrear);

        btnCrear.addActionListener(e -> {

            String tipo = txtTipo.getText().trim().toLowerCase();
            String id = txtId.getText().trim();
            String nombre = txtNombre.getText().trim();
            String correo = txtCorreo.getText().trim();
            String pwd = txtPwd.getText().trim();

            if (id.isEmpty() || nombre.isEmpty() || correo.isEmpty() || pwd.isEmpty()) {
                txtOutput.append("⚠ Todos los campos son obligatorios\n");
                return;
            }

            Usuario u;

            switch (tipo) {
                case "paciente":
                    u = new Paciente(id, nombre, correo, LocalDate.now(), "", "");
                    break;
                case "medico":
                    u = new Medico(id, nombre, correo, "", List.of());
                    break;
                case "recepcionista":
                    u = new Recepcionista(id, nombre, correo);
                    break;
                case "administrador":
                    u = new Administrador(id, nombre, correo);
                    break;
                default:
                    txtOutput.append("Tipo inválido\n");
                    return;
            }

            usuarioController.crearUsuario(u, pwd);
            txtOutput.append("✔ Usuario registrado: " + nombre + "\n");

            dialog.dispose();
        });

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private class LoginListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String correo = txtCorreo.getText().trim();
            String pwd = txtPwd.getText().trim();
            Optional<Usuario> opt = usuarioController.login(correo, pwd);
            if (opt.isEmpty()) {
                txtOutput.append("Credenciales incorrectas.\n");
                return;
            }
            usuarioActual = opt.get();
            txtOutput.append("Bienvenido: " + usuarioActual.getNombre() + " (" +
                    usuarioActual.getClass().getSimpleName() + ")\n");
            mostrarMenu();
        }
    }

    private void mostrarMenu() {
        if (panelMenu != null) remove(panelMenu);
        panelMenu = new JPanel();
        panelMenu.setLayout(new GridLayout(0, 1));

        if (usuarioActual instanceof Administrador) {
            JButton btnListar = new JButton("Listar Usuarios");
            btnListar.addActionListener(e -> listarUsuarios());
            panelMenu.add(btnListar);

            JButton btnCrear = new JButton("Crear Usuario");
            btnCrear.addActionListener(e -> crearUsuarioDialog());
            panelMenu.add(btnCrear);

            JButton btnActivar = new JButton("Activar Usuario");
            btnActivar.addActionListener(e -> activarUsuarioDialog());
            panelMenu.add(btnActivar);

            JButton btnBloquear = new JButton("Bloquear Usuario");
            btnBloquear.addActionListener(e -> bloquearUsuarioDialog());
            panelMenu.add(btnBloquear);

            JButton btnCrearEspe = new JButton("Crear Especialidad");
            btnCrearEspe.addActionListener(e -> crearEspecialidadDialog());
            panelMenu.add(btnCrearEspe);

            JButton btnListarEspe = new JButton("Listar Especialidades");
            btnListarEspe.addActionListener(e -> listarEspecialidades());
            panelMenu.add(btnListarEspe);

            JButton btnResumen = new JButton("Ver Resumen Citas");
            btnResumen.addActionListener(e -> verResumenCitas());
            panelMenu.add(btnResumen);
        } else if (usuarioActual instanceof Recepcionista) {
            JButton btnRegistrar = new JButton("Registrar Paciente");
            btnRegistrar.addActionListener(e -> registrarPacienteDialog());
            panelMenu.add(btnRegistrar);

            JButton btnAgendar = new JButton("Agendar Cita");
            btnAgendar.addActionListener(e -> agendarCitaDialog(true));
            panelMenu.add(btnAgendar);

            JButton btnModificar = new JButton("Modificar Cita");
            btnModificar.addActionListener(e -> modificarCitaDialog());
            panelMenu.add(btnModificar);

            JButton btnCancelar = new JButton("Cancelar Cita");
            btnCancelar.addActionListener(e -> cancelarCitaDialog());
            panelMenu.add(btnCancelar);

            JButton btnCrearConsul = new JButton("Registrar Consultorio");
            btnCrearConsul.addActionListener(e -> crearConsultorioDialog());
            panelMenu.add(btnCrearConsul);

            JButton btnListarConsul = new JButton("Listar Consultorios");
            btnListarConsul.addActionListener(e -> listarConsultorios());
            panelMenu.add(btnListarConsul);

            JButton btnDisponibilidad = new JButton("Consultar Disponibilidad");
            btnDisponibilidad.addActionListener(e -> consultarDisponibilidadDialog());
            panelMenu.add(btnDisponibilidad);

            JButton btnReporte = new JButton("Generar Reporte Simple");
            btnReporte.addActionListener(e -> generarReporteSimple());
            panelMenu.add(btnReporte);
        } else if (usuarioActual instanceof Paciente) {
            JButton btnVerCitas = new JButton("Ver Mis Citas");
            btnVerCitas.addActionListener(e -> listarCitasPaciente(((Paciente) usuarioActual).getId()));
            panelMenu.add(btnVerCitas);

            JButton btnReservar = new JButton("Reservar Cita");
            btnReservar.addActionListener(e -> agendarCitaDialog(false));
            panelMenu.add(btnReservar);

            JButton btnReprogramar = new JButton("Reprogramar Cita");
            btnReprogramar.addActionListener(e -> reprogramarCitaDialog());
            panelMenu.add(btnReprogramar);

            JButton btnCancelarP = new JButton("Cancelar Cita");
            btnCancelarP.addActionListener(e -> cancelarCitaDialog());
            panelMenu.add(btnCancelarP);

            JButton btnHistoria = new JButton("Ver Historial Clínico");
            btnHistoria.addActionListener(e -> verHistoria(((Paciente) usuarioActual).getId()));
            panelMenu.add(btnHistoria);
        } else if (usuarioActual instanceof Medico) {
            JButton btnAgenda = new JButton("Ver Agenda");
            btnAgenda.addActionListener(e -> verAgendaMedico(((Medico) usuarioActual).getId()));
            panelMenu.add(btnAgenda);

            JButton btnMarcar = new JButton("Marcar Cita Atendida/No Asistió");
            btnMarcar.addActionListener(e -> marcarCitaDialog());
            panelMenu.add(btnMarcar);

            JButton btnAgregarRegistro = new JButton("Agregar Registro al Historial");
            btnAgregarRegistro.addActionListener(e -> agregarRegistroDialog());
            panelMenu.add(btnAgregarRegistro);

            JButton btnAsignarEspecialidad = new JButton("Asignar mi Especialidad");
            btnAsignarEspecialidad.addActionListener(e -> mostrarAsignarEspecialidadMedico());
            panelMenu.add(btnAsignarEspecialidad);
        }

        JButton btnVolver = new JButton("Volver al Login");
        btnVolver.addActionListener(e -> volverLogin());
        panelMenu.add(btnVolver);

        add(panelMenu, BorderLayout.SOUTH);
        revalidate();
        repaint();
    }

    private void listarConsultorios() {
        List<Consultorio> lista = citaController.getService().listarConsultorios();

        if (lista.isEmpty()) {
            txtOutput.append("No hay consultorios registrados.\n");
            return;
        }

        txtOutput.append("\n--- CONSULTORIOS ---\n");
        for (Consultorio c : lista) {
            txtOutput.append(
                    "ID: " + c.getId() +
                            " | Nombre: " + c.getNumero() +
                            " | Especialidad: " + c.getEspecialidadId() +
                            " | Ubicación: " + c.getSede() + "\n"
            );
        }
    }

    private void crearConsultorioDialog() {
        JDialog dialog = new JDialog(this, "Crear Consultorio", true);
        dialog.setLayout(new GridLayout(0, 2));

        JTextField txtId = new JTextField();
        JTextField txtNumero = new JTextField();
        JTextField txtEspecialidadId = new JTextField();
        JTextField txtSede = new JTextField();

        dialog.add(new JLabel("ID Consultorio:"));
        dialog.add(txtId);

        dialog.add(new JLabel("Numero del consultorio:"));
        dialog.add(txtNumero);

        dialog.add(new JLabel("Especialidad:"));
        dialog.add(txtEspecialidadId);

        dialog.add(new JLabel("Sede:"));
        dialog.add(txtSede);

        JButton btnCrear = new JButton("Crear");
        btnCrear.addActionListener(e -> {
            String id = txtId.getText().trim();
            String numero = txtNumero.getText().trim();
            String especialidadId = txtEspecialidadId.getText().trim();
            String sede = txtSede.getText().trim();

            if (id.isEmpty() || numero.isEmpty()) {
                txtOutput.append("⚠ El ID y nombre son obligatorios.\n");
                return;
            }

            Consultorio c = new Consultorio(id, numero,especialidadId, sede);
            citaController.getService().agregarConsultorio(c);

            txtOutput.append("✔ Consultorio registrado y aprovado para uso: " + "Consultorio " +numero + "\n");
            dialog.dispose();
        });

        dialog.add(btnCrear);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void listarEspecialidades() {
        var especialidades = usuarioController.getSesionService()
                .listarEspecialidades();

        if (especialidades.isEmpty()) {
            txtOutput.append("No hay especialidades registradas.\n");
            return;
        }

        txtOutput.append("Especialidades:\n");
        especialidades.forEach(e ->
                txtOutput.append("ID: " + e.getId() + " - Nombre: " + e.getNombre() + "\n")
        );
    }

    private void mostrarAsignarEspecialidadMedico() {

        if (usuarioActual == null || !(usuarioActual instanceof Medico)) {
            JOptionPane.showMessageDialog(this, "Solo un médico puede usar esta opción.");
            return;
        }

        String especialidadId = JOptionPane.showInputDialog(
                this, "Ingrese el ID de la Especialidad a asignar:"
        );

        if (especialidadId == null || especialidadId.isBlank()) {
            JOptionPane.showMessageDialog(this, "ID inválido.");
            return;
        }

        boolean ok = usuarioController.getSesionService()
                .asignarEspecialidadAMedico(
                        usuarioActual.getId(),
                        especialidadId
                );

        if (ok) {
            JOptionPane.showMessageDialog(this, "Especialidad asignada correctamente.");
        } else {
            JOptionPane.showMessageDialog(this, "Error: Especialidad no encontrada.");
        }
    }

    private void volverLogin() {
        usuarioActual = null;
        txtOutput.setText("");
        remove(panelMenu);
        add(panelLogin, BorderLayout.NORTH);
        revalidate();
        repaint();
    }

    // Implementaciones de acciones (similares a ConsolaView, pero con dialogs)
    private void listarUsuarios() {
        StringBuilder sb = new StringBuilder("Usuarios:\n");

        usuarioController.listarUsuarios().forEach(u -> {
            sb.append(u.getId())
                    .append(" - ")
                    .append(u.getNombre())
                    .append(" (")
                    .append(u.getClass().getSimpleName())
                    .append(")");

            // Mostrar especialidad SOLO si es un médico
            if (u instanceof Medico medico) {
                sb.append(" | Especialidad: ").append(medico.getEspecialidadId());
            }

            sb.append(" Estado:")
                    .append(u.isActivo() ? "Activo" : "Bloqueado")
                    .append("\n");
        });

        txtOutput.append(sb.toString());
    }


    private void crearUsuarioDialog() {
        JDialog dialog = new JDialog(this, "Crear Usuario", true);
        dialog.setLayout(new GridLayout(0, 2));
        JTextField txtTipo = new JTextField();
        JTextField txtId = new JTextField();
        JTextField txtNombre = new JTextField();
        JTextField txtCorreo = new JTextField();
        JTextField txtPwd = new JTextField();
        dialog.add(new JLabel("Tipo (paciente/medico/recepcionista/administrador):"));
        dialog.add(txtTipo);
        dialog.add(new JLabel("ID:"));
        dialog.add(txtId);
        dialog.add(new JLabel("Nombre:"));
        dialog.add(txtNombre);
        dialog.add(new JLabel("Correo:"));
        dialog.add(txtCorreo);
        dialog.add(new JLabel("Contraseña:"));
        dialog.add(txtPwd);
        JButton btnCrear = new JButton("Crear");
        btnCrear.addActionListener(e -> {
            String tipo = txtTipo.getText().trim().toLowerCase();
            String id = txtId.getText().trim();
            String nombre = txtNombre.getText().trim();
            String correo = txtCorreo.getText().trim();
            String pwd = txtPwd.getText().trim();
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
                    txtOutput.append("Tipo inválido\n");
                    return;
            }
            usuarioController.crearUsuario(u, pwd);
            txtOutput.append("Usuario creado.\n");
            dialog.dispose();
        });
        dialog.add(btnCrear);
        dialog.pack();
        dialog.setVisible(true);
    }

    private void activarUsuarioDialog() {
        String id = JOptionPane.showInputDialog("ID usuario a activar:");
        if (id != null) {
            usuarioController.activarUsuario(id);
            txtOutput.append("Usuario activado.\n");
        }
    }

    private void bloquearUsuarioDialog() {
        String id = JOptionPane.showInputDialog("ID usuario a bloquear:");
        if (id != null) {
            usuarioController.bloquearUsuario(id);
            txtOutput.append("Usuario bloqueado.\n");
        }
    }

    private void verResumenCitas() {
        var resumen = reporteService.resumenPorEstado(citaController.getService().listarTodas());
        txtOutput.append("Resumen: " + resumen + "\n");
    }

    private void registrarPacienteDialog() {
        JDialog dialog = new JDialog(this, "Registrar Paciente", true);
        dialog.setLayout(new GridLayout(0, 2));
        JTextField txtId = new JTextField();
        JTextField txtNombre = new JTextField();
        JTextField txtCorreo = new JTextField();
        dialog.add(new JLabel("ID:"));
        dialog.add(txtId);
        dialog.add(new JLabel("Nombre:"));
        dialog.add(txtNombre);
        dialog.add(new JLabel("Correo:"));
        dialog.add(txtCorreo);
        JButton btnRegistrar = new JButton("Registrar");
        btnRegistrar.addActionListener(e -> {
            String id = txtId.getText().trim();
            String nombre = txtNombre.getText().trim();
            String correo = txtCorreo.getText().trim();
            Paciente p = new Paciente(id, nombre, correo, null, "", "");
            citaController.getService().agregarPaciente(p);
            usuarioController.crearUsuario(p, "password");
            txtOutput.append("Paciente registrado.\n");
            dialog.dispose();
        });
        dialog.add(btnRegistrar);
        dialog.pack();
        dialog.setVisible(true);
    }

    private void agendarCitaDialog(boolean porRecepcionista) {
        JDialog dialog = new JDialog(this, "Reservar Cita", true);
        dialog.setLayout(new GridLayout(0, 2));

        JTextField txtCidCita = new JTextField();   // ← ID CITA ESCRITO POR EL USUARIO
        JTextField txtPid = new JTextField();
        JTextField txtMid = new JTextField();
        JTextField txtFecha = new JTextField();
        JTextField txtConsultorio = new JTextField();

        dialog.add(new JLabel("ID Cita:"));
        dialog.add(txtCidCita);

        dialog.add(new JLabel("ID Paciente:"));
        dialog.add(txtPid);

        dialog.add(new JLabel("ID Médico:"));
        dialog.add(txtMid);

        if (porRecepcionista) {
            dialog.add(new JLabel("ID Consultorio:"));
            dialog.add(txtConsultorio);

            dialog.add(new JLabel("Inicio (yyyy-MM-dd HH:mm):"));
            dialog.add(txtFecha);

        } else {
            dialog.add(new JLabel("Fecha de la cita (yyyy-MM-dd):"));
            dialog.add(txtFecha);

            dialog.add(new JLabel("ID Consultorio:"));
            dialog.add(txtConsultorio);
        }

        JButton btnAgendar = new JButton("Crear Cita");

        btnAgendar.addActionListener(e -> {
            String citaId = txtCidCita.getText().trim();
            String pid = txtPid.getText().trim();
            String mid = txtMid.getText().trim();
            String cid = txtConsultorio.getText().trim();
            String fechaStr = txtFecha.getText().trim();

            if (citaId.isEmpty()) {
                txtOutput.append("Debe ingresar un ID de cita.\n");
                return;
            }

            LocalDateTime inicio;

            try {
                if (porRecepcionista) {
                    inicio = LocalDateTime.parse(fechaStr, fmt);
                } else {
                    LocalDate fecha = LocalDate.parse(fechaStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    inicio = fecha.atTime(9, 0);
                }
            } catch (Exception ex) {
                txtOutput.append("Fecha inválida.\n");
                return;
            }

            Optional<Cita> opt = citaController.reservar(
                    citaId,
                    pid,
                    mid,
                    cid,
                    inicio,
                    CitaService.DURACION_ESTANDAR_MIN,
                    "Consulta"
            );

            if (opt.isPresent()) {
                Cita c = opt.get();
                txtOutput.append("Cita creada: " + c + "\n");
            } else {
                txtOutput.append("No fue posible reservar.\n");
            }

            dialog.dispose();
        });

        dialog.add(btnAgendar);
        dialog.pack();
        dialog.setVisible(true);
    }



    private void modificarCitaDialog() {
        JDialog dialog = new JDialog(this, "Modificar Cita", true);
        dialog.setLayout(new GridLayout(0, 2));
        JTextField txtId = new JTextField();
        JTextField txtFecha = new JTextField();
        dialog.add(new JLabel("ID Cita:"));
        dialog.add(txtId);
        dialog.add(new JLabel("Nueva Fecha (yyyy-MM-dd HH:mm):"));
        dialog.add(txtFecha);
        JButton btnModificar = new JButton("Modificar");
        btnModificar.addActionListener(e -> {
            String id = txtId.getText().trim();
            String f = txtFecha.getText().trim();
            LocalDateTime nInicio;
            try {
                nInicio = LocalDateTime.parse(f, fmt);
            } catch (Exception ex) {
                txtOutput.append("Formato inválido\n");
                return;
            }
            Optional<Cita> res = citaController.reprogramar(id, nInicio);
            if (res.isPresent()) {
                notiService.enviarCorreo(res.get().getPaciente().getCorreo(), "Reprogramación cita",
                        "Su cita fue reprogramada: " + res.get());
                txtOutput.append("Cita reprogramada: " + res.get() + "\n");
            } else {
                txtOutput.append("No se pudo reprogramar.\n");
            }
            dialog.dispose();
        });
        dialog.add(btnModificar);
        dialog.pack();
        dialog.setVisible(true);
    }

    private void reprogramarCitaDialog() {
        modificarCitaDialog();
    }

    private void cancelarCitaDialog() {
        String id = JOptionPane.showInputDialog("ID cita a cancelar:");
        if (id != null) {
            Optional<Cita> res = citaController.cancelar(id, "Cancelado por usuario");
            if (res.isPresent()) {
                notiService.enviarCorreo(res.get().getPaciente().getCorreo(), "Cancelación de cita",
                        "Su cita fue cancelada: " + res.get());
                txtOutput.append("Cita cancelada.\n");
            } else {
                txtOutput.append("No se encontró la cita.\n");
            }
        }
    }

    private void consultarDisponibilidadDialog() {
        JDialog dialog = new JDialog(this, "Consultar Disponibilidad", true);
        dialog.setLayout(new GridLayout(0, 2));
        JTextField txtMid = new JTextField();
        JSpinner spinnerFecha = new JSpinner(new SpinnerDateModel());
        JSpinner spinnerHora = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editorFecha = new JSpinner.DateEditor(spinnerFecha, "yyyy-MM-dd");
        JSpinner.DateEditor editorHora = new JSpinner.DateEditor(spinnerHora, "HH:mm");
        spinnerFecha.setEditor(editorFecha);
        spinnerHora.setEditor(editorHora);
        dialog.add(new JLabel("ID Médico:"));
        dialog.add(txtMid);
        dialog.add(new JLabel("Fecha:"));
        dialog.add(spinnerFecha);
        dialog.add(new JLabel("Hora:"));
        dialog.add(spinnerHora);
        JButton btnConsultar = new JButton("Consultar");
        btnConsultar.addActionListener(e -> {
            String mid = txtMid.getText().trim();
            java.util.Date fecha = (java.util.Date) spinnerFecha.getValue();
            java.util.Date hora = (java.util.Date) spinnerHora.getValue();
            LocalDateTime inicio = LocalDateTime.ofInstant(fecha.toInstant(), java.time.ZoneId.systemDefault())
                    .withHour(hora.getHours())
                    .withMinute(hora.getMinutes());
            boolean disp = citaController.medicoDisponible(mid, inicio, CitaService.DURACION_ESTANDAR_MIN);
            String resp;
            if(disp){resp="El medico está disponible";}else{resp="El medico no está disponible";}
            txtOutput.append("\nDisponibilidad: " + resp + "\n");
            dialog.dispose();
        });
        dialog.add(btnConsultar);
        dialog.pack();
        dialog.setVisible(true);
    }

    private void generarReporteSimple() {
        var resumen = reporteService.resumenPorEstado(citaController.getService().listarTodas());
        txtOutput.append("Reporte: " + resumen + "\n");
    }

    private void listarCitasPaciente(String pid) {
        List<Cita> citas = citaController.listarPorPaciente(pid);
        if (citas.isEmpty()) {
            txtOutput.append("No hay citas.\n");
        } else {
            txtOutput.append("Citas:\n");
            citas.forEach(c -> txtOutput.append(c.toString() + "\n"));
        }
    }

    private void verHistoria(String pacienteId) {
        var opt = historiaService.obtenerPorPacienteId(pacienteId);
        if (opt.isEmpty()) {
            txtOutput.append("No existe historia clínica.\n");
        } else {
            HistoriaClinica h = opt.get();
            txtOutput.append("Registros: " + h.getRegistros() + "\n");
            txtOutput.append("Archivos: " + h.getArchivos().stream().map(a -> a.getNombre()).toList() + "\n");
            txtOutput.append("Recetas: " + h.getRecetas().size() + "\n");
        }
    }

    private void verAgendaMedico(String mid) {
        List<Cita> citas = citaController.listarPorMedico(mid);
        txtOutput.append("Agenda:\n");
        citas.forEach(c -> txtOutput.append(c.toString() + "\n"));
    }

    private void crearEspecialidadDialog() {
        JDialog dialog = new JDialog(this, "Crear Especialidad", true);
        dialog.setLayout(new GridLayout(0, 2));

        JTextField txtId = new JTextField();
        JTextField txtNombre = new JTextField();

        dialog.add(new JLabel("ID Especialidad:"));
        dialog.add(txtId);

        dialog.add(new JLabel("Nombre:"));
        dialog.add(txtNombre);

        JButton btnCrear = new JButton("Crear");
        btnCrear.addActionListener(e -> {
            String id = txtId.getText().trim();
            String nombre = txtNombre.getText().trim();

            if (id.isEmpty() || nombre.isEmpty()) {
                txtOutput.append("⚠ Todos los campos son obligatorios\n");
                return;
            }

            boolean ok = usuarioController.getSesionService()
                    .crearEspecialidad(new Especialidad(id, nombre));

            if (ok) {
                txtOutput.append("Especialidad creada: " + nombre + "\n");
            } else {
                txtOutput.append("Ya existe una especialidad con ese ID\n");
            }

            dialog.dispose();
        });

        dialog.add(btnCrear);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }



    private void marcarCitaDialog() {
        JDialog dialog = new JDialog(this, "Marcar Cita", true);
        dialog.setLayout(new GridLayout(0, 2));
        JTextField txtId = new JTextField();
        JTextField txtEstado = new JTextField();
        dialog.add(new JLabel("ID Cita:"));
        dialog.add(txtId);
        dialog.add(new JLabel("Estado (ATENDIDA/NO_ASISTIO/PENDIENTE):"));
        dialog.add(txtEstado);
        JButton btnMarcar = new JButton("Marcar");
        btnMarcar.addActionListener(e -> {
            String id = txtId.getText().trim();
            String eStr = txtEstado.getText().trim().toUpperCase();
            Optional<Cita> oc = citaController.getService().listarTodas().stream().filter(c ->
                    c.getId().equals(id)).findFirst();
            if (oc.isPresent()) {
                try {
                    oc.get().setEstado(Cita.Estado.valueOf(eStr));
                    txtOutput.append("Estado actualizado.\n");
                } catch (Exception ex) {
                    txtOutput.append("Estado inválido\n");
                }
            } else {
                txtOutput.append("Cita no encontrada.\n");
            }
            dialog.dispose();
        });
        dialog.add(btnMarcar);
        dialog.pack();
        dialog.setVisible(true);
    }

    private void agregarRegistroDialog() {
        JDialog dialog = new JDialog(this, "Agregar Registro", true);
        dialog.setLayout(new GridLayout(0, 2));
        JTextField txtPid = new JTextField();
        JTextField txtTexto = new JTextField();
        dialog.add(new JLabel("ID Paciente:"));
        dialog.add(txtPid);
        dialog.add(new JLabel("Texto Registro:"));
        dialog.add(txtTexto);
        JButton btnAgregar = new JButton("Agregar");
        btnAgregar.addActionListener(e -> {
            String pid = txtPid.getText().trim();
            String txt = txtTexto.getText().trim();
            historiaService.agregarRegistro(pid, txt);
            txtOutput.append("Registro agregado.\n");
            dialog.dispose();
        });
        dialog.add(btnAgregar);
        dialog.pack();
        dialog.setVisible(true);
    }
}
