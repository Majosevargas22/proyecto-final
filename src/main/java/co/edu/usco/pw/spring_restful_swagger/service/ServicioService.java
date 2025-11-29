package co.edu.usco.pw.spring_restful_swagger.service;

import co.edu.usco.pw.spring_restful_swagger.model.Servicio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ServicioService {
    // Operaciones CRUD básicas
    List<Servicio> listarTodos();
    Page<Servicio> listarTodos(Pageable pageable);
    Optional<Servicio> buscarPorId(Long id);
    Servicio guardar(Servicio servicio);
    void eliminar(Long id);
    
    // Búsquedas por nombre
    List<Servicio> buscarPorNombre(String nombre);
    Page<Servicio> buscarPorNombre(String nombre, Pageable pageable);
    
    // Búsquedas por precio
    List<Servicio> buscarPorPrecioMenorIgual(Double precioMaximo);
    List<Servicio> buscarPorRangoPrecios(Double precioMinimo, Double precioMaximo);
    
    // Búsquedas por estado
    List<Servicio> buscarActivos();
    Page<Servicio> buscarActivos(Pageable pageable);
    
    // Validaciones
    boolean existePorNombre(String nombre);
    boolean existePorNombreYNoEsElMismo(Long id, String nombre);
    
    // Operaciones de negocio
    Servicio activarServicio(Long id);
    Servicio desactivarServicio(Long id);
    
    // Búsqueda general
    List<Servicio> buscar(String termino);
    Page<Servicio> buscar(String termino, Pageable pageable);
}
