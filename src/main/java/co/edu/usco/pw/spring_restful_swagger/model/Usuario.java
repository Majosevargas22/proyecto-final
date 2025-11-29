package co.edu.usco.pw.spring_restful_swagger.model;

import co.edu.usco.pw.spring_restful_swagger.model.DetalleDoctor;
import jakarta.persistence.*;
import lombok.Data;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidad que representa un usuario del sistema con roles administrativos,
 * médicos o de paciente. Cada usuario posee credenciales y puede tener detalles
 * adicionales según su rol (doctor o paciente).
 */
@Entity
@Table(name = "usuarios")
@Data
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String nombre;

    /** Apellido del usuario */
    @Column(nullable = false)
    private String apellido;

    /**
     * Obtiene el nombre completo del usuario concatenando nombre y apellido.
     * 
     * @return el nombre completo del usuario
     */
    public String getNombreCompleto() {
        return (nombre != null ? nombre : "") + " " + (apellido != null ? apellido : "");
    }

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "usuarios_roles",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "rol_id")
    )
    private Set<Rol> roles = new HashSet<>();

    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private DetallePaciente detallePaciente;

    /** Detalles adicionales si el usuario es doctor */
    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private DetalleDoctor detalleDoctor;
    
    /**
     * Agrega los detalles de paciente al usuario estableciendo la relación bidireccional.
     * 
     * @param detalle los detalles del paciente a agregar
     */
    public void agregarDetallePaciente(DetallePaciente detalle) {
        detalle.setUsuario(this);
        this.detallePaciente = detalle;
    }

    /**
     * Agrega los detalles de doctor al usuario estableciendo la relación bidireccional.
     * 
     * @param detalle los detalles del doctor a agregar
     */
    public void agregarDetalleDoctor(DetalleDoctor detalle) {
        detalle.setUsuario(this);
        this.detalleDoctor = detalle;
    }
}
