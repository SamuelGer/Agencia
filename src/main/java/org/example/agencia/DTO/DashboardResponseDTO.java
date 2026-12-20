package org.example.agencia.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class DashboardResponseDTO {
    private BigDecimal faturamentoSemana;
    private BigDecimal faturamentoMes;
    private BigDecimal faturamentoAno;
}
