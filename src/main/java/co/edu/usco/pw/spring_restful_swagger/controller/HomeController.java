package co.edu.usco.pw.spring_restful_swagger.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            for (GrantedAuthority ga : auth.getAuthorities()) {
                String role = ga.getAuthority();
                if ("ROLE_ADMINISTRADOR".equals(role)) {
                    return "redirect:/admin";
                }
                if ("ROLE_DOCTOR".equals(role)) {
                    return "redirect:/doctor";
                }
                if ("ROLE_PACIENTE".equals(role)) {
                    return "redirect:/cliente";
                }
            }
        }
        return "redirect:/login";
    }
}
