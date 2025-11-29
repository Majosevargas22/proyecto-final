package co.edu.usco.pw.spring_restful_swagger.service;

import co.edu.usco.pw.spring_restful_swagger.model.*;
import co.edu.usco.pw.spring_restful_swagger.repository.CitaRepository;
import co.edu.usco.pw.spring_restful_swagger.service.EventoDoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class CitaServiceImpl implements CitaService {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ServicioService servicioService;

    @Autowired
    private EventoDoctorService eventoDoctorService;

    @Override
    public List<Cita> listarTodas() {
        return citaRepository.findAll();
    }

    @Override
    public Optional<Cita> buscarPorId(Long id) {
        return citaRepository.findById(id);
    }

    @Override
    public Cita guardar(Cita cita) {
        return citaRepository.save(cita);
    }

    @Override
    public void eliminar(Long id) {
        citaRepository.deleteById(id);
    }

    @Override
    public List<Cita> buscarPorPaciente(Usuario paciente) {
        return citaRepository.findByPacienteOrderByFechaDescHoraDesc(paciente);
    }
    
    @Override
    public List<Cita> buscarPorPacienteYEstado(Usuario paciente, EstadoCita estado) {
        return citaRepository.findByPacienteAndEstadoOrderByFechaAscHoraAsc(paciente, estado);
    }
    
    @Override
    public List<Cita> buscarProximasPorPaciente(Usuario paciente) {
        LocalDate hoy = LocalDate.now();
        return citaRepository.findByPacienteAndFechaGreaterThanEqualAndEstadoNotOrderByFechaAscHoraAsc(
            paciente, 
            hoy, 
            EstadoCita.CANCELADA
        );
    }

    @Override
    public List<Cita> buscarPorIdentificacionPaciente(String identificacion) {
        return citaRepository.findByPaciente_DetallePaciente_DocumentoIdentidad(identificacion);
    }

    @Override
    public List<Cita> buscarPorDoctor(Usuario doctor) {
        return citaRepository.findByDoctor(doctor);
    }

    @Override
    public List<Cita> buscarPorDoctorYFecha(Usuario doctor, LocalDate fecha) {
        return citaRepository.findByFechaAndDoctor(fecha, doctor);
    }

    @Override
    public List<Cita> buscarPorDoctorYEstado(Usuario doctor, EstadoCita estado) {
        return citaRepository.findByDoctorAndEstado(doctor, estado);
    }

    @Override
    public List<Cita> buscarPorDoctorYFechaYEstado(Usuario doctor, LocalDate fecha, EstadoCita estado) {
        return citaRepository.findByDoctorAndFechaAndEstado(doctor, fecha, estado);
    }

    @Override
    public List<Cita> buscarPorFecha(LocalDate fecha) {
        return citaRepository.findByFecha(fecha);
    }

    @Override
    public List<Cita> buscarPorRangoFechas(LocalDate inicio, LocalDate fin) {
        return citaRepository.findByFechaBetween(inicio, fin);
    }

    @Override
    public List<Cita> buscarPorEstado(EstadoCita estado) {
        return citaRepository.findByEstado(estado);
    }

    @Override
    public Cita agregarServicioACita(Long citaId, Servicio servicio, int cantidad) {
        Cita cita = citaRepository.findById(citaId).orElseThrow();
        CitaServicio citaServicio = new CitaServicio(cita, servicio, cantidad);
        cita.getServicios().add(citaServicio);
        return citaRepository.save(cita);
    }

    @Override
    public Cita quitarServicioDeCita(Long citaId, Long servicioId) {
        Cita cita = citaRepository.findById(citaId).orElseThrow();
        cita.getServicios().removeIf(cs -> cs.getServicio().getId().equals(servicioId));
        return citaRepository.save(cita);
    }

    @Override
    public Cita programarCita(Cita cita, Set<Servicio> servicios) {
        // Validar disponibilidad
        if (existeCitaEnConflicto(cita.getDoctor(), cita.getFecha(), cita.getHora(), 
                cita.getHora().plusMinutes(cita.getDuracionMinutos()), null)) {
            throw new RuntimeException("Ya existe una cita programada en ese horario");
        }
        
        // Establecer estado inicial
        cita.setEstado(EstadoCita.PENDIENTE);
        
        // Guardar la cita
        Cita citaGuardada = citaRepository.save(cita);
        
        // Agregar servicios a la cita
        for (Servicio servicio : servicios) {
            agregarServicioACita(citaGuardada.getId(), servicio, 1);
        }
        
        return citaGuardada;
    }

    @Override
    public Cita confirmarCita(Long id) {
        Cita cita = citaRepository.findById(id).orElseThrow();
        cita.setEstado(EstadoCita.CONFIRMADA);
        return citaRepository.save(cita);
    }

    @Override
    public Cita cancelarCita(Long id, String motivo) {
        Cita cita = citaRepository.findById(id).orElseThrow();
        cita.setEstado(EstadoCita.CANCELADA);
        cita.setObservaciones(motivo);
        return citaRepository.save(cita);
    }

    @Override
    public Cita completarCita(Long id, String diagnostico, String observaciones) {
        Cita cita = citaRepository.findById(id).orElseThrow();
        cita.setEstado(EstadoCita.COMPLETADA);
        cita.setDiagnostico(diagnostico);
        cita.setObservaciones(observaciones);
        return citaRepository.save(cita);
    }

    @Override
    public boolean existeCitaEnConflicto(Usuario doctor, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Long citaId) {
        // Implementar lógica para verificar conflictos de horario
        List<Cita> citasExistentes = citaRepository.findByFechaAndDoctor(fecha, doctor);
        
        boolean citaConflicto = citasExistentes.stream()
                .filter(c -> !c.getId().equals(citaId)) // Excluir la cita actual si es una actualización
                .anyMatch(c -> {
                    LocalTime inicioExistente = c.getHora();
                    LocalTime finExistente = inicioExistente.plusMinutes(c.getDuracionMinutos());
                    
                    // Verificar superposición de horarios
                    return !(horaFin.isBefore(inicioExistente) || horaInicio.isAfter(finExistente));
                });

        if (citaConflicto) {
            return true;
        }

        LocalDateTime inicioCita = LocalDateTime.of(fecha, horaInicio);
        LocalDateTime finCita = LocalDateTime.of(fecha, horaFin);
        return !eventoDoctorService.buscarConflictos(doctor, inicioCita, finCita).isEmpty();
    }

    @Override
    public double calcularCostoTotal(Cita cita) {
        return cita.getServicios().stream()
                .mapToDouble(cs -> cs.getPrecioUnitario() * cs.getCantidad())
                .sum();
    }
}
