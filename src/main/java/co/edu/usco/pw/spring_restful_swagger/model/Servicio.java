package co.edu.usco.pw.spring_restful_swagger.model;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Entidad que representa un servicio médico ofrecido por la clínica.
 * <p>
 * Los servicios pueden ser asociados a citas médicas a través de {@link CitaServicio}.
 * Cada servicio tiene un precio y una duración estimada en minutos.
 * </p>
 * <p>
 * Ejemplos de servicios: Consulta General, Examen de Sangre, Radiografía, etc.
 * </p>
 * 
 * @author Universidad Surcolombiana
 * @version 1.0
 * @see Cita
 * @see CitaServicio
 */
@Entity
@Table(name = "servicios")
@Data
public class Servicio {

    /** Identificador único del servicio */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nombre del servicio (único en el sistema) */
    @Column(nullable = false, unique = true)
    private String nombre;

    /** Descripción detallada del servicio */
    private String descripcion;
    
    /** Precio del servicio en pesos colombianos */
    @Column(nullable = false)
    private Double precio;
    
    /** Duración estimada del servicio en minutos */
    @Column(name = "duracion_minutos")
    private Integer duracionMinutos;
    
    /** Indica si el servicio está activo y disponible para agendar */
    @Column(columnDefinition = "boolean default true")
    private Boolean activo = true;
}
