package es.iesjuanbosco.matriculasspring.service;

import es.iesjuanbosco.matriculasspring.entity.Usuario;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;


@Service
public class JwtService {

    public static final String ISSUER = "App-Incidencias";
    private final SecretKey secretKey;

    public JwtService(@Value("${jwt.secret}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Authentication authentication) {
        Usuario usuario = (Usuario) authentication.getPrincipal();   // el principal es nuestro Usuario
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))                  // quita FACTOR_PASSWORD, etc.
                .toList();

        return Jwts.builder()
                .subject(authentication.getName())                   // email
                .issuer(ISSUER)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 86400000))   // 24 h
                .claim("roles", roles)
                .claim("userId", usuario.getId())
                .claim("nombre", usuario.getNombre())
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public SecretKey getSecretKey() {
        return secretKey;
    }
}
