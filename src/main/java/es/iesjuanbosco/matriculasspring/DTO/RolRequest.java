package es.iesjuanbosco.matriculasspring.DTO;

import jakarta.validation.constraints.NotBlank;


public record RolRequest(@NotBlank(message = "El rol es obligatorio") String rol) {}
