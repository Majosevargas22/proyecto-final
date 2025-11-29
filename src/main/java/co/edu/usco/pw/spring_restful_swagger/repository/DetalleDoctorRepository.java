package co.edu.usco.pw.spring_restful_swagger.repository;

import co.edu.usco.pw.spring_restful_swagger.model.DetalleDoctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface DetalleDoctorRepository extends JpaRepository<DetalleDoctor, Long> {

    Optional<DetalleDoctor> findByNumeroDocumento(String numeroDocumento);
}
