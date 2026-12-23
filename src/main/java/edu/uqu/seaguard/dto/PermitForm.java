package edu.uqu.seaguard.dto;
import jakarta.validation.constraints.*;
import edu.uqu.seaguard.entity.TripPermit.Type;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
public record PermitForm(@NotNull Long boatId, @NotNull Type tripType, @NotBlank @Size(max=100) String departurePort,
    @NotNull @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime departureTime,
    @NotNull @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime expectedReturnTime) {}
