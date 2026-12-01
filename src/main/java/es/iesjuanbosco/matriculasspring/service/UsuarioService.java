package es.iesjuanbosco.matriculasspring.service;

import es.iesjuanbosco.matriculasspring.DTO.UsuarioResponse;
import es.iesjuanbosco.matriculasspring.entity.DetalleUsuario;
import es.iesjuanbosco.matriculasspring.entity.Usuario;
import es.iesjuanbosco.matriculasspring.exception.RolInvalidoException;
import es.iesjuanbosco.matriculasspring.repository.DetalleUsuarioRepository;
import es.iesjuanbosco.matriculasspring.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final DetalleUsuarioRepository detalleUsuarioRepository;

    private static final Set<String> ROLES_VALIDOS =
            Set.of("ROLE_USER", "ROLE_TECNICO", "ROLE_ADMIN");

    // ADMIN cambia el rol de un usuario. Se VALIDA en el backend que el rol exista (400 si no)
    public Optional<UsuarioResponse> cambiarRol(String usuarioId, String rol) {
        if (!ROLES_VALIDOS.contains(rol)) {
            throw new RolInvalidoException(rol);
        }
        return usuarioRepository.findById(usuarioId).map(u -> {
            u.setRoles(rol);
            return toResponse(usuarioRepository.save(u));
        });
    }

    // Perfil del usuario logueado (el email viene del token)
    public Optional<UsuarioResponse> miPerfil(String email) {
        return usuarioRepository.findByEmail(email).map(this::toResponse);
    }

    public List<UsuarioResponse> getUsuarios() {
        return usuarioRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<UsuarioResponse> buscarUsuariosPorNombre(String nombre) {
        return usuarioRepository.findByNombreContainingIgnoreCase(nombre).stream().map(this::toResponse).toList();
    }

    // ---- Relación 1:1 Usuario - DetalleUsuario (igual que en el proyecto original) ----
    public Optional<DetalleUsuario> createDetalleUsuario(String usuarioId, DetalleUsuario detalleUsuario) {
        return usuarioRepository.findById(usuarioId).map(usuario -> {
            detalleUsuario.setId(null);
            detalleUsuario.setUsuario(usuario);
            usuario.setDetalleUsuario(detalleUsuario);
            return detalleUsuarioRepository.save(detalleUsuario);
        });
    }

    public Optional<DetalleUsuario> findDetalleUsuario(String usuarioId) {
        return usuarioRepository.findById(usuarioId).map(Usuario::getDetalleUsuario);
    }

    public boolean deleteDetalleUsuario(String usuarioId) {
        return usuarioRepository.findById(usuarioId).map(usuario -> {
            DetalleUsuario detalle = usuario.getDetalleUsuario();
            if (detalle == null) {
                return false;
            }
            usuario.setDetalleUsuario(null);
            detalleUsuarioRepository.delete(detalle);
            return true;
        }).orElse(false);
    }

    // NUNCA devolver la entidad Usuario
    private UsuarioResponse toResponse(Usuario u) {
        return UsuarioResponse.builder()
                .id(u.getId()).email(u.getEmail()).nombre(u.getNombre()).apellidos(u.getApellidos()).roles(u.getRoles())
                .build();
    }
}
