package com.miempresa.citasmedicas.service;

import com.miempresa.citasmedicas.model.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio de citas (memoria) con soporte de disponibilidad por médico/consultorio y búsqueda por especialidad.
 */
public class CitaService {
    private final List<Cita> citas = new ArrayList<>();
    private final List<Paciente> pacientes = new ArrayList<>();
    private final List<Medico> medicos = new ArrayList<>();
    private final List<Consultorio> consultorios = new ArrayList<>();
    private final List<Especialidad> especialidades = new ArrayList<>();

    public static final int DURACION_ESTANDAR_MIN = 30;

    /*
    public CitaService() {
        // datos de ejemplo
        especialidades.add(new Especialidad("ESP1", "Medicina General"));
        especialidades.add(new Especialidad("ESP2", "Cardiología"));

        Paciente p1 = new Paciente("P1", "Ana Perez", "ana@ejemplo.com", null, "300111222", "Calle 1");
        pacientes.add(p1);

        Medico m1 = new Medico("M1", "Dra. Lucia", "lucia@hospital.com", "ESP1", Collections.emptyList());
        medicos.add(m1);

        consultorios.add(new Consultorio("C1", "101", "ESP1", "Sede Centro"));
    }
     */

    // Listados básicos
    public List<Paciente> listarPacientes() { return Collections.unmodifiableList(pacientes); }
    public List<Medico> listarMedicos() { return Collections.unmodifiableList(medicos); }
    public List<Consultorio> listarConsultorios() { return Collections.unmodifiableList(consultorios); }
    public List<Especialidad> listarEspecialidades() { return Collections.unmodifiableList(especialidades); }
    public List<Cita> listarTodas() { return Collections.unmodifiableList(citas); }

    public void agregarPaciente(Paciente p) { pacientes.add(p); }
    public void agregarMedico(Medico m) { medicos.add(m); }
    public void agregarConsultorio(Consultorio c) { consultorios.add(c); }
    public void agregarEspecialidad(Especialidad e) { especialidades.add(e); }

    public Optional<Cita> reservarCita(String citaId, String pacienteId, String medicoId, String consultorioId,
                                      LocalDateTime inicio, int duracionMin, String tipoIngreso) {
        if (inicio.isBefore(LocalDateTime.now())) return Optional.empty();

        Paciente paciente = findPacienteById(pacienteId);
        Medico medico = findMedicoById(medicoId);
        Consultorio consultorio = findConsultorioById(consultorioId);
        if (paciente == null || medico == null || consultorio == null) return Optional.empty();

        // Crear cita con ID ingresado por el usuario
        Cita nueva = new Cita(citaId, paciente, medico, consultorio, inicio, duracionMin, tipoIngreso);

        // Verificar conflictos
        boolean conflict = citas.stream()
                .filter(c -> c.getEstado() == Cita.Estado.PROGRAMADA)
                .anyMatch(existing -> (existing.getMedico().getId().equals(medicoId)
                        || existing.getConsultorio().getId().equals(consultorioId))
                        && existing.overlapsWith(nueva));

        if (conflict) return Optional.empty();

        citas.add(nueva);
        return Optional.of(nueva);
    }

    public Optional<Cita> cancelarCita(String citaId, String motivo) {
        Optional<Cita> opt = citas.stream().filter(c -> c.getId().equals(citaId)).findFirst();
        opt.ifPresent(c -> c.setEstado(Cita.Estado.CANCELADA));
        return opt;
    }

    public Optional<Cita> reprogramarCita(String citaId, LocalDateTime nuevoInicio) {
        Optional<Cita> opt = citas.stream().filter(c -> c.getId().equals(citaId)).findFirst();
        if (opt.isEmpty()) return Optional.empty();
        Cita cita = opt.get();
        if (nuevoInicio.isBefore(LocalDateTime.now())) return Optional.empty();

        Cita copia = new Cita(cita.getId(), cita.getPaciente(), cita.getMedico(), cita.getConsultorio(),
                nuevoInicio, cita.getDuracionMin(), cita.getTipoIngreso());

        boolean conflict = citas.stream()
                .filter(c -> c.getEstado() == Cita.Estado.PROGRAMADA && !c.getId().equals(citaId))
                .anyMatch(existing -> (existing.getMedico().getId().equals(cita.getMedico().getId())
                        || existing.getConsultorio().getId().equals(cita.getConsultorio().getId()))
                        && existing.overlapsWith(copia));
        if (conflict) return Optional.empty();

        cita.setInicio(nuevoInicio);
        return Optional.of(cita);
    }

    public List<Cita> listarPorPaciente(String pacienteId) {
        return citas.stream()
                .filter(c -> c.getPaciente().getId().equals(pacienteId) && c.getEstado() == Cita.Estado.PROGRAMADA)
                .collect(Collectors.toList());
    }

    public List<Cita> listarPorMedico(String medicoId) {
        return citas.stream()
                .filter(c -> c.getMedico().getId().equals(medicoId) && c.getEstado() == Cita.Estado.PROGRAMADA)
                .collect(Collectors.toList());
    }

    public Optional<Consultorio> crearConsultorio(String numero, String especialidadId, String sede) {
        // Validar campos vacíos
        if (numero == null || numero.isBlank() ||
                especialidadId == null || especialidadId.isBlank() ||
                sede == null || sede.isBlank()) {
            return Optional.empty();
        }

        // Validar que la especialidad exista
        boolean existeEsp = especialidades.stream()
                .anyMatch(e -> e.getId().equalsIgnoreCase(especialidadId));

        if (!existeEsp) return Optional.empty();

        // Validar que NO exista un consultorio con ese número
        boolean existeConsultorio = consultorios.stream()
                .anyMatch(c -> c.getNumero().equalsIgnoreCase(numero));

        if (existeConsultorio) return Optional.empty();

        // Crear consultorio
        String id = "C" + (consultorios.size() + 1);

        Consultorio nuevo = new Consultorio(id, numero, especialidadId, sede);

        consultorios.add(nuevo);

        return Optional.of(nuevo);
    }

    public void listarConsultoriosFormateado() {
        if (consultorios.isEmpty()) {
            System.out.println("No hay consultorios registrados.");
            return;
        }

        System.out.println("\n=== LISTA DE CONSULTORIOS ===");

        for (Consultorio c : consultorios) {
            // Buscar nombre de la especialidad
            String nombreEspecialidad = especialidades.stream()
                    .filter(e -> e.getId().equals(c.getEspecialidadId()))
                    .map(Especialidad::getNombre)
                    .findFirst()
                    .orElse("Desconocida");

            System.out.println("ID: " + c.getId());
            System.out.println("Número: " + c.getNumero());
            System.out.println("Especialidad: " + nombreEspecialidad + " (" + c.getEspecialidadId() + ")");
            System.out.println("Sede: " + c.getSede());
            System.out.println("-----------------------------------");
        }
    }

    public List<Consultorio> buscarConsultoriosPorEspecialidad(String especialidadId) {
        return consultorios.stream()
                .filter(c -> c.getEspecialidadId().equals(especialidadId))
                .collect(Collectors.toList());
    }

    // disponibilidad simple por médico (sin horas exactas, se verifica solapamientos)
    public boolean medicoDisponible(String medicoId, LocalDateTime inicio, int duracionMin) {
        Cita temp = new Cita("TMP", null, findMedicoById(medicoId), null, inicio, duracionMin, "");
        return citas.stream()
                .filter(c -> c.getEstado() == Cita.Estado.PROGRAMADA && c.getMedico().getId().equals(medicoId))
                .noneMatch(existing -> existing.overlapsWith(temp));
    }

    private Paciente findPacienteById(String id) {
        return pacientes.stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null);
    }

    private Medico findMedicoById(String id) {
        return medicos.stream().filter(m -> m.getId().equals(id)).findFirst().orElse(null);
    }

    private Consultorio findConsultorioById(String id) {
        return consultorios.stream().filter(c -> c.getId().equals(id)).findFirst().orElse(null);
    }
}
