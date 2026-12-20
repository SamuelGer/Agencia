package org.example.agencia.service;

import org.example.agencia.DTO.RegisterDTO;
import org.example.agencia.DTO.TokenResponseDTO;
import org.example.agencia.DTO.UpdateUserDTO;
import org.example.agencia.DTO.UserResponseDTO;
import org.example.agencia.exceptions.InvalidCredentialsException;
import org.example.agencia.exceptions.SenhasNaoCoincidemException;
import org.example.agencia.exceptions.UsuarioNaoEncontradoException;
import org.example.agencia.model.Roles;
import org.example.agencia.model.StatusCliente;
import org.example.agencia.model.User;
import org.example.agencia.repository.ClienteRepository;
import org.example.agencia.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthService authService;
    @Mock
    private RefreshTokenService refreshTokenService;
    @Mock
    private ClienteRepository clienteRepository;
    @InjectMocks
    private UserService userService;

    private final User user = new User("samuel", "hash-da-senha", "samuel@email.com");

    // ---------- register ----------

    @Test
    void registerComSenhasDiferentesLancaExcecao(){
        RegisterDTO dto = mock(RegisterDTO.class);
        when(dto.getPassword()).thenReturn("senha123");
        when(dto.getConfirmPassword()).thenReturn("outra123");

        assertThrows(SenhasNaoCoincidemException.class, () -> userService.register(dto));
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerSalvaUsuarioComSenhaCriptografadaERoleUser(){
        RegisterDTO dto = mock(RegisterDTO.class);
        when(dto.getUsername()).thenReturn("icaro");
        when(dto.getPassword()).thenReturn("senha123");
        when(dto.getConfirmPassword()).thenReturn("senha123");
        when(dto.getEmail()).thenReturn("icaro@email.com");
        when(passwordEncoder.encode("senha123")).thenReturn("hash");

        userService.register(dto);

        ArgumentCaptor<User> salvo = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(salvo.capture());
        assertThat(salvo.getValue().getUsername()).isEqualTo("icaro");
        assertThat(salvo.getValue().getPassword()).isEqualTo("hash");
        assertThat(salvo.getValue().getRole()).isEqualTo(Roles.USER);
    }

    // ---------- alter ----------

    @Test
    void alterUsuarioInexistenteLancaExcecao(){
        UpdateUserDTO dto = mock(UpdateUserDTO.class);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UsuarioNaoEncontradoException.class, () -> userService.alter(99L, dto));
    }

    @Test
    void alterNovaSenhaSemSenhaAtualLancaExcecao(){
        UpdateUserDTO dto = mock(UpdateUserDTO.class);
        when(dto.getNewPassword()).thenReturn("nova123");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(InvalidCredentialsException.class, () -> userService.alter(1L, dto));
        verificarQueNadaMudou();
    }

    @Test
    void alterComSenhaAtualIncorretaLancaExcecao(){
        UpdateUserDTO dto = mock(UpdateUserDTO.class);
        when(dto.getNewPassword()).thenReturn("nova123");
        when(dto.getCurrentPassword()).thenReturn("errada");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("errada", "hash-da-senha")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> userService.alter(1L, dto));
        verificarQueNadaMudou();
    }

    @Test
    void alterComConfirmacaoDiferenteLancaExcecao(){
        UpdateUserDTO dto = mock(UpdateUserDTO.class);
        when(dto.getNewPassword()).thenReturn("nova123");
        when(dto.getCurrentPassword()).thenReturn("atual");
        when(dto.getConfirmPassword()).thenReturn("outra123");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("atual", "hash-da-senha")).thenReturn(true);

        assertThrows(SenhasNaoCoincidemException.class, () -> userService.alter(1L, dto));
        verificarQueNadaMudou();
    }

    @Test
    void alterTrocandoSenhaDerrubaOutrasSessoesEEmiteTokensNovos(){
        UpdateUserDTO dto = mock(UpdateUserDTO.class);
        when(dto.getNewPassword()).thenReturn("nova123");
        when(dto.getCurrentPassword()).thenReturn("atual");
        when(dto.getConfirmPassword()).thenReturn("nova123");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("atual", "hash-da-senha")).thenReturn(true);
        when(passwordEncoder.encode("nova123")).thenReturn("hash-novo");
        TokenResponseDTO tokensNovos = new TokenResponseDTO("access", "refresh");
        when(authService.emitirTokens(user)).thenReturn(tokensNovos);

        TokenResponseDTO resultado = userService.alter(1L, dto);

        assertThat(user.getPassword()).isEqualTo("hash-novo");
        assertThat(resultado).isSameAs(tokensNovos);
        verify(refreshTokenService).revogarTodos(user);
        verify(userRepository).save(user);
    }

    @Test
    void alterSoEmailNaoDerrubaAsSessoes(){
        UpdateUserDTO dto = mock(UpdateUserDTO.class);
        when(dto.getEmail()).thenReturn("novo@email.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.alter(1L, dto);

        assertThat(user.getEmail()).isEqualTo("novo@email.com");
        assertThat(user.getPassword()).isEqualTo("hash-da-senha");
        verify(refreshTokenService, never()).revogarTodos(any());
        verify(userRepository).save(user);
        verify(authService).emitirTokens(user);
    }

    // ---------- listarUsers ----------

    @Test
    void listarUsersTrazAsContagensDeCadaUsuario(){
        when(userRepository.findAll()).thenReturn(List.of(user));
        when(clienteRepository.countByResponsavel(user)).thenReturn(12L);
        when(clienteRepository.countByResponsavelAndStatusCliente(user, StatusCliente.FECHADO)).thenReturn(3L);

        List<UserResponseDTO> lista = userService.listarUsers();

        assertThat(lista).hasSize(1);
        assertThat(lista.getFirst().getUsername()).isEqualTo("samuel");
        assertThat(lista.getFirst().getTotalClientes()).isEqualTo(12);
        assertThat(lista.getFirst().getTotalFechados()).isEqualTo(3);
    }

    // Toda falha no alter tem que barrar antes de mexer em tokens ou gravar o usuário.
    private void verificarQueNadaMudou(){
        assertThat(user.getPassword()).isEqualTo("hash-da-senha");
        verify(refreshTokenService, never()).revogarTodos(any());
        verify(userRepository, never()).save(any());
        verify(authService, never()).emitirTokens(any());
    }
}
