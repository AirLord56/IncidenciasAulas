package es.iesjuanbosco.matriculasspring.DTO;

import es.iesjuanbosco.matriculasspring.entity.Incidencia;
import lombok.*;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class IncidenciaResponse {
    private Long id;
    private String titulo;
    private String descripcion;
    private LocalDateTime fechaCreacion;
    private Incidencia.Estado estado;
    private String autorEmail;      // solo el email: nunca devolver la entidad Usuario (lleva la contraseña)
    private String autorNombre;
}
