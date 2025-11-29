package co.edu.usco.pw.spring_restful_swagger.repository;

import co.edu.usco.pw.spring_restful_swagger.model.Rol;
import co.edu.usco.pw.spring_restful_swagger.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);
    
    @Query("SELECT u FROM Usuario u JOIN u.roles r WHERE r.nombre = 'DOCTOR'")
    List<Usuario> findAllDoctores();
    
    @Query("SELECT u FROM Usuario u JOIN u.roles r WHERE r.nombre = 'PACIENTE'")
    List<Usuario> findAllPacientes();
    
    boolean existsByUsername(String username);
    
    @Query("SELECT u FROM Usuario u JOIN u.roles r WHERE u.id = :id AND r.nombre = 'DOCTOR'")
    Optional<Usuario> findDoctorById(@Param("id") Long id);
    
    @Query("SELECT u FROM Usuario u JOIN u.roles r WHERE u.id = :id AND r.nombre = 'PACIENTE'")
    Optional<Usuario> findPacienteById(@Param("id") Long id);

    @Query("SELECT u FROM Usuario u " +
            "LEFT JOIN FETCH u.detallePaciente dp " +
            "LEFT JOIN FETCH u.detalleDoctor dd " +
            "WHERE u.id = :id")
    Optional<Usuario> findByIdWithDetalles(@Param("id") Long id);
}
