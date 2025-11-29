package co.edu.usco.pw.spring_restful_swagger.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public String handleError(HttpServletRequest request, Exception ex) {
        String errorMessage = "Error inesperado";
        try {
            errorMessage = URLEncoder.encode(ex.getMessage(), StandardCharsets.UTF_8.toString());
        } catch (Exception e) {
            // Si hay error al codificar, usar mensaje por defecto
        }
        return "redirect:/error?message=" + errorMessage;
    }
}
