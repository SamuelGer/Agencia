package org.example.agencia.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "cliente")
public class Cliente {
    @Setter(AccessLevel.NONE)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(nullable = false)
    @Setter(AccessLevel.NONE)
    private User responsavel;
    @Column(nullable = false)
    private String nomeDoNegocio;
    private String nicho;
    private String cidade;
    private String bairro;
    private String email;
    private String telefoneOuWhatsapp;
    private Double nota;
    private Integer quantidadeAvaliacoes;
    @Enumerated(EnumType.STRING)
    private SiteAtual statusSiteAtual;
    private String instagram;
    @Column(length = 1000)
    private String linkGoogleMaps;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private StatusCliente statusCliente = StatusCliente.NOVO;
    @Column(precision = 12, scale = 2)
    private BigDecimal valorOrcamento;
    private LocalDate dataAbordagem;
    private LocalDate dataFechamento;

    public Cliente() {
    }

    public Cliente(String nomeDoNegocio, User responsavel, String nicho, String cidade, String bairro, String email, String telefoneOuWhatsapp, Double nota, Integer quantidadeAvaliacoes, SiteAtual statusSiteAtual, String instagram, String linkGoogleMaps) {
        this.nomeDoNegocio = nomeDoNegocio;
        this.responsavel = responsavel;
        this.nicho = nicho;
        this.cidade = cidade;
        this.bairro = bairro;
        this.email = email;
        this.telefoneOuWhatsapp = telefoneOuWhatsapp;
        this.nota = nota;
        this.quantidadeAvaliacoes = quantidadeAvaliacoes;
        this.statusSiteAtual = statusSiteAtual;
        this.instagram = instagram;
        this.linkGoogleMaps = linkGoogleMaps;
    }
}


