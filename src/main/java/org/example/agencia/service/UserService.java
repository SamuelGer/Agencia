package org.example.agencia.service;


import org.example.agencia.DTO.RegisterDTO;
import org.example.agencia.DTO.TokenResponseDTO;
import org.example.agencia.DTO.UpdateUserDTO;
import org.example.agencia.DTO.UserResponseDTO;
import org.example.agencia.exceptions.InvalidCredentialsException;
import org.example.agencia.exceptions.SenhasNaoCoincidemException;
import org.example.agencia.exceptions.UsuarioNaoEncontradoException;
import org.example.agencia.model.StatusCliente;
import org.example.agencia.model.User;
import org.example.agencia.repository.ClienteRepository;
import org.example.agencia.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    private final ClienteRepository clienteRepository;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthService authService, RefreshTokenService refreshTokenService, ClienteRepository clienteRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authService = authService;
        this.refreshTokenService = refreshTokenService;
        this.clienteRepository = clienteRepository;
    }

    public void register(RegisterDTO register) {
        if (!register.getPassword().equals(register.getConfirmPassword())) {
            throw new SenhasNaoCoincidemException("As senhas não condizem.");
        }
        String encryptPassword = passwordEncoder.encode(register.getPassword());
        User user = new User(register.getUsername(), encryptPassword, register.getEmail());
        userRepository.save(user);
    }

    @Transactional
    public TokenResponseDTO alter(Long id, UpdateUserDTO updateUserDTO){
        User user = userRepository.findById(id).orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado."));
        if(updateUserDTO.getUsername() != null){
            user.setUsername(updateUserDTO.getUsername());
        }
        if(updateUserDTO.getEmail() != null){
            user.setEmail(updateUserDTO.getEmail());
        }
        if (updateUserDTO.getNewPassword() != null) {
            if (updateUserDTO.getCurrentPassword() == null ) {
                throw new InvalidCredentialsException("Senha atual faltando. ");
            }
            if(!passwordEncoder.matches(updateUserDTO.getCurrentPassword(), user.getPassword())){
                throw new InvalidCredentialsException("Senha incorreta. ");
            }
            if (!updateUserDTO.getNewPassword().equals(updateUserDTO.getConfirmPassword())) {
                throw new SenhasNaoCoincidemException("As senhas não condizem.");
            }
            String encryptPassword = passwordEncoder.encode(updateUserDTO.getNewPassword());
            refreshTokenService.revogarTodos(user);
            user.setPassword(encryptPassword);
        }
        userRepository.save(user);
        return authService.emitirTokens(user);
    }

    public List<UserResponseDTO> listarUsers(){
        List<User> users = userRepository.findAll();
        return users.stream().map(this::toUserDTO).toList();
    }

    private UserResponseDTO toUserDTO(User user){
        long totalClientes = clienteRepository.countByResponsavel(user);
        long totalFechados = clienteRepository.countByResponsavelAndStatusCliente(user, StatusCliente.FECHADO);
        return new UserResponseDTO(user.getId(), user.getUsername(), user.getRole(), totalClientes, totalFechados);
    }
}
