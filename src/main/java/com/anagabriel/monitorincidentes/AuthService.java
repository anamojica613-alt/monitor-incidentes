package com.anagabriel.monitorincidentes;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Optional;

@Service
public class AuthService {

    // Mismo mensaje tanto si el usuario no existe como si la contraseña no coincide,
    // para no revelar qué usuarios hay.
    private static final String MENSAJE_LOGIN_INVALIDO = "Usuario o contraseña incorrectos";

    private final UsuarioRepository repositorio;
    private final PasswordEncoder codificador;
    private final JwtEncoder codificadorToken;

    public AuthService(UsuarioRepository repositorio, PasswordEncoder codificador, JwtEncoder codificadorToken) {
        this.repositorio = repositorio;
        this.codificador = codificador;
        this.codificadorToken = codificadorToken;
    }

    public TokenRespuesta iniciarSesion(SolicitudLogin datos) {
        String nombreUsuario = datos.nombreUsuario().strip().toLowerCase(Locale.ROOT);
        Optional<Usuario> usuario = repositorio.findByNombreUsuario(nombreUsuario);
        if (usuario.isEmpty() || !codificador.matches(datos.contrasena(), usuario.get().getContrasenaHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, MENSAJE_LOGIN_INVALIDO);
        }
        return new TokenRespuesta(generarToken(usuario.get()));
    }

    private String generarToken(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(usuario.getNombreUsuario())
                .claim("rol", usuario.getRol().name())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(1, ChronoUnit.HOURS))
                .build();
        // Sin indicar HS256 aquí, NimbusJwtEncoder intenta usar RSA (porque la clave
        // que le dimos en SeguridadConfig no es un par de llaves) y falla.
        JwsHeader encabezado = JwsHeader.with(MacAlgorithm.HS256).build();
        return codificadorToken.encode(JwtEncoderParameters.from(encabezado, claims)).getTokenValue();
    }
}
