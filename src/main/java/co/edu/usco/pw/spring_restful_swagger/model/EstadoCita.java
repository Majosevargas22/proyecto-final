package co.edu.usco.pw.spring_restful_swagger.model;

/**
 * Enumeración que define los posibles estados de una cita médica.
 * Flujo típico: PENDIENTE → CONFIRMADA → COMPLETADA, con la opción de
 * CANCELADA desde los dos primeros estados.
 */
public enum EstadoCita {
    /** Cita programada pero aún no confirmada por el paciente o doctor */
    PENDIENTE,
    
    /** Cita confirmada y lista para ser atendida */
    CONFIRMADA,
    
    /** Cita cancelada por el paciente, doctor o administrador */
    CANCELADA,
    
    /** Cita realizada exitosamente */
    COMPLETADA
}
