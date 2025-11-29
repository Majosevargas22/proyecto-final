package co.edu.usco.pw.spring_restful_swagger.controller;

import co.edu.usco.pw.spring_restful_swagger.model.Cita;
import co.edu.usco.pw.spring_restful_swagger.model.CitaServicio;
import co.edu.usco.pw.spring_restful_swagger.model.DetallePaciente;
import co.edu.usco.pw.spring_restful_swagger.model.EstadoCita;
import co.edu.usco.pw.spring_restful_swagger.model.Servicio;
import co.edu.usco.pw.spring_restful_swagger.model.Usuario;
import co.edu.usco.pw.spring_restful_swagger.repository.ServicioRepository;
import co.edu.usco.pw.spring_restful_swagger.service.CitaService;
import co.edu.usco.pw.spring_restful_swagger.service.ReporteService;
import co.edu.usco.pw.spring_restful_swagger.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Controller
@RequestMapping("/cliente")
public class ClienteController {

    @Autowired
    private CitaService citaService;
    
    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private ReporteService reporteService;
    
    /**
     * Obtiene el usuario autenticado actualmente
     */
    private Usuario getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return usuarioService.buscarPorNombreUsuario(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    /**
     * Muestra el panel principal del cliente
     */
    @GetMapping
    public String panelCliente(Model model) {
        Usuario cliente = getAuthenticatedUser();
        List<Cita> citasPendientes = citaService.buscarPorPacienteYEstado(cliente, EstadoCita.PENDIENTE);
        List<Cita> citasProximas = citaService.buscarProximasPorPaciente(cliente);
        
        model.addAttribute("citasPendientes", citasPendientes);
        model.addAttribute("citasProximas", citasProximas);
        model.addAttribute("usuario", cliente);
        model.addAttribute("serviciosDisponibles", servicioRepository.findByActivoTrue());
        List<CitaResumen> citasProgramadas = citaService.buscarPorPaciente(cliente).stream()
                .filter(c -> c.getEstado() != EstadoCita.CANCELADA)
                .map(c -> new CitaResumen(
                        c.getFecha(),
                        c.getHora(),
                        obtenerServicioPrincipal(c),
                        Optional.ofNullable(c.getDoctor()).map(Usuario::getNombreCompleto).orElse("Doctor sin asignar"),
                        c.getEstado()))
                .toList();
        model.addAttribute("citasProgramadas", citasProgramadas);
        return "cliente/dashboard";
    }

    // Compatibilidad con enlaces a /cliente/dashboard
    @GetMapping("/dashboard")
    public String dashboardRedirect() {
        return "redirect:/cliente";
    }

    /**
     * Muestra el formulario para buscar citas por identificación
     */
    @GetMapping("/buscar")
    public String mostrarFormularioBusqueda() {
        return "cliente/buscar";
    }

    @GetMapping("/perfil")
    public String verPerfilCliente(Model model) {
        Usuario cliente = getAuthenticatedUser();
        DetallePaciente detallePaciente = cliente.getDetallePaciente();
        if (detallePaciente == null) {
            detallePaciente = new DetallePaciente();
            cliente.agregarDetallePaciente(detallePaciente);
        }
        model.addAttribute("usuario", cliente);
        model.addAttribute("detallePaciente", detallePaciente);
        List<Cita> proximas = citaService.buscarProximasPorPaciente(cliente);
        model.addAttribute("proximaCita", proximas.stream().findFirst().orElse(null));
        List<Cita> historial = citaService.buscarPorPaciente(cliente);
        model.addAttribute("historialCitas", historial.stream()
                .sorted(Comparator.comparing(Cita::getFecha).reversed()
                        .thenComparing(Cita::getHora).reversed())
                .toList());
        return "cliente/perfil";
    }

    @PostMapping("/perfil/actualizar")
    public String actualizarPerfilCliente(
            @RequestParam String email,
            @RequestParam String direccion,
            @RequestParam String telefono,
            RedirectAttributes redirectAttributes) {
        Usuario cliente = getAuthenticatedUser();
        DetallePaciente detalle = cliente.getDetallePaciente();
        if (detalle == null) {
            detalle = new DetallePaciente();
            cliente.agregarDetallePaciente(detalle);
        }
        if (!StringUtils.hasText(email) || !StringUtils.hasText(direccion) || !StringUtils.hasText(telefono)) {
            redirectAttributes.addFlashAttribute("error", "Correo, teléfono y dirección no pueden quedar vacíos");
            return "redirect:/cliente/perfil";
        }
        detalle.setEmail(email.trim());
        detalle.setDireccion(direccion.trim());
        detalle.setTelefono(telefono.trim());
        usuarioService.guardar(cliente);
        redirectAttributes.addFlashAttribute("success", "Datos actualizados correctamente");
        return "redirect:/cliente/perfil";
    }

    @PostMapping("/perfil/cambiar-contrasena")
    public String cambiarContrasenaPaciente(
            @RequestParam String contrasenaActual,
            @RequestParam String nuevaContrasena,
            @RequestParam String confirmarContrasena,
            RedirectAttributes redirectAttributes) {
        Usuario cliente = getAuthenticatedUser();
        if (!passwordEncoder.matches(contrasenaActual, cliente.getPassword())) {
            redirectAttributes.addFlashAttribute("error", "La contraseña actual no coincide");
            return "redirect:/cliente/perfil";
        }
        if (nuevaContrasena.length() < 8) {
            redirectAttributes.addFlashAttribute("error", "La nueva contraseña debe tener al menos 8 caracteres");
            return "redirect:/cliente/perfil";
        }
        if (!nuevaContrasena.equals(confirmarContrasena)) {
            redirectAttributes.addFlashAttribute("error", "Las contraseñas no coinciden");
            return "redirect:/cliente/perfil";
        }
        cliente.setPassword(nuevaContrasena);
        usuarioService.guardar(cliente);
        redirectAttributes.addFlashAttribute("success", "Contraseña actualizada correctamente");
        return "redirect:/cliente/perfil";
    }

    @GetMapping("/perfil/reporte")
    public ResponseEntity<byte[]> generarReporteHistorial() {
        try {
            Usuario cliente = getAuthenticatedUser();
            List<Cita> historial = citaService.buscarPorPaciente(cliente);
            
            // Ordenar por fecha descendente
            historial = historial.stream()
                    .sorted(Comparator.comparing(Cita::getFecha).reversed()
                            .thenComparing(Cita::getHora).reversed())
                    .toList();
            
            // Generar el PDF
            byte[] pdfBytes = reporteService.generarReporteHistorialPaciente(cliente, historial);
            
            // Configurar headers para descarga
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                "historial_medico_" + cliente.getUsername() + ".pdf");
            headers.setContentLength(pdfBytes.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/mis-citas")
    public String listarMisCitas(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            Model model) {
        Usuario cliente = getAuthenticatedUser();
        List<Cita> citas = citaService.buscarPorPaciente(cliente);
        if (estado != null && !estado.isBlank()) {
            try {
                EstadoCita estadoEnum = EstadoCita.valueOf(estado.toUpperCase());
                citas = citas.stream()
                        .filter(c -> c.getEstado() == estadoEnum)
                        .toList();
            } catch (IllegalArgumentException ignored) {
            }
        }
        if (fechaInicio != null) {
            citas = citas.stream()
                    .filter(c -> !c.getFecha().isBefore(fechaInicio))
                    .toList();
        }
        if (fechaFin != null) {
            citas = citas.stream()
                    .filter(c -> !c.getFecha().isAfter(fechaFin))
                    .toList();
        }

        model.addAttribute("citas", citas);
        model.addAttribute("estadosCita", EnumSet.allOf(EstadoCita.class));
        model.addAttribute("servicios", servicioRepository.findByActivoTrue());
        return "cliente/mis-citas";
    }

    /**
     * Busca citas por número de identificación del paciente
     */
    @PostMapping("/buscar")
    public String buscarCitaPorIdentificacion(
            @RequestParam String identificacion, 
            Model model,
            RedirectAttributes redirectAttributes) {
        
        try {
            List<Cita> citas = citaService.buscarPorIdentificacionPaciente(identificacion);
            if (citas.isEmpty()) {
                redirectAttributes.addFlashAttribute("info", "No se encontraron citas para la identificación proporcionada");
                return "redirect:/cliente/buscar";
            }
            model.addAttribute("citas", citas);
            return "cliente/resultados";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al buscar citas: " + e.getMessage());
            return "redirect:/cliente/buscar";
        }
    }
    
    /**
     * Muestra los detalles de una cita específica
     */
    @GetMapping("/citas/{id}")
    public String verDetalleCita(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Usuario cliente = getAuthenticatedUser();
            Cita cita = citaService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Cita no encontrada"));
            
            // Verificar que la cita pertenece al cliente autenticado
            if (!cita.getPaciente().getId().equals(cliente.getId())) {
                redirectAttributes.addFlashAttribute("error", "No tiene permiso para ver esta cita");
                return "redirect:/cliente";
            }
            
            model.addAttribute("cita", cita);
            return "cliente/ver-cita";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cargar la cita: " + e.getMessage());
            return "redirect:/cliente";
        }
    }
    
    /**
     * Cancela una cita
     */
    @PostMapping("/citas/{id}/cancelar")
    public String cancelarCita(
            @PathVariable Long id,
            @RequestParam(required = false) String motivo,
            RedirectAttributes redirectAttributes) {
        
        try {
            Usuario cliente = getAuthenticatedUser();
            Cita cita = citaService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Cita no encontrada"));
            
            // Verificar que la cita pertenece al cliente autenticado
            if (!cita.getPaciente().getId().equals(cliente.getId())) {
                redirectAttributes.addFlashAttribute("error", "No tiene permiso para cancelar esta cita");
                return "redirect:/cliente";
            }
            
            citaService.cancelarCita(id, motivo);
            redirectAttributes.addFlashAttribute("success", "La cita ha sido cancelada exitosamente");
            return "redirect:/cliente/citas/" + id;
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cancelar la cita: " + e.getMessage());
            return "redirect:/cliente";
        }
    }

    private static record CitaResumen(LocalDate fecha, LocalTime hora, String servicio, String doctor, EstadoCita estado) {}

    private String obtenerServicioPrincipal(Cita cita) {
        return cita.getServicios().stream()
                .map(CitaServicio::getServicio)
                .filter(Objects::nonNull)
                .findFirst()
                .map(Servicio::getNombre)
                .orElse("Servicio indisponible");
    }
}

