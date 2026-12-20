package org.example.agencia.controller;

import jakarta.validation.Valid;
import org.example.agencia.DTO.RegisterDTO;
import org.example.agencia.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/admin")
public class AdminController {
    private final UserService userService;
    @Autowired
    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> postRegister(@Valid @RequestBody RegisterDTO registerDTO){
        userService.register(registerDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body("Cadastro efetuado com sucesso! ");
    }

}
