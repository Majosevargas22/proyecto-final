package co.edu.usco.pw.spring_restful_swagger.service;

import co.edu.usco.pw.spring_restful_swagger.model.Servicio;
import co.edu.usco.pw.spring_restful_swagger.repository.ServicioRepository;
import co.edu.usco.pw.spring_restful_swagger.repository.CitaServicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ServicioServiceImpl implements ServicioService {

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private CitaServicioRepository citaServicioRepository;

    @Override
    public List<Servicio> listarTodos() {
        return servicioRepository.findAll();
    }

    @Override
    public Page<Servicio> listarTodos(Pageable pageable) {
        return servicioRepository.findAll(pageable);
    }

    @Override
    public Optional<Servicio> buscarPorId(Long id) {
        return servicioRepository.findById(id);
    }

    @Override
    public Servicio guardar(Servicio servicio) {
        return servicioRepository.save(servicio);
    }

    @Override
    public void eliminar(Long id) {
        citaServicioRepository.deleteByServicioId(id);
        servicioRepository.deleteById(id);
    }

    @Override
    public List<Servicio> buscarPorNombre(String nombre) {
        return servicioRepository.findByNombreContainingIgnoreCase(nombre);
    }

    @Override
    public Page<Servicio> buscarPorNombre(String nombre, Pageable pageable) {
        return servicioRepository.findByNombreContainingIgnoreCase(nombre, pageable);
    }

    @Override
    public List<Servicio> buscarPorPrecioMenorIgual(Double precioMaximo) {
        return servicioRepository.findByPrecioLessThanEqual(precioMaximo);
    }

    @Override
    public List<Servicio> buscarPorRangoPrecios(Double precioMinimo, Double precioMaximo) {
        return servicioRepository.findByPrecioBetween(precioMinimo, precioMaximo);
    }

    @Override
    public List<Servicio> buscarActivos() {
        return servicioRepository.findByActivoTrue();
    }

    @Override
    public Page<Servicio> buscarActivos(Pageable pageable) {
        return servicioRepository.findByActivoTrue(pageable);
    }

    @Override
    public boolean existePorNombre(String nombre) {
        return servicioRepository.existsByNombreIgnoreCase(nombre);
    }

    @Override
    public boolean existePorNombreYNoEsElMismo(Long id, String nombre) {
        return servicioRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id);
    }

    @Override
    public Servicio activarServicio(Long id) {
        Servicio servicio = servicioRepository.findById(id).orElseThrow();
        servicio.setActivo(true);
        return servicioRepository.save(servicio);
    }

    @Override
    public Servicio desactivarServicio(Long id) {
        Servicio servicio = servicioRepository.findById(id).orElseThrow();
        servicio.setActivo(false);
        return servicioRepository.save(servicio);
    }

    @Override
    public List<Servicio> buscar(String termino) {
        return servicioRepository.findByNombreContainingIgnoreCase(termino);
    }

    @Override
    public Page<Servicio> buscar(String termino, Pageable pageable) {
        return servicioRepository.findByNombreContainingIgnoreCase(termino, pageable);
    }
}
