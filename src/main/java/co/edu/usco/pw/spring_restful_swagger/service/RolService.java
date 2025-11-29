package co.edu.usco.pw.spring_restful_swagger.service;

import co.edu.usco.pw.spring_restful_swagger.model.Rol;

import java.util.List;
import java.util.Optional;

public interface RolService {
    // Obtener todos los roles
    List<Rol> listarTodos();
    
    // Buscar rol por ID
    Optional<Rol> buscarPorId(Long id);
    
    // Buscar rol por nombre
    Optional<Rol> buscarPorNombre(String nombre);
    
    // Guardar o actualizar un rol
    Rol guardar(Rol rol);
    
    // Eliminar un rol por ID
    void eliminar(Long id);
    
    // Verificar si existe un rol por nombre
    boolean existePorNombre(String nombre);
    
    // Inicializar roles básicos si no existen
    void inicializarRoles();
}
