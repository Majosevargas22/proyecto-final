package co.edu.usco.pw.spring_restful_swagger.repository;

import co.edu.usco.pw.spring_restful_swagger.model.Cita;
import co.edu.usco.pw.spring_restful_swagger.model.Usuario;
import co.edu.usco.pw.spring_restful_swagger.model.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    // Consultas básicas
    List<Cita> findByPaciente(Usuario paciente);
    List<Cita> findByDoctor(Usuario doctor);
    List<Cita> findByEstado(EstadoCita estado);
    List<Cita> findByFecha(LocalDate fecha);
    List<Cita> findByPaciente_DetallePaciente_DocumentoIdentidad(String documentoIdentidad);
    List<Cita> findByFechaAndDoctor(LocalDate fecha, Usuario doctor);
    
    // Consultas personalizadas
    List<Cita> findByPacienteOrderByFechaDescHoraDesc(Usuario paciente);
    
    List<Cita> findByPacienteAndEstadoOrderByFechaAscHoraAsc(
        Usuario paciente, 
        EstadoCita estado
    );
    
    List<Cita> findByPacienteAndFechaGreaterThanEqualAndEstadoNotOrderByFechaAscHoraAsc(
        Usuario paciente, 
        LocalDate fecha, 
        EstadoCita estado
    );
    
    // Consultas por rango de fechas
    List<Cita> findByFechaBetween(LocalDate inicio, LocalDate fin);

    // Consultas filtradas para la agenda del doctor
    List<Cita> findByDoctorAndEstado(Usuario doctor, EstadoCita estado);
    List<Cita> findByDoctorAndFecha(Usuario doctor, LocalDate fecha);
    List<Cita> findByDoctorAndFechaAndEstado(Usuario doctor, LocalDate fecha, EstadoCita estado);
}
