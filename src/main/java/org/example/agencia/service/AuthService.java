package org.example.agencia.service;

import org.example.agencia.DTO.LoginDTO;
import org.example.agencia.DTO.TokenResponseDTO;
import org.example.agencia.config.JwtUtil;
import org.example.agencia.exceptions.InvalidCredentialsException;
import org.example.agencia.model.RefreshToken;
import org.example.agencia.model.User;
import org.example.agencia.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtConfig;
    private final RefreshTokenService refreshTokenService;
    @Autowired
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtConfig, RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtConfig = jwtConfig;
        this.refreshTokenService = refreshTokenService;
    }

    public TokenResponseDTO login(LoginDTO login){
        Optional<User> user = userRepository.findByUsernameOrEmail(login.getIdentifier());
        if(user.isPresent() && passwordEncoder.matches(login.getPassword(), user.get().getPassword())){
            return emitirTokens(user.get());
        } else{
            throw new InvalidCredentialsException("Usuário ou senha incorretos.");
        }
    }

    @Transactional
    public TokenResponseDTO refresh(String token){
        RefreshToken refresh = refreshTokenService.validar(token);
        User user = refresh.getUser();
        refreshTokenService.revogar(token);
        return emitirTokens(user);
    }

    public TokenResponseDTO emitirTokens(User user){
        String acessToken = jwtConfig.generateToken(user.getId(), user.getRole());
        String refreshToken = refreshTokenService.createRefresh(user).getToken();
        return new TokenResponseDTO(acessToken, refreshToken);
    }

    public void logout(String token){
        refreshTokenService.revogar(token);
    }
}
