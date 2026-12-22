package org.example.agencia.service;

import org.example.agencia.DTO.DashboardResponseDTO;
import org.example.agencia.model.StatusCliente;
import org.example.agencia.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private ClienteRepository clienteRepository;
    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void calcularFaturamentoUsaOInicioCertoDeCadaPeriodo(){
        // Domingo: a semana ainda é a que começou na segunda, dia 14.
        LocalDate domingo = LocalDate.of(2026, 12, 20);
        when(clienteRepository.somarFaturamento(StatusCliente.FECHADO, LocalDate.of(2026, 12, 14), domingo))
                .thenReturn(BigDecimal.valueOf(100));
        when(clienteRepository.somarFaturamento(StatusCliente.FECHADO, LocalDate.of(2026, 12, 1), domingo))
                .thenReturn(BigDecimal.valueOf(200));
        when(clienteRepository.somarFaturamento(StatusCliente.FECHADO, LocalDate.of(2026, 1, 1), domingo))
                .thenReturn(BigDecimal.valueOf(300));

        DashboardResponseDTO resultado = dashboardService.calcularFaturamento(domingo);

        assertThat(resultado.getFaturamentoSemana()).isEqualByComparingTo("100");
        assertThat(resultado.getFaturamentoMes()).isEqualByComparingTo("200");
        assertThat(resultado.getFaturamentoAno()).isEqualByComparingTo("300");
    }
}
