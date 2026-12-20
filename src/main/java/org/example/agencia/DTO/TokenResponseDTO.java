package org.example.agencia.DTO;

import lombok.Getter;

public class TokenResponseDTO {
    @Getter
    private String accessToken;
    @Getter
    private String refreshToken;

    public TokenResponseDTO(String accessToken, String refreshToken) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }
}
