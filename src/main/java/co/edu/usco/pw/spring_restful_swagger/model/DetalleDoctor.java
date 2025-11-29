package co.edu.usco.pw.spring_restful_swagger.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "detalle_doctor")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class DetalleDoctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido;

    @Column(name = "especialidad_principal", nullable = false)
    private String especialidadPrincipal;

    @Column(name = "numero_documento", nullable = false, unique = true)
    private String numeroDocumento;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    private String genero;

    @Column(columnDefinition = "TEXT")
    private String biografia;

    @Column(name = "correo_electronico", nullable = false)
    private String correoElectronico;

    @Column(nullable = false)
    private String telefono;

    @Column(name = "direccion_consultorio")
    private String direccionConsultorio;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "doctor_especialidades", joinColumns = @JoinColumn(name = "detalle_doctor_id"))
    @Column(name = "especialidad")
    private Set<String> especialidades = new LinkedHashSet<>();

    @Column(name = "duracion_cita_minutos")
    private Integer duracionCitaMinutos;

    @Column(name = "inicio_jornada")
    private LocalTime inicioJornada;

    @Column(name = "fin_jornada")
    private LocalTime finJornada;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    @ToString.Exclude
    private Usuario usuario;
}
