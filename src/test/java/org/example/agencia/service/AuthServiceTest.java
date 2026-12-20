package org.example.agencia.service;

import org.example.agencia.DTO.LoginDTO;
import org.example.agencia.DTO.TokenResponseDTO;
import org.example.agencia.config.JwtUtil;
import org.example.agencia.exceptions.InvalidCredentialsException;
import org.example.agencia.model.RefreshToken;
import org.example.agencia.model.Roles;
import org.example.agencia.model.User;
import org.example.agencia.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private RefreshTokenService refreshTokenService;
    @InjectMocks
    private AuthService authService;

    private final User user = new User("samuel", "hash-da-senha", "samuel@email.com");

    @Test
    void loginComSenhaErradaLancaExcecao(){
        LoginDTO login = login("samuel", "errada");
        when(userRepository.findByUsernameOrEmail("samuel")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("errada", "hash-da-senha")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(login));
        verify(refreshTokenService, never()).createRefresh(any());
    }

    @Test
    void loginComUsuarioInexistenteLancaExcecao(){
        LoginDTO login = login("ninguem", "qualquer");
        when(userRepository.findByUsernameOrEmail("ninguem")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> authService.login(login));
        verify(refreshTokenService, never()).createRefresh(any());
    }

    @Test
    void loginComSenhaCertaDevolveOsDoisTokens(){
        LoginDTO login = login("samuel", "certa");
        when(userRepository.findByUsernameOrEmail("samuel")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("certa", "hash-da-senha")).thenReturn(true);
        when(jwtUtil.generateToken(user.getId(), Roles.USER)).thenReturn("access");
        when(refreshTokenService.createRefresh(user)).thenReturn(refreshToken("refresh"));

        TokenResponseDTO tokens = authService.login(login);

        assertThat(tokens.getAccessToken()).isEqualTo("access");
        assertThat(tokens.getRefreshToken()).isEqualTo("refresh");
    }

    @Test
    void refreshRevogaOTokenAntigoAntesDeCriarONovo(){
        when(refreshTokenService.validar("antigo")).thenReturn(refreshToken("antigo"));
        when(jwtUtil.generateToken(user.getId(), Roles.USER)).thenReturn("access-novo");
        when(refreshTokenService.createRefresh(user)).thenReturn(refreshToken("novo"));

        TokenResponseDTO tokens = authService.refresh("antigo");

        assertThat(tokens.getAccessToken()).isEqualTo("access-novo");
        assertThat(tokens.getRefreshToken()).isEqualTo("novo");
        InOrder ordem = inOrder(refreshTokenService);
        ordem.verify(refreshTokenService).revogar("antigo");
        ordem.verify(refreshTokenService).createRefresh(user);
    }

    @Test
    void refreshComTokenInvalidoNaoEmiteTokens(){
        when(refreshTokenService.validar("invalido")).thenThrow(new InvalidCredentialsException("Sessão inválida."));

        assertThrows(InvalidCredentialsException.class, () -> authService.refresh("invalido"));
        verify(refreshTokenService, never()).revogar(any());
        verify(refreshTokenService, never()).createRefresh(any());
    }

    @Test
    void logoutRevogaOToken(){
        authService.logout("abc");
        verify(refreshTokenService).revogar("abc");
    }

    // Os DTOs só têm getters, então o teste usa um mock para simular o JSON recebido.
    private LoginDTO login(String identifier, String password){
        LoginDTO dto = mock(LoginDTO.class);
        when(dto.getIdentifier()).thenReturn(identifier);
        lenient().when(dto.getPassword()).thenReturn(password);
        return dto;
    }

    private RefreshToken refreshToken(String token){
        return new RefreshToken(token, user, Instant.now().plus(Duration.ofDays(7)));
    }
}
