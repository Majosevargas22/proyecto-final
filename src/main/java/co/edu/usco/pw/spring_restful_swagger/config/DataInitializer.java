package co.edu.usco.pw.spring_restful_swagger.config;

import co.edu.usco.pw.spring_restful_swagger.model.DetalleDoctor;
import co.edu.usco.pw.spring_restful_swagger.model.DetallePaciente;
import co.edu.usco.pw.spring_restful_swagger.model.Rol;
import co.edu.usco.pw.spring_restful_swagger.model.Servicio;
import co.edu.usco.pw.spring_restful_swagger.model.Usuario;
import co.edu.usco.pw.spring_restful_swagger.repository.RolRepository;
import co.edu.usco.pw.spring_restful_swagger.repository.ServicioRepository;
import co.edu.usco.pw.spring_restful_swagger.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Crear roles si no existen
        createRoleIfNotFound("ADMINISTRADOR");
        createRoleIfNotFound("DOCTOR");
        createRoleIfNotFound("PACIENTE");
        
        // Crear servicios por defecto
        crearServiciosPorDefecto();

        // Crear usuario administrador por defecto
        if (usuarioRepository.findByUsername("admin").isEmpty()) {
            Usuario admin = new Usuario();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setNombre("Administrador");
            admin.setApellido("Default");

            Set<Rol> roles = new HashSet<>();
            roles.add(rolRepository.findByNombre("ADMINISTRADOR").get());
            admin.setRoles(roles);

            usuarioRepository.save(admin);
        }

        // Crear usuario doctor por defecto
        if (usuarioRepository.findByUsername("doctor").isEmpty()) {
            Usuario doctor = new Usuario();
            doctor.setUsername("doctor");
            doctor.setPassword(passwordEncoder.encode("doctor123"));
            doctor.setNombre("Juan");
            doctor.setApellido("Pérez");

            Set<Rol> roles = new HashSet<>();
            roles.add(rolRepository.findByNombre("DOCTOR").get());
            doctor.setRoles(roles);

            DetalleDoctor detalleDoctor = new DetalleDoctor();
            detalleDoctor.setNombre("Juan");
            detalleDoctor.setApellido("Pérez");
            detalleDoctor.setEspecialidadPrincipal("Cardiólogo");
            detalleDoctor.setNumeroDocumento("12.345.678");
            detalleDoctor.setFechaNacimiento(LocalDate.of(1985, 7, 15));
            detalleDoctor.setGenero("Masculino");
            detalleDoctor.setBiografia("Cardiólogo con más de 10 años de experiencia en el diagnóstico y tratamiento de enfermedades cardiovasculares. Especializado en ecocardiografía y rehabilitación cardíaca.");
            detalleDoctor.setCorreoElectronico("juan.perez@odontologia.com");
            detalleDoctor.setTelefono("+57 300 123 4567");
            detalleDoctor.setDireccionConsultorio("Carrera 15 # 85-24, Consultorio 502");
            doctor.agregarDetalleDoctor(detalleDoctor);

            usuarioRepository.save(doctor);
        }

        // Crear usuario paciente por defecto
        Optional<Usuario> pacientePersistidoOpt = usuarioRepository.findByUsername("paciente");
        if (pacientePersistidoOpt.isEmpty()) {
            Usuario paciente = new Usuario();
            paciente.setUsername("paciente");
            paciente.setPassword(passwordEncoder.encode("paciente123"));
            paciente.setNombre("Lorena");
            paciente.setApellido("López");

            Set<Rol> roles = new HashSet<>();
            roles.add(rolRepository.findByNombre("PACIENTE").get());
            paciente.setRoles(roles);

            aplicarDetallePacienteEjemplo(paciente);
            usuarioRepository.save(paciente);
        } else {
            Usuario pacienteExistente = pacientePersistidoOpt.get();
            aplicarDetallePacienteEjemplo(pacienteExistente);
            usuarioRepository.save(pacienteExistente);
        }
    }

    private void aplicarDetallePacienteEjemplo(Usuario paciente) {
        DetallePaciente detallePaciente = paciente.getDetallePaciente();
        if (detallePaciente == null) {
            detallePaciente = new DetallePaciente();
            paciente.agregarDetallePaciente(detallePaciente);
        }
        if (isBlank(detallePaciente.getDireccion())) {
            detallePaciente.setDireccion("Calle Principal 123, Ciudad");
        }
        if (isBlank(detallePaciente.getTelefono())) {
            detallePaciente.setTelefono("+57 300 000 0000");
        }
        if (isBlank(detallePaciente.getEmail())) {
            detallePaciente.setEmail("paciente@odontologia.com");
        }
        if (isBlank(detallePaciente.getTipoSangre())) {
            detallePaciente.setTipoSangre("O+");
        }
        if (isBlank(detallePaciente.getDocumentoIdentidad())) {
            detallePaciente.setDocumentoIdentidad("12345678");
        }
        if (isBlank(detallePaciente.getGenero())) {
            detallePaciente.setGenero("FEMENINO");
        }
        if (isBlank(detallePaciente.getEps())) {
            detallePaciente.setEps("Salud Total");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void createRoleIfNotFound(String roleName) {
        if (rolRepository.findByNombre(roleName).isEmpty()) {
            Rol rol = new Rol();
            rol.setNombre(roleName);
            rolRepository.save(rol);
        }
    }
    
    private void crearServiciosPorDefecto() {
        if (servicioRepository.count() == 0) {
            // Servicio 1: Extracción de muelas
            Servicio extraccionMuelas = new Servicio();
            extraccionMuelas.setNombre("Extracción de Muelas");
            extraccionMuelas.setDescripcion("Extracción profesional de piezas dentales");
            extraccionMuelas.setPrecio(150000.0);
            extraccionMuelas.setDuracionMinutos(45);
            servicioRepository.save(extraccionMuelas);
            
            // Servicio 2: Limpieza Dental
            Servicio limpiezaDental = new Servicio();
            limpiezaDental.setNombre("Limpieza Dental");
            limpiezaDental.setDescripcion("Limpieza profesional y eliminación de sarro");
            limpiezaDental.setPrecio(80000.0);
            limpiezaDental.setDuracionMinutos(30);
            servicioRepository.save(limpiezaDental);
            
            // Servicio 3: Blanqueamiento Dental
            Servicio blanqueamiento = new Servicio();
            blanqueamiento.setNombre("Blanqueamiento Dental");
            blanqueamiento.setDescripcion("Tratamiento para aclarar el tono de los dientes");
            blanqueamiento.setPrecio(250000.0);
            blanqueamiento.setDuracionMinutos(60);
            servicioRepository.save(blanqueamiento);
        }
    }
}

