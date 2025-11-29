package co.edu.usco.pw.spring_restful_swagger.repository;

import co.edu.usco.pw.spring_restful_swagger.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {
    Optional<Rol> findByNombre(String nombre);
}
