package co.edu.usco.pw.spring_restful_swagger.service;

import co.edu.usco.pw.spring_restful_swagger.model.EventoDoctor;
import co.edu.usco.pw.spring_restful_swagger.model.Usuario;
import co.edu.usco.pw.spring_restful_swagger.repository.EventoDoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class EventoDoctorServiceImpl implements EventoDoctorService {

    @Autowired
    private EventoDoctorRepository eventoDoctorRepository;

    @Override
    public List<EventoDoctor> listarPorDoctor(Usuario doctor) {
        return eventoDoctorRepository.findByDoctorOrderByFechaInicioAsc(doctor);
    }

    @Override
    public EventoDoctor guardar(EventoDoctor evento) {
        return eventoDoctorRepository.save(evento);
    }

    @Override
    public List<EventoDoctor> buscarConflictos(Usuario doctor, LocalDateTime inicio, LocalDateTime fin) {
        return eventoDoctorRepository.findEventosConflicto(doctor, inicio, fin);
    }

    @Override
    public Optional<EventoDoctor> buscarPorId(Long id) {
        return eventoDoctorRepository.findById(id);
    }

    @Override
    public void eliminar(Long id) {
        eventoDoctorRepository.deleteById(id);
    }
}
