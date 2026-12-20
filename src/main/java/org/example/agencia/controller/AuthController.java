package org.example.agencia.controller;

import jakarta.validation.Valid;
import org.example.agencia.DTO.LoginDTO;
import org.example.agencia.DTO.TokenRequestDTO;
import org.example.agencia.DTO.TokenResponseDTO;
import org.example.agencia.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
public class AuthController {
    private final AuthService authService;
    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> postLogin(@Valid @RequestBody LoginDTO loginDTO){
        return ResponseEntity.ok(authService.login(loginDTO));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponseDTO> refreshToken(@Valid @RequestBody TokenRequestDTO tokenRequestDTO){
        return ResponseEntity.ok(authService.refresh(tokenRequestDTO.getRefreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody TokenRequestDTO tokenRequestDTO){
        authService.logout(tokenRequestDTO.getRefreshToken());
        return ResponseEntity.noContent().build();
    }
}
