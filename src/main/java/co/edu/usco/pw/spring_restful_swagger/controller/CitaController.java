package co.edu.usco.pw.spring_restful_swagger.controller;

import co.edu.usco.pw.spring_restful_swagger.model.Cita;
import co.edu.usco.pw.spring_restful_swagger.model.EstadoCita;
import co.edu.usco.pw.spring_restful_swagger.model.Servicio;
import co.edu.usco.pw.spring_restful_swagger.model.Usuario;
import co.edu.usco.pw.spring_restful_swagger.service.CitaService;
import co.edu.usco.pw.spring_restful_swagger.service.ServicioService;
import co.edu.usco.pw.spring_restful_swagger.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/citas")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ServicioService servicioService;

    // Obtener usuario autenticado
    private Usuario getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return usuarioService.buscarPorNombreUsuario(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    // Listar todas las citas (solo admin)
    @GetMapping
    public String listarCitas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) String estado,
            Model model) {
        
        List<Cita> citas;
        if (fecha != null) {
            citas = citaService.buscarPorFecha(fecha);
        } else if (estado != null && !estado.isEmpty()) {
            citas = citaService.buscarPorEstado(EstadoCita.valueOf(estado.toUpperCase()));
        } else {
            citas = citaService.listarTodas();
        }
        
        model.addAttribute("citas", citas);
        return "citas/lista";
    }

    // Formulario para nueva cita
    @GetMapping("/nueva")
    public String mostrarFormularioNuevaCita(Model model) {
        Cita cita = new Cita();
        cita.setFecha(LocalDate.now());
        
        // Obtener doctores y pacientes
        List<Usuario> doctores = usuarioService.buscarPorRol("ROLE_DOCTOR");
        List<Usuario> pacientes = usuarioService.buscarPorRol("ROLE_PACIENTE");
        List<Servicio> servicios = servicioService.listarTodos();
        
        model.addAttribute("cita", cita);
        model.addAttribute("doctores", doctores);
        model.addAttribute("pacientes", pacientes);
        model.addAttribute("servicios", servicios);
        model.addAttribute("estados", EstadoCita.values());
        
        return "citas/formulario";
    }

    // Guardar nueva cita
    @PostMapping("/guardar")
    public String guardarCita(
            @ModelAttribute("cita") @Valid Cita cita,
            @RequestParam(value = "serviciosIds", required = false) List<Long> serviciosIds,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            return "citas/formulario";
        }
        
        try {
            // Asignar servicios a la cita
            if (serviciosIds != null && !serviciosIds.isEmpty()) {
                Set<Servicio> servicios = serviciosIds.stream()
                        .map(servicioService::buscarPorId)
                        .filter(java.util.Optional::isPresent)
                        .map(java.util.Optional::get)
                        .collect(Collectors.toSet());
                cita.setServicios(servicios);
            }
            
            citaService.guardar(cita);
            redirectAttributes.addFlashAttribute("success", "Cita guardada exitosamente");
            return "redirect:/citas";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al guardar la cita: " + e.getMessage());
            return "redirect:/citas/nueva";
        }
    }

    // Ver detalles de una cita
    @GetMapping("/{id}")
    public String verCita(@PathVariable Long id, Model model) {
        Cita cita = citaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));
        
        model.addAttribute("cita", cita);
        return "citas/ver";
    }

    // Formulario para editar cita
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditarCita(@PathVariable Long id, Model model) {
        Cita cita = citaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));
        
        List<Usuario> doctores = usuarioService.buscarPorRol("ROLE_DOCTOR");
        List<Usuario> pacientes = usuarioService.buscarPorRol("ROLE_PACIENTE");
        List<Servicio> servicios = servicioService.listarTodos();
        
        model.addAttribute("cita", cita);
        model.addAttribute("doctores", doctores);
        model.addAttribute("pacientes", pacientes);
        model.addAttribute("servicios", servicios);
        model.addAttribute("estados", EstadoCita.values());
        
        return "citas/formulario";
    }

    // Actualizar estado de la cita (para doctores)
    @PostMapping("/{id}/estado")
    public String actualizarEstado(
            @PathVariable Long id,
            @RequestParam EstadoCita estado,
            @RequestParam(required = false) String observaciones,
            RedirectAttributes redirectAttributes) {
        
        try {
            Cita citaActualizada;
            switch (estado) {
                case CONFIRMADA:
                    citaActualizada = citaService.confirmarCita(id);
                    break;
                case CANCELADA:
                    citaActualizada = citaService.cancelarCita(id, observaciones);
                    break;
                case COMPLETADA:
                    citaActualizada = citaService.completarCita(id, observaciones, null);
                    break;
                default:
                    throw new IllegalArgumentException("Estado no válido");
            }
            
            redirectAttributes.addFlashAttribute("success", "Estado de la cita actualizado exitosamente");
            return "redirect:/citas/" + citaActualizada.getId();
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el estado: " + e.getMessage());
            return "redirect:/citas/" + id;
        }
    }

    // Eliminar cita
    @PostMapping("/{id}/eliminar")
    public String eliminarCita(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            citaService.eliminar(id);
            redirectAttributes.addFlashAttribute("success", "Cita eliminada exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar la cita: " + e.getMessage());
        }
        return "redirect:/citas";
    }

    // Endpoint para buscar citas por paciente (para clientes)
    @GetMapping("/buscar")
    public String buscarPorPaciente(
            @RequestParam(required = false) String identificacion,
            Model model) {
        
        if (identificacion != null && !identificacion.trim().isEmpty()) {
            List<Cita> citas = citaService.buscarPorIdentificacionPaciente(identificacion.trim());
            model.addAttribute("citas", citas);
        }
        
        return "citas/buscar";
    }

    // API REST para obtener citas por doctor y fecha (para calendario)
    @GetMapping("/api/doctor/{doctorId}")
    @ResponseBody
    public ResponseEntity<List<Cita>> obtenerCitasPorDoctorYFecha(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        
        Usuario doctor = usuarioService.buscarPorId(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor no encontrado"));
        
        List<Cita> citas = citaService.buscarPorDoctorYFecha(doctor, fecha);
        return ResponseEntity.ok(citas);
    }
}
