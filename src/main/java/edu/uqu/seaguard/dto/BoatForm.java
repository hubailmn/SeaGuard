package edu.uqu.seaguard.dto;
import jakarta.validation.constraints.*;
import edu.uqu.seaguard.entity.Boat.Status;
public record BoatForm(@NotBlank @Size(max=80) String boatName, @NotBlank @Pattern(regexp="[A-Za-z0-9-]{3,30}") String registrationNo,
    @Min(1) @Max(1000) int capacity, @NotBlank @Size(max=50) String boatType, @NotNull Status status) {}
