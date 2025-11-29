package co.edu.usco.pw.spring_restful_swagger.controller;

import co.edu.usco.pw.spring_restful_swagger.model.*;
import co.edu.usco.pw.spring_restful_swagger.service.CitaService;
import co.edu.usco.pw.spring_restful_swagger.service.UsuarioService;
import co.edu.usco.pw.spring_restful_swagger.repository.ServicioRepository;
import co.edu.usco.pw.spring_restful_swagger.service.EventoDoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Controller
@RequestMapping("/doctor")
public class DoctorController {

    private static final DateTimeFormatter DATETIME_INPUT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Autowired
    private CitaService citaService;

    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private EventoDoctorService eventoDoctorService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public String panelDoctor(Model model) {
        Usuario doctor = obtenerUsuarioAutenticado();
        List<Cita> todasCitas = citaService.buscarPorDoctor(doctor);
        List<Cita> citasHoy = citaService.buscarPorDoctorYFecha(doctor, LocalDate.now());

        List<Cita> proximas = todasCitas.stream()
                .filter(c -> !c.getFecha().isBefore(LocalDate.now()))
                .sorted(Comparator.comparing(Cita::getFecha).thenComparing(Cita::getHora))
                .toList();

        List<Cita> proximasLimitadas = proximas.stream().limit(5).toList();
        Cita siguienteCita = proximas.stream().findFirst().orElse(null);

        Map<Long, Usuario> pacientesAtendidos = todasCitas.stream()
                .filter(c -> c.getEstado() == EstadoCita.COMPLETADA)
                .map(Cita::getPaciente)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Usuario::getId, usuario -> usuario, (existing, replacement) -> existing, LinkedHashMap::new));

        model.addAttribute("doctor", doctor);
        DetalleDoctor detalle = doctor.getDetalleDoctor();
        model.addAttribute("detalleDoctor", detalle);
        String doctorNombreCompleto = detalle != null && detalle.getNombre() != null && detalle.getApellido() != null
                ? "Dr. " + detalle.getNombre() + " " + detalle.getApellido()
                : "Dr. " + doctor.getNombre() + " " + doctor.getApellido();
        model.addAttribute("doctorNombreCompleto", doctorNombreCompleto);
        model.addAttribute("citasHoyCount", citasHoy.size());
        model.addAttribute("pacientesAtendidosCount", pacientesAtendidos.size());
        model.addAttribute("siguienteCita", siguienteCita);
        model.addAttribute("siguientePacienteNombre",
                siguienteCita != null && siguienteCita.getPaciente() != null
                        ? siguienteCita.getPaciente().getNombre() + " " + siguienteCita.getPaciente().getApellido()
                        : null);
        model.addAttribute("proximasCitas", proximasLimitadas);
        model.addAttribute("totalCitasPendientes", todasCitas.stream()
                .filter(c -> c.getEstado() == EstadoCita.PENDIENTE).count());
        List<Map<String, String>> citasCalendario = proximas.stream()
                .map(cita -> {
                    Usuario paciente = cita.getPaciente();
                    String nombrePaciente = paciente != null
                            ? (paciente.getNombre() + " " + paciente.getApellido())
                            : "Paciente sin nombre";
                    return Map.of(
                            "fecha", cita.getFecha().toString(),
                            "estado", cita.getEstado() != null ? cita.getEstado().name() : "PENDIENTE",
                            "paciente", nombrePaciente
                    );
                })
                .toList();
        List<EventoDoctor> eventosCalendario = eventoDoctorService.listarPorDoctor(doctor);
        List<Map<String, String>> eventosParaCalendario = eventosCalendario.stream()
                .map(evento -> Map.of(
                        "fecha", evento.getFechaInicio().toLocalDate().toString(),
                        "titulo", evento.getTitulo() != null ? evento.getTitulo() : "Evento",
                        "tipo", evento.getTipo() != null ? evento.getTipo() : "agenda"
                ))
                .toList();
        LocalDate ahora = LocalDate.now();
        Map<String, List<Map<String, String>>> citasPorFecha = citasCalendario.stream()
                .collect(Collectors.groupingBy(entry -> entry.get("fecha")));
        Map<String, List<Map<String, String>>> eventosPorFecha = eventosParaCalendario.stream()
                .collect(Collectors.groupingBy(entry -> entry.get("fecha")));
        LocalDate primerDia = ahora.withDayOfMonth(1);
        int totalDias = ahora.lengthOfMonth();
        int primerDiaSemana = primerDia.getDayOfWeek().getValue();
        List<Map<String, Object>> celdasCalendario = new ArrayList<>();
        for (int i = 1; i < primerDiaSemana; i++) {
            celdasCalendario.add(Map.of("empty", true));
        }
        for (int dia = 1; dia <= totalDias; dia++) {
            LocalDate fechaActual = primerDia.plusDays(dia - 1);
            String claveFecha = fechaActual.toString();
            Map<String, Object> celda = new HashMap<>();
            celda.put("empty", false);
            celda.put("dia", dia);
            celda.put("fecha", claveFecha);
            celda.put("citas", citasPorFecha.getOrDefault(claveFecha, List.of()));
            celda.put("eventos", eventosPorFecha.getOrDefault(claveFecha, List.of()));
            celdasCalendario.add(celda);
        }
        while (celdasCalendario.size() % 7 != 0) {
            celdasCalendario.add(Map.of("empty", true));
        }
        List<List<Map<String, Object>>> calendarioSemanas = new ArrayList<>();
        List<Map<String, Object>> semanaActual = new ArrayList<>();
        for (Map<String, Object> celda : celdasCalendario) {
            semanaActual.add(celda);
            if (semanaActual.size() == 7) {
                calendarioSemanas.add(semanaActual);
                semanaActual = new ArrayList<>();
            }
        }
        String nombreMes = ahora.getMonth().getDisplayName(TextStyle.FULL, new Locale("es"));
        model.addAttribute("calendarioMesNombre", nombreMes.substring(0, 1).toUpperCase() + nombreMes.substring(1));
        model.addAttribute("calendarioAnio", ahora.getYear());
        model.addAttribute("calendarioSemanas", calendarioSemanas);
        model.addAttribute("citasCalendario", citasCalendario);
        model.addAttribute("eventosCalendario", eventosParaCalendario);
        return "doctor/dashboard";
    }

    // Compatibilidad con enlaces a /doctor/dashboard
    @GetMapping("/dashboard")
    public String dashboardRedirect() {
        return "redirect:/doctor";
    }

    @PostMapping("/eventos/guardar")
    public String guardarEvento(
            @RequestParam String titulo,
            @RequestParam(required = false) String descripcion,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            @RequestParam(defaultValue = "consulta") String tipo,
            RedirectAttributes redirectAttributes) {

        try {
            Usuario doctor = obtenerUsuarioAutenticado();
            LocalDateTime ahora = LocalDateTime.now();
            if (fechaInicio.isBefore(ahora) || fechaFin.isBefore(ahora)) {
                throw new IllegalArgumentException("Las fechas no pueden ser anteriores al momento actual");
            }
            if (!fechaFin.isAfter(fechaInicio)) {
                throw new IllegalArgumentException("La fecha de fin debe ser posterior a la fecha de inicio");
            }
            EventoDoctor evento = new EventoDoctor();
            evento.setDoctor(doctor);
            evento.setTitulo(titulo);
            evento.setDescripcion(descripcion);
            evento.setTipo(tipo);
            evento.setFechaInicio(fechaInicio);
            evento.setFechaFin(fechaFin);

            eventoDoctorService.guardar(evento);
            redirectAttributes.addFlashAttribute("success", "Evento guardado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo guardar el evento: " + e.getMessage());
        }

        return "redirect:/doctor/agenda";
    }

    @GetMapping("/agenda")
    public String agendaDoctor(Model model,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                               @RequestParam(required = false) String estado) {
        Usuario doctor = obtenerUsuarioAutenticado();
        EstadoCita estadoEnum = null;
        if (estado != null && !estado.isBlank()) {
            estadoEnum = EstadoCita.valueOf(estado);
        }

        List<Cita> citas;
        if (fecha != null && estadoEnum != null) {
            citas = citaService.buscarPorDoctorYFechaYEstado(doctor, fecha, estadoEnum);
        } else if (fecha != null) {
            citas = citaService.buscarPorDoctorYFecha(doctor, fecha);
        } else if (estadoEnum != null) {
            citas = citaService.buscarPorDoctorYEstado(doctor, estadoEnum);
        } else {
            citas = citaService.buscarPorDoctor(doctor);
        }

        var citasFiltradas = citas.stream()
                .filter(c -> !c.getFecha().isBefore(LocalDate.now()))
                .sorted(Comparator.comparing(Cita::getFecha).thenComparing(Cita::getHora))
                .toList();

        model.addAttribute("agendaCitas", citasFiltradas);
        model.addAttribute("doctorNombre", doctor.getNombre());
        model.addAttribute("eventos", eventoDoctorService.listarPorDoctor(doctor));
        model.addAttribute("minDateTime", LocalDateTime.now().format(DATETIME_INPUT_FORMATTER));
        model.addAttribute("filtroFecha", fecha);
        model.addAttribute("filtroEstado", estado);
        return "doctor/agenda";
    }

    @PostMapping("/eventos/editar")
    public String editarEvento(
            @RequestParam Long id,
            @RequestParam String titulo,
            @RequestParam(required = false) String descripcion,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            @RequestParam(defaultValue = "consulta") String tipo,
            RedirectAttributes redirectAttributes) {
        try {
            Usuario doctor = obtenerUsuarioAutenticado();
            EventoDoctor eventoExistente = eventoDoctorService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Evento no encontrado"));
            if (!eventoExistente.getDoctor().getId().equals(doctor.getId())) {
                throw new AccessDeniedException("No tiene permiso para modificar este evento");
            }
            if (fechaInicio.isBefore(LocalDateTime.now()) || fechaFin.isBefore(LocalDateTime.now())) {
                throw new IllegalArgumentException("Las fechas no pueden ser anteriores al momento actual");
            }
            if (!fechaFin.isAfter(fechaInicio)) {
                throw new IllegalArgumentException("La fecha de fin debe ser posterior a la fecha de inicio");
            }
            boolean conflicto = eventoDoctorService.buscarConflictos(doctor, fechaInicio, fechaFin)
                    .stream()
                    .anyMatch(e -> !e.getId().equals(id));
            if (conflicto) {
                throw new IllegalArgumentException("Ya existe otro evento en ese horario");
            }

            eventoExistente.setTitulo(titulo);
            eventoExistente.setDescripcion(descripcion);
            eventoExistente.setTipo(tipo);
            eventoExistente.setFechaInicio(fechaInicio);
            eventoExistente.setFechaFin(fechaFin);

            eventoDoctorService.guardar(eventoExistente);
            redirectAttributes.addFlashAttribute("success", "Evento actualizado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo modificar el evento: " + e.getMessage());
        }
        return "redirect:/doctor/agenda";
    }

    @PostMapping("/eventos/{id}/eliminar")
    public String eliminarEvento(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Usuario doctor = obtenerUsuarioAutenticado();
            EventoDoctor evento = eventoDoctorService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Evento no encontrado"));
            if (!evento.getDoctor().getId().equals(doctor.getId())) {
                throw new AccessDeniedException("No tiene permiso para eliminar este evento");
            }
            eventoDoctorService.eliminar(id);
            redirectAttributes.addFlashAttribute("success", "Evento eliminado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo eliminar el evento: " + e.getMessage());
        }
        return "redirect:/doctor/agenda";
    }

    @GetMapping("/historial")
    public String historialPacientes(Model model,
                                     @RequestParam(required = false) String busqueda,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta) {
        Usuario doctor = obtenerUsuarioAutenticado();
        List<Cita> citasBase = citaService.buscarPorDoctor(doctor).stream()
                .sorted(Comparator.comparing(Cita::getFecha).reversed()
                        .thenComparing(Cita::getHora).reversed())
                .toList();
        Stream<Cita> citaStream = citasBase.stream();
        if (fechaDesde != null) {
            citaStream = citaStream.filter(c -> !c.getFecha().isBefore(fechaDesde));
        }
        if (fechaHasta != null) {
            citaStream = citaStream.filter(c -> !c.getFecha().isAfter(fechaHasta));
        }
        if (StringUtils.hasText(busqueda)) {
            String termino = busqueda.trim().toLowerCase();
            citaStream = citaStream.filter(c -> {
                var paciente = c.getPaciente();
                if (paciente == null) {
                    return false;
                }
                boolean coincidenciaNombre = (paciente.getNombre() + " " + paciente.getApellido()).toLowerCase().contains(termino);
                boolean coincidenciaUsername = paciente.getUsername() != null && paciente.getUsername().toLowerCase().contains(termino);
                var detalle = paciente.getDetallePaciente();
                boolean coincidenciaDocumento = detalle != null && detalle.getDocumentoIdentidad() != null && detalle.getDocumentoIdentidad().toLowerCase().contains(termino);
                boolean coincidenciaEmail = detalle != null && detalle.getEmail() != null && detalle.getEmail().toLowerCase().contains(termino);
                return coincidenciaNombre || coincidenciaUsername || coincidenciaDocumento || coincidenciaEmail;
            });
        }
        List<Cita> citas = citaStream.toList();
        var pacientes = citas.stream()
                .map(Cita::getPaciente)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Usuario::getId, usuario -> usuario, (existing, replacement) -> existing, LinkedHashMap::new))
                .values()
                .stream()
                .toList();

        List<HistorialPacienteResumen> historiales = pacientes.stream()
                .map(paciente -> {
                    List<Cita> citasPaciente = citas.stream()
                            .filter(c -> c.getPaciente().getId().equals(paciente.getId()))
                            .toList();
                    Cita proximaCita = citasPaciente.stream()
                            .filter(c -> !c.getFecha().isBefore(LocalDate.now()))
                            .sorted(Comparator.comparing(Cita::getFecha).thenComparing(Cita::getHora))
                            .findFirst()
                            .orElse(null);
                    Cita ultimaCita = citasPaciente.stream().findFirst().orElse(null);
                    DetallePaciente dp = paciente.getDetallePaciente();
                    List<HistorialCitaDetalle> detalles = citasPaciente.stream()
                            .map(cita -> new HistorialCitaDetalle(
                                    cita.getId(),
                                    cita.getFecha(),
                                    cita.getHora(),
                                    cita.getEstado().name(),
                                    cita.getServicios().stream()
                                            .map(CitaServicio::getServicio)
                                            .filter(Objects::nonNull)
                                            .map(Servicio::getNombre)
                                            .distinct()
                                            .collect(Collectors.joining(", ", "", "")),
                                    Optional.ofNullable(cita.getDoctor())
                                            .map(d -> d.getNombre() + " " + d.getApellido())
                                            .orElse("Sin doctor"),
                                    cita.getMotivo(),
                                    cita.getObservaciones()))
                            .toList();
                    return new HistorialPacienteResumen(
                            paciente.getId(),
                            paciente.getNombre() + " " + paciente.getApellido(),
                            dp != null ? dp.getEmail() : null,
                            dp != null ? dp.getTelefono() : null,
                            dp != null ? dp.getDocumentoIdentidad() : null,
                            ultimaCita,
                            proximaCita,
                            detalles);
                })
                .toList();

        model.addAttribute("citas", citas);
        model.addAttribute("historiales", historiales);
        model.addAttribute("doctorNombre", doctor.getNombre());
        model.addAttribute("busqueda", busqueda);
        model.addAttribute("filtroFechaDesde", fechaDesde);
        model.addAttribute("filtroFechaHasta", fechaHasta);
        return "doctor/historial-pacientes";
    }

    @GetMapping("/perfil")
    public String perfilDoctor(Model model) {
        Usuario doctor = obtenerUsuarioAutenticado();
        model.addAttribute("doctor", doctor);
        model.addAttribute("detalleDoctor", doctor.getDetalleDoctor());
        model.addAttribute("doctorNombreCompleto", doctor.getNombre() + " " + doctor.getApellido());
        return "doctor/perfil";
    }

    @PostMapping("/perfil/guardar")
    public String guardarPerfilDoctor(@ModelAttribute DetalleDoctor detalleForm,
                                      @RequestParam String formType,
                                      RedirectAttributes redirectAttributes) {
        Usuario doctor = obtenerUsuarioAutenticado();
        DetalleDoctor detalle = doctor.getDetalleDoctor();
        if (detalle == null) {
            detalle = new DetalleDoctor();
            doctor.agregarDetalleDoctor(detalle);
        }

        if ("contacto".equals(formType)) {
            detalle.setCorreoElectronico(detalleForm.getCorreoElectronico());
            detalle.setTelefono(detalleForm.getTelefono());
            detalle.setDireccionConsultorio(detalleForm.getDireccionConsultorio());
        } else if ("agenda".equals(formType)) {
            detalle.setDuracionCitaMinutos(detalleForm.getDuracionCitaMinutos());
            detalle.setInicioJornada(detalleForm.getInicioJornada());
            detalle.setFinJornada(detalleForm.getFinJornada());
        } else {
            detalle.setNombre(detalleForm.getNombre());
            detalle.setApellido(detalleForm.getApellido());
            detalle.setEspecialidadPrincipal(detalleForm.getEspecialidadPrincipal());
            detalle.setNumeroDocumento(detalleForm.getNumeroDocumento());
            detalle.setFechaNacimiento(detalleForm.getFechaNacimiento());
            detalle.setGenero(detalleForm.getGenero());
            detalle.setBiografia(detalleForm.getBiografia());
            doctor.setNombre(detalleForm.getNombre());
            doctor.setApellido(detalleForm.getApellido());
        }

        usuarioService.guardar(doctor);

        String mensaje;
        if ("agenda".equals(formType)) {
            mensaje = "Preferencias de agenda actualizadas";
        } else if ("contacto".equals(formType)) {
            mensaje = "Información de contacto actualizada";
        } else {
            mensaje = "Información personal actualizada";
        }
        redirectAttributes.addFlashAttribute("success", mensaje);
        return "redirect:/doctor/perfil";
    }

    @PostMapping("/perfil/especialidades/agregar")
    public String agregarEspecialidad(@RequestParam String especialidad,
                                      RedirectAttributes redirectAttributes) {
        Usuario doctor = obtenerUsuarioAutenticado();
        DetalleDoctor detalle = doctor.getDetalleDoctor();
        if (detalle == null) {
            detalle = new DetalleDoctor();
            doctor.agregarDetalleDoctor(detalle);
        }

        String valor = especialidad == null ? "" : especialidad.trim();
        if (valor.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Debe escribir una especialidad válida");
            return "redirect:/doctor/perfil";
        }

        if (detalle.getEspecialidades().add(valor)) {
            usuarioService.guardar(doctor);
            redirectAttributes.addFlashAttribute("success", "Especialidad agregada");
        } else {
            redirectAttributes.addFlashAttribute("info", "Esa especialidad ya existe");
        }
        return "redirect:/doctor/perfil";
    }

    @PostMapping("/perfil/especialidades/eliminar")
    public String eliminarEspecialidad(@RequestParam String especialidad,
                                       RedirectAttributes redirectAttributes) {
        Usuario doctor = obtenerUsuarioAutenticado();
        DetalleDoctor detalle = doctor.getDetalleDoctor();
        if (detalle == null) {
            redirectAttributes.addFlashAttribute("error", "No se encontró la información del doctor");
            return "redirect:/doctor/perfil";
        }

        String valor = especialidad == null ? "" : especialidad.trim();
        if (detalle.getEspecialidades().remove(valor)) {
            usuarioService.guardar(doctor);
            redirectAttributes.addFlashAttribute("success", "Especialidad eliminada");
        } else {
            redirectAttributes.addFlashAttribute("error", "No se encontró esa especialidad");
        }
        return "redirect:/doctor/perfil";
    }

    @PostMapping("/perfil/cambiar-contrasena")
    public String cambiarContrasena(
            @RequestParam String contrasenaActual,
            @RequestParam String nuevaContrasena,
            @RequestParam String confirmarContrasena,
            RedirectAttributes redirectAttributes) {
        Usuario doctor = obtenerUsuarioAutenticado();

        if (!nuevaContrasena.equals(confirmarContrasena)) {
            redirectAttributes.addFlashAttribute("error", "Las nuevas contraseñas no coinciden");
            return "redirect:/doctor/perfil";
        }
        if (nuevaContrasena.length() < 8) {
            redirectAttributes.addFlashAttribute("error", "La nueva contraseña debe tener al menos 8 caracteres");
            return "redirect:/doctor/perfil";
        }
        if (!passwordEncoder.matches(contrasenaActual, doctor.getPassword())) {
            redirectAttributes.addFlashAttribute("error", "La contraseña actual no es correcta");
            return "redirect:/doctor/perfil";
        }

        doctor.setPassword(nuevaContrasena);
        usuarioService.guardar(doctor);
        redirectAttributes.addFlashAttribute("success", "Contraseña actualizada correctamente");
        return "redirect:/doctor/perfil";
    }

    // Compatibilidad con enlaces antiguos a /doctor/panel
    @GetMapping("/panel")
    public String legacyPanelRedirect() {
        return "redirect:/doctor";
    }

    private static record HistorialPacienteResumen(Long pacienteId, String nombreCompleto, String email, String telefono, String documento, Cita ultimaCita, Cita proximaCita, List<HistorialCitaDetalle> citas) {}

    private static record HistorialCitaDetalle(Long citaId, LocalDate fecha, LocalTime hora, String estado, String servicios, String doctor, String motivo, String observaciones) {}

    @GetMapping("/citas")
    public String listarCitas(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String fecha,
            Model model) {
        Usuario doctor = obtenerUsuarioAutenticado();
        
        if (fecha != null && !fecha.isEmpty()) {
            model.addAttribute("citas", citaService.buscarPorDoctorYFecha(doctor, LocalDate.parse(fecha)));
        } else if (estado != null && !estado.isEmpty()) {
            // Filtrar por estado en memoria usando el enum externo EstadoCita
            var estadoEnum = EstadoCita.valueOf(estado.toUpperCase());
            var citas = citaService.buscarPorDoctor(doctor)
                    .stream()
                    .filter(c -> c.getEstado() == estadoEnum)
                    .toList();
            model.addAttribute("citas", citas);
        } else {
            model.addAttribute("citas", citaService.buscarPorDoctor(doctor));
        }
        
        return "doctor/lista-citas";
    }

    @GetMapping("/cita/{id}")
    public String verDetalleCita(@PathVariable Long id, Model model) {
        Optional<Cita> cita = citaService.buscarPorId(id);
        if (cita.isEmpty()) {
            return "redirect:/doctor";
        }
        
        model.addAttribute("cita", cita.get());
        return "doctor/detalle-cita";
    }

    @GetMapping("/nueva")
    public String mostrarFormularioNuevaCita(Model model) {
        Cita cita = new Cita();
        List<Servicio> servicios = servicioRepository.findByActivoTrue();
        
        model.addAttribute("cita", cita);
        model.addAttribute("servicios", servicios);
        model.addAttribute("fechaHoy", LocalDate.now());
        
        return "doctor/formulario-cita";
    }

    @GetMapping("/actualizar-estado/{id}")
    public String mostrarFormularioActualizacion(@PathVariable Long id, Model model) {
        Optional<Cita> cita = citaService.buscarPorId(id);
        if (cita.isEmpty()) {
            return "redirect:/doctor";
        }
        
        model.addAttribute("cita", cita.get());
        model.addAttribute("estados", EstadoCita.values());
        return "doctor/actualizar-estado";
    }

    @PostMapping("/guardar")
    public String guardarCita(
            @ModelAttribute("cita") Cita cita,
            @RequestParam("serviciosSeleccionados") List<Long> serviciosIds,
            RedirectAttributes redirectAttributes) {
            
        cita.setDoctor(obtenerUsuarioAutenticado());
        cita.setEstado(EstadoCita.PENDIENTE);
        
        // Obtener los servicios seleccionados
        List<Servicio> servicios = servicioRepository.findAllById(serviciosIds);
        
        // Agregar los servicios a la cita
        servicios.forEach(cita::agregarServicio);
        
        // Calcular y establecer el valor estimado
        cita.setValorEstimado(cita.calcularTotal());
        
        citaService.guardar(cita);
        redirectAttributes.addFlashAttribute("success", "Cita guardada exitosamente!");
        return "redirect:/doctor";
    }

    @PostMapping("/actualizar-estado/{id}")
    public String actualizarEstado(
            @PathVariable Long id,
            @RequestParam EstadoCita estado,
            @RequestParam(required = false) String diagnostico,
            @RequestParam(required = false) String observaciones,
            @RequestParam(required = false, defaultValue = "detalle") String origen,
            RedirectAttributes redirectAttributes) {
        try {
            Cita cita = citaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));
                
            cita.setEstado(estado);
            if (diagnostico != null) cita.setDiagnostico(diagnostico);
            if (observaciones != null) cita.setObservaciones(observaciones);
            
            citaService.guardar(cita);
            redirectAttributes.addFlashAttribute("success", "Cita actualizada exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar la cita: " + e.getMessage());
        }
        if ("agenda".equalsIgnoreCase(origen)) {
            return "redirect:/doctor/agenda";
        }
        return "redirect:/doctor/cita/" + id;
    }

    @PostMapping("/cita/{id}/cancelar")
    public String cancelarCita(
            @PathVariable Long id,
            @RequestParam(required = false) String motivoCancelacion,
            RedirectAttributes redirectAttributes) {
        try {
            citaService.cancelarCita(id, motivoCancelacion);
            redirectAttributes.addFlashAttribute("success", "Cita cancelada exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cancelar la cita: " + e.getMessage());
        }
        return "redirect:/doctor";
    }
    
    private Usuario obtenerUsuarioAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return usuarioService.buscarPorUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
}
