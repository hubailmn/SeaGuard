package edu.uqu.seaguard.exception;
import org.springframework.http.HttpStatus;
public class DomainException extends RuntimeException {
    public final HttpStatus status;
    public DomainException(HttpStatus status, String message) { super(message); this.status=status; }
    public static DomainException bad(String message) { return new DomainException(HttpStatus.BAD_REQUEST,message); }
    public static DomainException missing() { return new DomainException(HttpStatus.NOT_FOUND,"Resource not found."); }
    public static DomainException forbidden() { return new DomainException(HttpStatus.FORBIDDEN,"Access denied."); }
}
