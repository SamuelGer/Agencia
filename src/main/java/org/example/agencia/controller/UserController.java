package org.example.agencia.controller;

import jakarta.validation.Valid;
import org.example.agencia.DTO.TokenResponseDTO;
import org.example.agencia.DTO.UpdateUserDTO;
import org.example.agencia.DTO.UserResponseDTO;
import org.example.agencia.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/usuarios")
public class UserController {
    private final UserService userService;
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> listar(){
        return ResponseEntity.ok(userService.listarUsers());
    }

    @PatchMapping("/me")
    public ResponseEntity<TokenResponseDTO> patchUpdateUser(Authentication authentication, @Valid @RequestBody UpdateUserDTO updateUserDTO){
        return ResponseEntity.ok(userService.alter(Long.parseLong(authentication.getName()), updateUserDTO));
    }

}
