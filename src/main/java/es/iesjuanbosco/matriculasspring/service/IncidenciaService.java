package es.iesjuanbosco.matriculasspring.service;

import es.iesjuanbosco.matriculasspring.DTO.IncidenciaRequest;
import es.iesjuanbosco.matriculasspring.DTO.IncidenciaResponse;
import es.iesjuanbosco.matriculasspring.entity.Incidencia;
import es.iesjuanbosco.matriculasspring.entity.Usuario;
import es.iesjuanbosco.matriculasspring.exception.AccesoDenegadoException;
import es.iesjuanbosco.matriculasspring.repository.IncidenciaRepository;
import es.iesjuanbosco.matriculasspring.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IncidenciaService {

    private final IncidenciaRepository incidenciaRepository;
    private final UsuarioRepository usuarioRepository;

    // El autor se obtiene del email de la AUTENTICACIÓN (token), nunca del cliente
    public Optional<IncidenciaResponse> create(IncidenciaRequest req, String emailAutenticado) {
        return usuarioRepository.findByEmail(emailAutenticado).map(autor -> {
            Incidencia incidencia = Incidencia.builder()
                    .titulo(req.titulo())
                    .descripcion(req.descripcion())
                    .autor(autor)
                    .build();                                   // fecha y estado ABIERTA los pone @PrePersist
            return toResponse(incidenciaRepository.save(incidencia));
        });
    }

    // Listado: TECNICO/ADMIN (privilegiado) ven todas; USER solo las suyas
    public List<IncidenciaResponse> findAll(String email, boolean privilegiado) {
        List<Incidencia> lista = privilegiado
                ? incidenciaRepository.findAll()
                : incidenciaRepository.findByAutorEmail(email);
        return lista.stream().map(this::toResponse).toList();
    }

    // RETO PRINCIPAL: no existe -> empty (404). Existe pero es ajena y no eres TECNICO/ADMIN -> 403
    public Optional<IncidenciaResponse> findById(Long id, String email, boolean privilegiado) {
        Optional<Incidencia> incidencia = incidenciaRepository.findById(id);
        if (incidencia.isEmpty()) {
            return Optional.empty();
        }
        boolean esPropia = incidencia.get().getAutor().getEmail().equals(email);
        if (!privilegiado && !esPropia) {
            throw new AccesoDenegadoException();
        }
        return Optional.of(toResponse(incidencia.get()));
    }

    public Optional<IncidenciaResponse> cambiarEstado(Long id, Incidencia.Estado estado) {
        return incidenciaRepository.findById(id).map(i -> {
            i.setEstado(estado);
            return toResponse(incidenciaRepository.save(i));
        });
    }

    public boolean deleteById(Long id) {
        if (!incidenciaRepository.existsById(id)) {
            return false;
        }
        incidenciaRepository.deleteById(id);
        return true;
    }

    private IncidenciaResponse toResponse(Incidencia i) {
        return IncidenciaResponse.builder()
                .id(i.getId()).titulo(i.getTitulo()).descripcion(i.getDescripcion())
                .fechaCreacion(i.getFechaCreacion()).estado(i.getEstado())
                .autorEmail(i.getAutor().getEmail()).autorNombre(i.getAutor().getNombre())
                .build();
    }
}
