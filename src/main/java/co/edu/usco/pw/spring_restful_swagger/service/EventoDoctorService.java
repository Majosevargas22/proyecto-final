package co.edu.usco.pw.spring_restful_swagger.service;

import co.edu.usco.pw.spring_restful_swagger.model.EventoDoctor;
import co.edu.usco.pw.spring_restful_swagger.model.Usuario;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EventoDoctorService {
    List<EventoDoctor> listarPorDoctor(Usuario doctor);
    EventoDoctor guardar(EventoDoctor evento);
    List<EventoDoctor> buscarConflictos(Usuario doctor, LocalDateTime inicio, LocalDateTime fin);
    Optional<EventoDoctor> buscarPorId(Long id);
    void eliminar(Long id);
}
