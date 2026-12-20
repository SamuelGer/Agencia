package org.example.agencia.service;

import org.example.agencia.exceptions.InvalidCredentialsException;
import org.example.agencia.model.RefreshToken;
import org.example.agencia.model.User;
import org.example.agencia.repository.RefreshTokenRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @InjectMocks
    private RefreshTokenService refreshTokenService;

    private final User user = new User("samuel", "senha", "samuel@email.com");

    @Test
    void validarTokenInexistenteLancaExcecao(){
        when(refreshTokenRepository.findByToken("inexistente")).thenReturn(Optional.empty());
        assertThrows(InvalidCredentialsException.class, () -> refreshTokenService.validar("inexistente"));
    }

    @Test
    void validarTokenVencidoLancaExcecao(){
        RefreshToken vencido = new RefreshToken("abc", user, Instant.now().minus(Duration.ofMinutes(1)));
        when(refreshTokenRepository.findByToken("abc")).thenReturn(Optional.of(vencido));
        assertThrows(InvalidCredentialsException.class, () -> refreshTokenService.validar("abc"));
    }

    @Test
    void validarTokenValidoDevolveOToken(){
        RefreshToken valido = new RefreshToken("abc", user, Instant.now().plus(Duration.ofDays(1)));
        when(refreshTokenRepository.findByToken("abc")).thenReturn(Optional.of(valido));
        assertThat(refreshTokenService.validar("abc")).isSameAs(valido);
    }

    @Test
    void createRefreshSalvaTokenDoUsuarioValidoPorSeteDias(){
        when(refreshTokenRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        Instant antes = Instant.now();

        RefreshToken criado = refreshTokenService.createRefresh(user);

        assertThat(criado.getUser()).isSameAs(user);
        assertThat(criado.getToken()).isNotBlank();
        assertThat(criado.getExpiryDate()).isBetween(antes.plus(Duration.ofDays(7)), Instant.now().plus(Duration.ofDays(7)));
        verify(refreshTokenRepository).save(criado);
    }

    @Test
    void createRefreshGeraTokensDiferentesACadaChamada(){
        when(refreshTokenRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        String primeiro = refreshTokenService.createRefresh(user).getToken();
        String segundo = refreshTokenService.createRefresh(user).getToken();
        assertThat(primeiro).isNotEqualTo(segundo);
    }
}
