package br.pucminas.matriculas.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import br.pucminas.matriculas.dto.*;
import br.pucminas.matriculas.exception.ApiException;
import br.pucminas.matriculas.model.*;
import br.pucminas.matriculas.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;
    private final long horasExpiracao;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtEncoder jwtEncoder,
                       @Value("${app.jwt.horas-expiracao:8}") long horasExpiracao) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwtEncoder = jwtEncoder;
        this.horasExpiracao = horasExpiracao;
    }

    public LoginResponse login(LoginRequest req) {
        Usuario u = usuarios.findByLogin(req.login().trim())
                .orElseThrow(() -> ApiException.naoAutenticado("Login ou senha inválidos"));
        if (!encoder.matches(req.senha(), u.getSenhaHash())) {
            throw ApiException.naoAutenticado("Login ou senha inválidos");
        }
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("sistema-matriculas")
                .issuedAt(agora)
                .expiresAt(agora.plus(horasExpiracao, ChronoUnit.HOURS))
                .subject(u.getId())
                .claim("perfil", u.getPerfil().name())
                .build();
        String token = jwtEncoder
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
        return new LoginResponse(token, u.getId(), u.getNome(), u.getPerfil());
    }

    public UsuarioResponse me(String id) {
        return usuarios.findById(id).map(UsuarioResponse::de)
                .orElseThrow(() -> ApiException.naoAutenticado("Usuário não encontrado"));
    }
}
