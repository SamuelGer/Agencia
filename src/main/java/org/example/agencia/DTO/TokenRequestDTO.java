package org.example.agencia.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

public class TokenRequestDTO {
    @Getter
    @NotBlank
    private String refreshToken;
}
