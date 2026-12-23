package edu.uqu.seaguard.dto;
import jakarta.validation.constraints.*;
import edu.uqu.seaguard.entity.User.Role;
public record Registration(@NotBlank @Size(max=100) String fullName, @NotBlank @Email @Size(max=254) String email,
    @NotBlank @Pattern(regexp="\\+?[0-9]{9,15}") String phone, @NotBlank @Pattern(regexp="[0-9]{10}") String nationalId,
    @NotBlank @Size(min=8,max=64) @Pattern(regexp="(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^a-zA-Z0-9]).+") String password,
    @NotNull Role role) { }
