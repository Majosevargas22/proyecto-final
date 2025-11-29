package co.edu.usco.pw.spring_restful_swagger.service;

import co.edu.usco.pw.spring_restful_swagger.model.DetallePaciente;
import co.edu.usco.pw.spring_restful_swagger.repository.DetallePacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class DetallePacienteServiceImpl implements DetallePacienteService {

    private final DetallePacienteRepository detallePacienteRepository;

    @Autowired
    public DetallePacienteServiceImpl(DetallePacienteRepository detallePacienteRepository) {
        this.detallePacienteRepository = detallePacienteRepository;
    }

    @Override
    public DetallePaciente guardarDetalle(DetallePaciente detalle) {
        return detallePacienteRepository.save(detalle);
    }

    @Override
    public Optional<DetallePaciente> obtenerPorUsuarioId(Long usuarioId) {
        return detallePacienteRepository.findByUsuarioId(usuarioId);
    }

    @Override
    public boolean existeDocumentoIdentidad(String documentoIdentidad) {
        return detallePacienteRepository.existsByDocumentoIdentidad(documentoIdentidad);
    }

    @Override
    public DetallePaciente actualizarDetalle(DetallePaciente detalle) {
        return detallePacienteRepository.save(detalle);
    }
}
