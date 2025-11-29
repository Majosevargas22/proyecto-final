package co.edu.usco.pw.spring_restful_swagger.controller;

import co.edu.usco.pw.spring_restful_swagger.model.Servicio;
import co.edu.usco.pw.spring_restful_swagger.model.Cita;
import co.edu.usco.pw.spring_restful_swagger.model.EstadoCita;
import co.edu.usco.pw.spring_restful_swagger.model.Rol;
import co.edu.usco.pw.spring_restful_swagger.model.Usuario;
import co.edu.usco.pw.spring_restful_swagger.model.DetalleDoctor;
import co.edu.usco.pw.spring_restful_swagger.model.DetallePaciente;
import co.edu.usco.pw.spring_restful_swagger.repository.ServicioRepository;
import co.edu.usco.pw.spring_restful_swagger.service.RolService;
import co.edu.usco.pw.spring_restful_swagger.service.UsuarioService;
import co.edu.usco.pw.spring_restful_swagger.service.CitaService;
import co.edu.usco.pw.spring_restful_swagger.service.ReporteService;
import co.edu.usco.pw.spring_restful_swagger.repository.DetalleDoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RolService rolService;

    @Autowired
    private CitaService citaService;

    @Autowired
    private DetalleDoctorRepository detalleDoctorRepository;

    @Autowired
    private ReporteService reporteService;

    @GetMapping
    public String rootAdmin() {
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/dashboard")
    public String panelAdmin(Model model) {
        // Inicializar con valores por defecto
        long totalServicios = 0;
        long totalUsuarios = 0;
        long totalPacientes = 0;
        long totalDoctores = 0;
        int citasHoy = 0;
        List<Cita> ultimasCitas = new ArrayList<>();
        List<Servicio> servicios = new ArrayList<>();

        try {
            // Obtener métricas básicas
            totalServicios = servicioRepository.count();
            
            // Obtener usuarios
            List<Usuario> usuarios = usuarioService.listarTodos();
            if (usuarios != null) {
                totalUsuarios = usuarios.size();
                totalPacientes = usuarios.stream()
                    .filter(u -> u.getRoles() != null && u.getRoles().stream()
                        .anyMatch(r -> r != null && "PACIENTE".equals(r.getNombre())))
                    .count();
                totalDoctores = usuarios.stream()
                    .filter(u -> u.getRoles() != null && u.getRoles().stream()
                        .anyMatch(r -> r != null && "DOCTOR".equals(r.getNombre())))
                    .count();
            }

            // Obtener citas de hoy
            List<Cita> citasHoyList = citaService.buscarPorFecha(LocalDate.now());
            citasHoy = citasHoyList != null ? citasHoyList.size() : 0;

            // Obtener últimas citas
            List<Cita> todasLasCitas = citaService.listarTodas();
            if (todasLasCitas != null) {
                ultimasCitas = todasLasCitas.stream()
                    .filter(Objects::nonNull)
                    .sorted(Comparator.comparing(Cita::getId).reversed())
                    .limit(5)
                    .collect(Collectors.toList());
            }

            // Obtener servicios
            servicios = servicioRepository.findAll();
            if (servicios == null) {
                servicios = new ArrayList<>();
            }

            List<Cita> hoyCompletadas = citaService.buscarPorFecha(LocalDate.now()).stream()
                    .filter(c -> c.getEstado() == EstadoCita.COMPLETADA)
                    .sorted(Comparator.comparing(Cita::getHora, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                    .limit(5)
                    .collect(Collectors.toList());
            model.addAttribute("actividadesRecientes", hoyCompletadas);

        } catch (Exception e) {
            // Registrar el error pero continuar con valores por defecto
            System.err.println("Error al cargar datos del dashboard: " + e.getMessage());
            // No lanzar la excepción para evitar la respuesta comprometida
        }

        // Agregar atributos al modelo
        model.addAttribute("totalServicios", totalServicios);
        model.addAttribute("totalUsuarios", totalUsuarios);
        model.addAttribute("totalPacientes", totalPacientes);
        model.addAttribute("totalDoctores", totalDoctores);
        model.addAttribute("citasHoy", citasHoy);
        model.addAttribute("ultimasCitas", ultimasCitas);
        model.addAttribute("servicios", servicios);
        
        return "admin/dashboard";
    }

    // ===== GESTIÓN DE SERVICIOS =====
    
    @GetMapping("/servicios")
    public String listarServicios(Model model) {
        List<Servicio> servicios = servicioRepository.findAll();
        model.addAttribute("servicios", servicios);
        return "admin/servicios";
    }
    
    @GetMapping("/servicios/reporte-ingresos")
    public ResponseEntity<byte[]> generarReporteIngresosServicios() {
        try {
            // Obtener solo citas completadas
            List<Cita> citasCompletadas = citaService.listarTodas().stream()
                    .filter(cita -> cita.getEstado() == EstadoCita.COMPLETADA)
                    .collect(Collectors.toList());
            
            // Generar el PDF
            byte[] pdfBytes = reporteService.generarReporteIngresosServicios(citasCompletadas);
            
            // Configurar headers para descarga
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                "ingresos_servicios_" + LocalDate.now() + ".pdf");
            headers.setContentLength(pdfBytes.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }
    
    @GetMapping("/servicios/nuevo")
    public String mostrarFormularioNuevoServicio(Model model) {
        model.addAttribute("servicio", new Servicio());
        return "admin/servicio-form";
    }
    
    @PostMapping("/servicios/guardar")
    public String guardarServicio(@Valid @ModelAttribute("servicio") Servicio servicio, 
                                BindingResult result, Model model,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/servicio-form";
        }
        
        servicioRepository.save(servicio);
        redirectAttributes.addFlashAttribute("success", "Servicio guardado exitosamente");
        return "redirect:/admin/servicios";
    }
    
    @GetMapping("/servicios/editar/{id}")
    public String mostrarFormularioEditarServicio(@PathVariable("id") Long id, Model model) {
        Servicio servicio = servicioRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("ID de servicio inválido: " + id));
            
        model.addAttribute("servicio", servicio);
        return "admin/servicio-form";
    }
    
    @PostMapping("/servicios/eliminar/{id}")
    public String eliminarServicio(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        Servicio servicio = servicioRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("ID de servicio inválido: " + id));
            
        servicioRepository.delete(servicio);
        redirectAttributes.addFlashAttribute("success", "Servicio eliminado exitosamente");
        return "redirect:/admin/servicios";
    }
    
    // ===== GESTIÓN DE USUARIOS =====
    
    @GetMapping("/usuarios")
    public String listarUsuarios(Model model) {
        List<Usuario> usuarios = usuarioService.listarTodos();
        model.addAttribute("usuarios", usuarios);
        return "admin/usuarios";
    }
    
    @GetMapping("/usuarios/nuevo")
    public String mostrarFormularioNuevoUsuario(Model model) {
        prepararModeloUsuario(model, new Usuario());
        return "admin/usuario-form";
    }
    
    @PostMapping("/usuarios/guardar")
    public String guardarUsuario(@Valid @ModelAttribute("usuario") Usuario usuario,
                               BindingResult result,
                               @RequestParam(value = "rolIds", required = false) List<Long> rolIds,
                               @RequestParam(value = "nuevoRol", required = false) String nuevoRol,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            prepararModeloUsuario(model, usuario);
            return "admin/usuario-form";
        }
        try {
            Usuario existente = null;
            if (usuario.getId() != null) {
                existente = usuarioService.buscarPorId(usuario.getId())
                        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
                if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
                    usuario.setPassword(existente.getPassword());
                }
            } else if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
                model.addAttribute("error", "La contraseña es obligatoria para nuevos usuarios");
                prepararModeloUsuario(model, usuario);
                return "admin/usuario-form";
            }

            boolean usernameDuplicado = false;
            if (usuario.getId() == null) {
                usernameDuplicado = usuarioService.existsByUsername(usuario.getUsername());
            } else if (!usuario.getUsername().equalsIgnoreCase(existente.getUsername())) {
                usernameDuplicado = usuarioService.existsByUsername(usuario.getUsername());
            }
            if (usernameDuplicado) {
                model.addAttribute("error", "Ya existe un usuario con ese nombre");
                prepararModeloUsuario(model, usuario);
                return "admin/usuario-form";
            }

            Set<Rol> rolesAsignados = new HashSet<>();
            if (rolIds != null && !rolIds.isEmpty()) {
                for (Long rolId : rolIds) {
                    rolService.buscarPorId(rolId).ifPresent(rolesAsignados::add);
                }
            }

            if (nuevoRol != null && !nuevoRol.isBlank()) {
                String nombreNormalizado = normalizarRol(nuevoRol);
                Rol rol = rolService.buscarPorNombre(nombreNormalizado)
                        .orElseGet(() -> {
                            Rol creado = new Rol();
                            creado.setNombre(nombreNormalizado);
                            return rolService.guardar(creado);
                        });
                rolesAsignados.add(rol);
            }

            if (rolesAsignados.isEmpty()) {
                model.addAttribute("error", "Selecciona al menos un rol");
                prepararModeloUsuario(model, usuario);
                return "admin/usuario-form";
            }

            if (usuario.getApellido() == null || usuario.getApellido().trim().isEmpty()) {
                model.addAttribute("error", "El apellido es obligatorio");
                prepararModeloUsuario(model, usuario);
                return "admin/usuario-form";
            }

            usuario.setRoles(rolesAsignados);

            boolean tieneDoctor = rolesAsignados.stream().anyMatch(r -> "DOCTOR".equalsIgnoreCase(r.getNombre()));
            boolean tienePaciente = rolesAsignados.stream().anyMatch(r -> "PACIENTE".equalsIgnoreCase(r.getNombre()));
            if (!tieneDoctor) {
                usuario.setDetalleDoctor(null);
            } else {
                DetalleDoctor detalleDoctor = usuario.getDetalleDoctor();
                if (detalleDoctor == null) {
                    detalleDoctor = new DetalleDoctor();
                    usuario.setDetalleDoctor(detalleDoctor);
                }
                if (detalleDoctor.getNombre() == null || detalleDoctor.getNombre().isBlank()) {
                    detalleDoctor.setNombre(usuario.getNombre());
                }
                if (detalleDoctor.getApellido() == null || detalleDoctor.getApellido().isBlank()) {
                    detalleDoctor.setApellido(usuario.getApellido());
                }
                if (!StringUtils.hasText(detalleDoctor.getEspecialidadPrincipal())
                        || !StringUtils.hasText(detalleDoctor.getNumeroDocumento())
                        || !StringUtils.hasText(detalleDoctor.getCorreoElectronico())
                        || !StringUtils.hasText(detalleDoctor.getTelefono())) {
                    model.addAttribute("error", "Completa la información obligatoria del doctor");
                    prepararModeloUsuario(model, usuario);
                    return "admin/usuario-form";
                }
                String numeroDocumentoNormalizado = detalleDoctor.getNumeroDocumento().trim();
                detalleDoctor.setNumeroDocumento(numeroDocumentoNormalizado);
                detalleDoctor.setUsuario(usuario);

                detalleDoctorRepository.findByNumeroDocumento(numeroDocumentoNormalizado)
                        .filter(existing -> !existing.getUsuario().getId().equals(usuario.getId()))
                        .ifPresent(existing -> {
                            throw new IllegalArgumentException("Ya existe un doctor con ese número de documento");
                        });
            }
            if (!tienePaciente) {
                usuario.setDetallePaciente(null);
            } else {
                DetallePaciente detallePaciente = usuario.getDetallePaciente();
                if (detallePaciente == null) {
                    detallePaciente = new DetallePaciente();
                    usuario.agregarDetallePaciente(detallePaciente);
                } else {
                    detallePaciente.setUsuario(usuario);
                }
            }

            usuarioService.guardar(usuario);
            redirectAttributes.addFlashAttribute("success", "Usuario guardado exitosamente");
            return "redirect:/admin/usuarios";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            prepararModeloUsuario(model, usuario);
            return "admin/usuario-form";
        }
    }
    
    @GetMapping("/usuarios/editar/{id}")
    public String mostrarFormularioEditarUsuario(@PathVariable("id") Long id, Model model) {
        Usuario usuario = usuarioService.buscarPorId(id)
            .orElseThrow(() -> new IllegalArgumentException("ID de usuario inválido: " + id));
        
        prepararModeloUsuario(model, usuario);
        return "admin/usuario-form";
    }
    
    @PostMapping("/usuarios/eliminar/{id}")
    public String eliminarUsuario(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        usuarioService.eliminar(id);
        redirectAttributes.addFlashAttribute("success", "Usuario eliminado exitosamente");
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/usuarios/detalle/{id}")
    public String mostrarDetalleUsuario(@PathVariable("id") Long id, Model model) {
        Usuario usuario = usuarioService.buscarPorId(id)
            .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        model.addAttribute("usuarioDetalle", usuario);
        return "admin/usuario-detalle";
    }

    private void prepararModeloUsuario(Model model, Usuario usuario) {
        if (usuario.getDetalleDoctor() == null) {
            usuario.setDetalleDoctor(new DetalleDoctor());
        }
        if (usuario.getDetallePaciente() == null) {
            usuario.setDetallePaciente(new DetallePaciente());
        }
        usuario.getDetalleDoctor().setUsuario(usuario);
        usuario.getDetallePaciente().setUsuario(usuario);

        model.addAttribute("usuario", usuario);
        List<Rol> rolesDisponibles = rolService.listarTodos().stream()
                .filter(rol -> !"ADMINISTRADOR".equalsIgnoreCase(rol.getNombre()))
                .toList();
        model.addAttribute("roles", rolesDisponibles);
    }

    private String normalizarRol(String valor) {
        return valor.trim().toUpperCase().replace(" ", "_");
    }

    // ===== GESTIÓN DE CITAS =====

    @GetMapping("/citas")
    public String listarCitas(Model model) {
        List<Cita> citas = citaService.listarTodas();
        
        // Calcular el valor estimado para cada cita si no está establecido
        citas.forEach(cita -> {
            if (cita.getValorEstimado() == null || cita.getValorEstimado() == 0) {
                double valorCalculado = citaService.calcularCostoTotal(cita);
                cita.setValorEstimado(valorCalculado);
                // Guardar el valor calculado en la base de datos
                citaService.guardar(cita);
            }
        });
        
        model.addAttribute("citas", citas);
        model.addAttribute("estados", EstadoCita.values());
        return "admin/citas";
    }

    @GetMapping("/citas/reporte-completadas")
    public ResponseEntity<byte[]> generarReporteCitasCompletadas() {
        try {
            // Filtrar solo citas completadas
            List<Cita> citasCompletadas = citaService.listarTodas().stream()
                    .filter(cita -> cita.getEstado() == EstadoCita.COMPLETADA)
                    .sorted(Comparator.comparing(Cita::getFecha).reversed()
                            .thenComparing(Cita::getHora).reversed())
                    .collect(Collectors.toList());
            
            // Generar el PDF
            byte[] pdfBytes = reporteService.generarReporteCitasCompletadas(citasCompletadas);
            
            // Configurar headers para descarga
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                "citas_completadas_" + LocalDate.now() + ".pdf");
            headers.setContentLength(pdfBytes.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/citas/editar/{id}")
    public String mostrarFormularioEditarCita(@PathVariable("id") Long id, Model model) {
        Cita cita = citaService.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Cita no encontrada"));
        prepararModeloCita(model, cita);
        return "admin/cita-form";
    }

    @PostMapping("/citas/eliminar/{id}")
    public String eliminarCita(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            citaService.eliminar(id);
            redirectAttributes.addFlashAttribute("success", "Cita eliminada correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo eliminar la cita: " + e.getMessage());
        }
        return "redirect:/admin/citas";
    }

    @PostMapping("/citas/{id}/estado")
    public String actualizarEstadoCita(
            @PathVariable("id") Long id,
            @RequestParam("estado") EstadoCita estado,
            RedirectAttributes redirectAttributes) {
        try {
            Cita cita = citaService.buscarPorId(id)
                    .orElseThrow(() -> new IllegalArgumentException("Cita no encontrada"));
            cita.setEstado(estado);
            citaService.guardar(cita);
            redirectAttributes.addFlashAttribute("success", "Estado actualizado correctamente");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/citas";
    }

    @GetMapping("/citas/nuevo")
    public String mostrarFormularioNuevaCita(Model model) {
        prepararModeloCita(model, new Cita());
        return "admin/cita-form";
    }

    @PostMapping("/citas/guardar")
    public String guardarCita(
            @ModelAttribute("cita") Cita cita,
            BindingResult bindingResult,
            @RequestParam(value = "pacienteId", required = false) Long pacienteId,
            @RequestParam(value = "doctorId", required = false) Long doctorId,
            @RequestParam(value = "serviciosIds", required = false) List<Long> serviciosIds,
            RedirectAttributes redirectAttributes,
            Model model) {
        try {
            if (bindingResult.hasErrors()) {
                model.addAttribute("error", "Revisa los campos de fecha y hora de la cita");
                prepararModeloCita(model, cita);
                return "admin/cita-form";
            }
            if (pacienteId == null || doctorId == null) {
                model.addAttribute("error", "Selecciona paciente y doctor antes de guardar");
                prepararModeloCita(model, cita);
                return "admin/cita-form";
            }

            Usuario paciente = usuarioService.buscarPorId(pacienteId)
                    .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));
            Usuario doctor = usuarioService.buscarPorId(doctorId)
                    .orElseThrow(() -> new IllegalArgumentException("Doctor no encontrado"));

            cita.setPaciente(paciente);
            cita.setDoctor(doctor);
            if (cita.getEstado() == null) cita.setEstado(EstadoCita.PENDIENTE);

            // Servicios seleccionados (opcional)
            java.util.Set<Servicio> serviciosSel = new java.util.HashSet<>();
            if (serviciosIds != null && !serviciosIds.isEmpty()) {
                for (Long sid : serviciosIds) {
                    servicioRepository.findById(sid).ifPresent(serviciosSel::add);
                }
            }

            LocalDate fechaSeleccionada = cita.getFecha();
            LocalTime horaSeleccionada = cita.getHora();
            if (fechaSeleccionada == null || horaSeleccionada == null) {
                model.addAttribute("error", "La fecha y hora son obligatorias");
                prepararModeloCita(model, cita);
                return "admin/cita-form";
            }

            LocalDateTime fechaHora = LocalDateTime.of(fechaSeleccionada, horaSeleccionada);
            if (!fechaHora.isAfter(LocalDateTime.now())) {
                model.addAttribute("error", "Selecciona una fecha y hora posteriores a la actual");
                prepararModeloCita(model, cita);
                return "admin/cita-form";
            }

            // Recalcular en servidor costo y duración a partir de los servicios seleccionados
            if (!serviciosSel.isEmpty()) {
                double totalPrecio = serviciosSel.stream()
                        .map(Servicio::getPrecio)
                        .filter(java.util.Objects::nonNull)
                        .mapToDouble(Double::doubleValue)
                        .sum();
                int totalMin = serviciosSel.stream()
                        .map(Servicio::getDuracionMinutos)
                        .filter(java.util.Objects::nonNull)
                        .mapToInt(Integer::intValue)
                        .sum();
                cita.setValorEstimado(totalPrecio);
                cita.setDuracionMinutos(totalMin > 0 ? totalMin : (cita.getDuracionMinutos() != null ? cita.getDuracionMinutos() : 30));
            }

            // Programar/guardar cita (si hay servicios, permitir lógica de negocio adicional)
            if (serviciosSel.isEmpty()) {
                citaService.guardar(cita);
            } else {
                citaService.programarCita(cita, serviciosSel);
            }

            redirectAttributes.addFlashAttribute("success", "Tu cita está programada con éxito");
            return "redirect:/admin/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            prepararModeloCita(model, cita);
            return "admin/cita-form";
        }
    }

    // Evita error si acceden por GET directamente a /admin/citas/guardar
    @GetMapping("/citas/guardar")
    public String redirigirGuardarCitaGet(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", "Acceso inválido al guardado de cita. Usa el formulario.");
        return "redirect:/admin/citas/nuevo";
    }

    private void prepararModeloCita(Model model, Cita cita) {
        // Listar pacientes y doctores filtrando por rol
        List<Usuario> usuarios = usuarioService.listarTodos();
        List<Usuario> pacientes = usuarios.stream()
                .filter(u -> u.getRoles() != null && u.getRoles().stream().anyMatch(r -> "PACIENTE".equals(r.getNombre())))
                .toList();
        List<Usuario> doctores = usuarios.stream()
                .filter(u -> u.getRoles() != null && u.getRoles().stream().anyMatch(r -> "DOCTOR".equals(r.getNombre())))
                .toList();

        model.addAttribute("cita", cita);
        model.addAttribute("pacientes", pacientes);
        model.addAttribute("doctores", doctores);
        model.addAttribute("servicios", servicioRepository.findByActivoTrue());
        model.addAttribute("estados", EstadoCita.values());
    }
    
    // Catch-all: cualquier ruta inválida bajo /admin redirige al dashboard
    @GetMapping("/**")
    public String adminFallback(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", "Ruta de administración no válida");
        return "redirect:/admin/dashboard";
    }
}
