package org.example.agencia.DTO;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.agencia.model.SiteAtual;

@AllArgsConstructor
@Getter
public class ClienteRequestDTO {
    @NotBlank
    private String nomeDoNegocio;
    private String nicho;
    private String cidade;
    private String bairro;
    @Email(message = "Email Inválido. ")
    private String email;
    private String telefoneOuWhatsapp;
    @DecimalMin("0.0")
    @DecimalMax("5.0")
    private Double nota;
    @PositiveOrZero
    private Integer quantidadeAvaliacoes;
    private SiteAtual statusSiteAtual;
    private String instagram;
    @Size(max= 1000)
    private String linkGoogleMaps;
}
