package org.example.agencia.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.agencia.model.SiteAtual;
import org.example.agencia.model.StatusCliente;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class ClienteResponseDTO {
    private Long id;
    private Long responsavelId;
    private String nomeResponsavel;
    private String nomeDoNegocio;
    private String nicho;
    private String cidade;
    private String bairro;
    private String email;
    private String telefoneOuWhatsapp;
    private Double nota;
    private Integer quantidadeAvaliacoes;
    private SiteAtual statusSiteAtual;
    private String instagram;
    private String linkGoogleMaps;
    private StatusCliente statusCliente;
    private BigDecimal valorOrcamento;
    private LocalDate dataAbordagem;
    private LocalDate dataFechamento;
}
