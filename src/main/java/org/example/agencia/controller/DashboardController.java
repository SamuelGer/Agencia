package org.example.agencia.controller;

import org.example.agencia.DTO.DashboardResponseDTO;
import org.example.agencia.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/v1/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;
    @Autowired
    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }
    @GetMapping
    public ResponseEntity<DashboardResponseDTO> dashboard(){
        return ResponseEntity.ok(dashboardService.calcularFaturamento(LocalDate.now()));
    }
}
