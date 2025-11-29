package co.edu.usco.pw.spring_restful_swagger.repository;

import co.edu.usco.pw.spring_restful_swagger.model.CitaServicio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CitaServicioRepository extends JpaRepository<CitaServicio, Long> {
    void deleteByServicioId(Long servicioId);
}
