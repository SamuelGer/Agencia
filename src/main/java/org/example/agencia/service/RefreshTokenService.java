package org.example.agencia.service;

import org.example.agencia.exceptions.InvalidCredentialsException;
import org.example.agencia.model.RefreshToken;
import org.example.agencia.model.User;
import org.example.agencia.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private static final Duration REFRESH_TOKEN_VALIDITY = Duration.ofDays(7);
    @Autowired
    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public RefreshToken createRefresh(User user) {
        String texto = UUID.randomUUID().toString();
        RefreshToken refreshToken = new RefreshToken(texto, user, Instant.now().plus(REFRESH_TOKEN_VALIDITY));
        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken validar(String token){
        RefreshToken refresh = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new InvalidCredentialsException("Sessão inválida. Faça login novamente."));

        if(refresh.getExpiryDate().isBefore(Instant.now())){
            throw new InvalidCredentialsException("Sessão inválida. Faça login novamente.");
        }
        return refresh;
    }

    public void revogar(String token){
        refreshTokenRepository.deleteByToken(token);
    }

    public void revogarTodos(User user){
        refreshTokenRepository.deleteByUser(user);
    }
}
