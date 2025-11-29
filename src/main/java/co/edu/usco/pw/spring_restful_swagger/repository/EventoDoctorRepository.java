package co.edu.usco.pw.spring_restful_swagger.repository;

import co.edu.usco.pw.spring_restful_swagger.model.EventoDoctor;
import co.edu.usco.pw.spring_restful_swagger.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventoDoctorRepository extends JpaRepository<EventoDoctor, Long> {
    List<EventoDoctor> findByDoctorOrderByFechaInicioAsc(Usuario doctor);

    @Query("SELECT e FROM EventoDoctor e WHERE e.doctor = :doctor AND e.fechaFin > :inicio AND e.fechaInicio < :fin")
    List<EventoDoctor> findEventosConflicto(@Param("doctor") Usuario doctor,
                                              @Param("inicio") LocalDateTime inicio,
                                              @Param("fin") LocalDateTime fin);
}
