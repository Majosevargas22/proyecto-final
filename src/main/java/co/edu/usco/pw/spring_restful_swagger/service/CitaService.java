package co.edu.usco.pw.spring_restful_swagger.service;

import co.edu.usco.pw.spring_restful_swagger.model.Cita;
import co.edu.usco.pw.spring_restful_swagger.model.EstadoCita;
import co.edu.usco.pw.spring_restful_swagger.model.Servicio;
import co.edu.usco.pw.spring_restful_swagger.model.Usuario;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface CitaService {
    // Operaciones CRUD básicas
    List<Cita> listarTodas();
    Optional<Cita> buscarPorId(Long id);
    Cita guardar(Cita cita);
    void eliminar(Long id);
    
    // Búsquedas por paciente
    List<Cita> buscarPorPaciente(Usuario paciente);
    List<Cita> buscarPorPacienteYEstado(Usuario paciente, EstadoCita estado);
    List<Cita> buscarProximasPorPaciente(Usuario paciente);
    List<Cita> buscarPorIdentificacionPaciente(String identificacion);
    
    // Búsquedas por doctor
    List<Cita> buscarPorDoctor(Usuario doctor);
    List<Cita> buscarPorDoctorYFecha(Usuario doctor, LocalDate fecha);
    List<Cita> buscarPorDoctorYEstado(Usuario doctor, EstadoCita estado);
    List<Cita> buscarPorDoctorYFechaYEstado(Usuario doctor, LocalDate fecha, EstadoCita estado);
    
    // Búsquedas por fecha y estado
    List<Cita> buscarPorFecha(LocalDate fecha);
    List<Cita> buscarPorRangoFechas(LocalDate inicio, LocalDate fin);
    List<Cita> buscarPorEstado(EstadoCita estado);
    
    // Gestión de servicios en la cita
    Cita agregarServicioACita(Long citaId, Servicio servicio, int cantidad);
    Cita quitarServicioDeCita(Long citaId, Long servicioId);
    
    // Operaciones de negocio
    Cita programarCita(Cita cita, Set<Servicio> servicios);
    Cita confirmarCita(Long id);
    Cita cancelarCita(Long id, String motivo);
    Cita completarCita(Long id, String diagnostico, String observaciones);
    
    // Validaciones
    boolean existeCitaEnConflicto(Usuario doctor, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Long citaId);
    double calcularCostoTotal(Cita cita);
}
