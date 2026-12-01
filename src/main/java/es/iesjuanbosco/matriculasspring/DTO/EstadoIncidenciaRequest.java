package es.iesjuanbosco.matriculasspring.DTO;

import es.iesjuanbosco.matriculasspring.entity.Incidencia;
import jakarta.validation.constraints.NotNull;

/* Body de PATCH /incidencias/{id}/estado -> {"estado":"EN_PROCESO"} */
public record EstadoIncidenciaRequest(@NotNull(message = "El estado es obligatorio") Incidencia.Estado estado) {}
