package co.edu.usco.pw.spring_restful_swagger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de la aplicación Spring Boot para el sistema de gestión de citas médicas.
 *
 * <p>Incluye gestión de usuarios, programación de citas, servicios médicos,
 * reportes PDF con JasperReports y autenticación (web + API con JWT).</p>
 *
 * @author Universidad Surcolombiana
 * @version 1.0
 * @since 2025
 */
@SpringBootApplication
public class SpringRestfulSwaggerApplication {

	/**
	 * Método principal que inicia la aplicación Spring Boot.
	 * 
	 * @param args argumentos de línea de comandos
	 */
	public static void main(String[] args) {
		SpringApplication.run(SpringRestfulSwaggerApplication.class, args);
	}

}
