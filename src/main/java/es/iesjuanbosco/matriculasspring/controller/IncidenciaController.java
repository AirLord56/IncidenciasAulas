package es.iesjuanbosco.matriculasspring.controller;

import es.iesjuanbosco.matriculasspring.DTO.EstadoIncidenciaRequest;
import es.iesjuanbosco.matriculasspring.DTO.IncidenciaRequest;
import es.iesjuanbosco.matriculasspring.DTO.IncidenciaResponse;
import es.iesjuanbosco.matriculasspring.service.IncidenciaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/incidencias")
@RequiredArgsConstructor
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    // TECNICO y ADMIN pueden ver incidencias de cualquier autor
    private boolean esPrivilegiado(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("ROLE_TECNICO") || a.getAuthority().equals("ROLE_ADMIN"));
    }

    // POST /incidencias: cualquier usuario autenticado. El autor sale del token (authentication.getName() = email)
    @PostMapping
    public ResponseEntity<IncidenciaResponse> create(@Valid @RequestBody IncidenciaRequest req,
                                                     Authentication authentication) {
        return incidenciaService.create(req, authentication.getName())
                .map(i -> ResponseEntity.status(HttpStatus.CREATED).body(i))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // GET /incidencias: USER solo ve las suyas; TECNICO/ADMIN todas
    @GetMapping
    public List<IncidenciaResponse> findAll(Authentication authentication) {
        return incidenciaService.findAll(authentication.getName(), esPrivilegiado(authentication));
    }

    // GET /incidencias/{id}: 200 / 404 / 403 (incidencia ajena y sin rol privilegiado)
    @GetMapping("/{id}")
    public ResponseEntity<IncidenciaResponse> findById(@PathVariable Long id, Authentication authentication) {
        return incidenciaService.findById(id, authentication.getName(), esPrivilegiado(authentication))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // PATCH /incidencias/{id}/estado: solo TECNICO y ADMIN
    @PreAuthorize("hasAnyRole('TECNICO','ADMIN')")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<IncidenciaResponse> cambiarEstado(@PathVariable Long id,
                                                            @Valid @RequestBody EstadoIncidenciaRequest req) {
        return incidenciaService.cambiarEstado(id, req.estado())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // DELETE /incidencias/{id}: solo ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        return incidenciaService.deleteById(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
