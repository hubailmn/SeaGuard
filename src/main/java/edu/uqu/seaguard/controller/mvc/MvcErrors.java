package edu.uqu.seaguard.controller.mvc;
import edu.uqu.seaguard.exception.DomainException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;
@ControllerAdvice(basePackages="edu.uqu.seaguard.controller.mvc")
public class MvcErrors {
    @ExceptionHandler(DomainException.class) String domain(DomainException ex, HttpServletResponse response, Model model) {
        response.setStatus(ex.status.value()); model.addAttribute("message",ex.getMessage()); return "error/domain";
    }
}
