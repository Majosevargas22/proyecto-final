package co.edu.usco.pw.spring_restful_swagger.repository;

import co.edu.usco.pw.spring_restful_swagger.model.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {
    List<Servicio> findByActivoTrue();
    List<Servicio> findByNombreContainingIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCase(String nombre);
    List<Servicio> findByPrecioLessThanEqual(Double precioMaximo);
    List<Servicio> findByPrecioBetween(Double precioMin, Double precioMax);
}
