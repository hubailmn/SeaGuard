package edu.uqu.seaguard.controller.api;
import edu.uqu.seaguard.exception.DomainException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.time.Instant;
import java.util.Map;
@RestControllerAdvice(basePackages="edu.uqu.seaguard.controller.api")
public class ApiErrors {
    private ResponseEntity<?> error(HttpStatus status,String msg,HttpServletRequest r){return ResponseEntity.status(status).body(Map.of("timestamp",Instant.now(),"status",status.value(),"error",status.name(),"message",msg,"path",r.getRequestURI()));}
    @ExceptionHandler(DomainException.class) ResponseEntity<?> domain(DomainException e,HttpServletRequest r){return error(e.status,e.getMessage(),r);}
    @ExceptionHandler({MethodArgumentNotValidException.class,HttpMessageNotReadableException.class}) ResponseEntity<?> validation(Exception e,HttpServletRequest r){return error(HttpStatus.BAD_REQUEST,"Invalid request data.",r);}
    @ExceptionHandler(Exception.class) ResponseEntity<?> other(Exception e,HttpServletRequest r){return error(HttpStatus.INTERNAL_SERVER_ERROR,"Request could not be completed.",r);}
}
