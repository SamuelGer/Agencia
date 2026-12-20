package org.example.agencia.service;

import org.example.agencia.DTO.DashboardResponseDTO;
import org.example.agencia.model.StatusCliente;
import org.example.agencia.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

@Service
public class DashboardService {
    private final ClienteRepository clienteRepository;
    @Autowired
    public DashboardService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Cacheable("faturamento")
    public DashboardResponseDTO calcularFaturamento(LocalDate hoje){
        BigDecimal semana = clienteRepository.somarFaturamento(StatusCliente.FECHADO, hoje.with(DayOfWeek.MONDAY), hoje);
        BigDecimal mes = clienteRepository.somarFaturamento(StatusCliente.FECHADO, hoje.withDayOfMonth(1), hoje);
        BigDecimal ano = clienteRepository.somarFaturamento(StatusCliente.FECHADO, hoje.withDayOfYear(1), hoje);

        return new DashboardResponseDTO(semana, mes, ano);
    }
}
