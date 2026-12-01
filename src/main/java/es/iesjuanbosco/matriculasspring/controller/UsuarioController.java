package es.iesjuanbosco.matriculasspring.controller;

import es.iesjuanbosco.matriculasspring.DTO.RolRequest;
import es.iesjuanbosco.matriculasspring.DTO.UsuarioResponse;
import es.iesjuanbosco.matriculasspring.entity.DetalleUsuario;
import es.iesjuanbosco.matriculasspring.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/* Gestión de usuarios. En SecurityConfig: /usuarios/** solo ADMIN, salvo /usuarios/miperfil (cualquiera). */
@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    // GET /usuarios/miperfil -> datos del usuario del token
    @GetMapping("/miperfil")
    public ResponseEntity<UsuarioResponse> miPerfil(Authentication authentication) {
        return usuarioService.miPerfil(authentication.getName()).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<UsuarioResponse> getUsuarios() {
        return usuarioService.getUsuarios();
    }

    @GetMapping("/buscar")
    public List<UsuarioResponse> buscar(@RequestParam String nombre) {
        return usuarioService.buscarUsuariosPorNombre(nombre);
    }

    // PATCH /usuarios/{id}/roles  body {"rol":"ROLE_MEDICO"}  -> solo ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{usuarioId}/roles")
    public ResponseEntity<UsuarioResponse> cambiarRol(@PathVariable String usuarioId,
                                                      @Valid @RequestBody RolRequest req) {
        return usuarioService.cambiarRol(usuarioId, req.rol()).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Relación 1:1 con DetalleUsuario
    @PostMapping("/{usuarioId}/detalle-usuario")
    public ResponseEntity<DetalleUsuario> createDetalleUsuario(@PathVariable String usuarioId,
                                                               @RequestBody DetalleUsuario detalleUsuario) {
        return usuarioService.createDetalleUsuario(usuarioId, detalleUsuario)
                .map(d -> ResponseEntity.status(HttpStatus.CREATED).body(d))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{usuarioId}/detalle-usuario")
    public ResponseEntity<DetalleUsuario> findDetalleUsuario(@PathVariable String usuarioId) {
        return usuarioService.findDetalleUsuario(usuarioId).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{usuarioId}/detalle-usuario")
    public ResponseEntity<Void> deleteDetalleUsuario(@PathVariable String usuarioId) {
        return usuarioService.deleteDetalleUsuario(usuarioId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
