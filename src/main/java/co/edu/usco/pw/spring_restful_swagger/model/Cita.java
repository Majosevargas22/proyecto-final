package co.edu.usco.pw.spring_restful_swagger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import co.edu.usco.pw.spring_restful_swagger.model.EstadoCita;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidad que representa una cita médica que conecta a un paciente con un doctor en
 * una fecha y hora determinados, incluyendo los servicios prestados y su estado.
 * Los posibles estados están definidos en {@link EstadoCita} (pendiente, confirmada,
 * completada o cancelada).
 */
@Entity
@Table(name = "citas")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime hora;

    // Duración de la cita en minutos (usado por CitaServiceImpl)
    @Column(name = "duracion_minutos", nullable = false)
    private Integer duracionMinutos = 30;

    private String motivo;

    @Column(name = "valor_estimado")
    private Double valorEstimado;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    // Diagnóstico de la cita (usado al completar la cita en CitaServiceImpl)
    @Column(columnDefinition = "TEXT")
    private String diagnostico;

    @OneToMany(mappedBy = "cita", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<CitaServicio> servicios = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "paciente_id", nullable = false)
    @NotNull(message = "El paciente es requerido")
    private Usuario paciente;

    @ManyToOne
    @JoinColumn(name = "doctor_id", nullable = false)
    @NotNull(message = "El doctor es requerido")
    private Usuario doctor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(20) DEFAULT 'PENDIENTE'")
    private EstadoCita estado = EstadoCita.PENDIENTE;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDate fechaCreacion = LocalDate.now();

    /**
     * Agrega un servicio a la cita creando la relación bidireccional.
     * 
     * @param servicio el servicio médico a agregar a la cita
     */
    public void agregarServicio(Servicio servicio) {
        CitaServicio citaServicio = new CitaServicio(this, servicio);
        servicios.add(citaServicio);
    }

    /**
     * Quita un servicio de la cita.
     * 
     * @param servicio el servicio médico a quitar de la cita
     */
    public void quitarServicio(Servicio servicio) {
        CitaServicio citaServicio = new CitaServicio(this, servicio);
        servicios.remove(citaServicio);
    }
    
    /**
     * Calcula el costo total de la cita sumando todos los servicios.
     * 
     * @return el valor total de la cita basado en los servicios incluidos
     */
    public Double calcularTotal() {
        return servicios.stream()
            .mapToDouble(cs -> cs.getPrecioUnitario() * cs.getCantidad())
            .sum();
    }
}
