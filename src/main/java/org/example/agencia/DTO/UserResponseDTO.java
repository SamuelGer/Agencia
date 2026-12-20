package org.example.agencia.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.agencia.model.Roles;

@Getter
@AllArgsConstructor
public class UserResponseDTO {
    private Long id;
    private String username;
    private Roles role;
    private long totalClientes;
    private long totalFechados;


}
