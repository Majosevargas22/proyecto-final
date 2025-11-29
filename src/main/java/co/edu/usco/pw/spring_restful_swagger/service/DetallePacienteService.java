package co.edu.usco.pw.spring_restful_swagger.service;

import co.edu.usco.pw.spring_restful_swagger.model.DetallePaciente;

import java.util.Optional;

public interface DetallePacienteService {
    DetallePaciente guardarDetalle(DetallePaciente detalle);
    Optional<DetallePaciente> obtenerPorUsuarioId(Long usuarioId);
    boolean existeDocumentoIdentidad(String documentoIdentidad);
    DetallePaciente actualizarDetalle(DetallePaciente detalle);
}
