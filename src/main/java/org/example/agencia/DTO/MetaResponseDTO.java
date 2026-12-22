package org.example.agencia.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.agencia.model.StatusMeta;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class MetaResponseDTO {
    private Long id;
    private Integer objetivo;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private long fechados;
    private StatusMeta statusMeta;

}
