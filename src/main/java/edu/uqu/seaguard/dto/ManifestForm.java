package edu.uqu.seaguard.dto;
import jakarta.validation.constraints.*;
public record ManifestForm(@NotBlank @Size(max=100) String passengerName,
    @NotBlank @Pattern(regexp="[0-9]{10}") String nationalId, @NotBlank @Pattern(regexp="\\+?[0-9]{9,15}") String phone,
    @NotBlank @Size(max=100) String emergencyContactName, @NotBlank @Pattern(regexp="\\+?[0-9]{9,15}") String emergencyContactPhone,
    @Email @Size(max=254) String email) {}
