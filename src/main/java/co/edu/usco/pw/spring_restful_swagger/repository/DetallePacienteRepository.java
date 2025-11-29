package co.edu.usco.pw.spring_restful_swagger.repository;

import co.edu.usco.pw.spring_restful_swagger.model.DetallePaciente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DetallePacienteRepository extends JpaRepository<DetallePaciente, Long> {
    Optional<DetallePaciente> findByUsuarioId(Long usuarioId);
    boolean existsByDocumentoIdentidad(String documentoIdentidad);
}
