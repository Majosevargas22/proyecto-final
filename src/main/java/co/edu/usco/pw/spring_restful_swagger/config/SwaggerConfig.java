package co.edu.usco.pw.spring_restful_swagger.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        
        return new OpenAPI()
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(
                        new Components()
                                .addSecuritySchemes(securitySchemeName,
                                        new SecurityScheme()
                                                .name(securitySchemeName)
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                )
                )
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Servidor de desarrollo")
                ))
                .info(new Info()
                        .title("API de Gestión de Parqueadero")
                        .version("1.0.0")
                        .description("""
                                ## Documentación de la API del Sistema de Gestión de Parqueadero
                                
                                Esta API proporciona los siguientes módulos principales:
                                - **Administración**: Gestión de usuarios, vehículos y configuraciones del sistema.
                                - **Acomodador**: Registro de entradas y salidas de vehículos.
                                - **Cliente**: Consulta de información de vehículos estacionados.
                                
                                ### Autenticación
                                La autenticación se realiza mediante JWT (JSON Web Tokens).
                                """)
                        .contact(new Contact()
                                .name("Soporte Técnico")
                                .email("soporte@parqueadero.edu.co")
                                .url("https://parqueadero.usco.edu.co/soporte"))
                        .license(new License()
                                .name("Licencia MIT")
                                .url("https://opensource.org/licenses/MIT"))
                        .termsOfService("https://parqueadero.usco.edu.co/terminos")
                );
    }
}
