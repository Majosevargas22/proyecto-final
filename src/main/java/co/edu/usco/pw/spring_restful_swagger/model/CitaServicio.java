package co.edu.usco.pw.spring_restful_swagger.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Table(name = "cita_servicio")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CitaServicio {

    @EmbeddedId
    @EqualsAndHashCode.Include
    private CitaServicioId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("citaId")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Cita cita;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("servicioId")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Servicio servicio;

    @Column(nullable = false)
    private Integer cantidad = 1;

    @Column(nullable = false)
    private Double precioUnitario;

    public CitaServicio(Cita cita, Servicio servicio, Integer cantidad) {
        this.cita = cita;
        this.servicio = servicio;
        this.id = new CitaServicioId(cita.getId(), servicio.getId());
        this.precioUnitario = servicio.getPrecio();
        this.cantidad = cantidad != null ? cantidad : 1;
    }

    // Clase para la clave primaria compuesta
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CitaServicioId implements java.io.Serializable {
        @Column(name = "cita_id")
        private Long citaId;
        
        @Column(name = "servicio_id")
        private Long servicioId;
        
        // Implementación de equals y hashCode para garantizar el correcto funcionamiento
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            
            CitaServicioId that = (CitaServicioId) o;
            
            if (!citaId.equals(that.citaId)) return false;
            return servicioId.equals(that.servicioId);
        }
        
        @Override
        public int hashCode() {
            int result = citaId.hashCode();
            result = 31 * result + servicioId.hashCode();
            return result;
        }
    }
}
