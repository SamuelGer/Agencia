package org.example.agencia.controller;

import jakarta.validation.Valid;
import org.example.agencia.DTO.ClienteRequestDTO;
import org.example.agencia.DTO.ClienteResponseDTO;
import org.example.agencia.DTO.FechamentoRequestDTO;
import org.example.agencia.model.StatusCliente;
import org.example.agencia.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/v1/clientes")
public class ClienteController {
    private final ClienteService clienteService;
    @Autowired
    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PostMapping
    public ResponseEntity<ClienteResponseDTO> criar(Authentication authentication,  @Valid @RequestBody ClienteRequestDTO clienteRequestDTO){
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.criar(clienteRequestDTO, Long.parseLong(authentication.getName())));
    }

    @GetMapping
    public ResponseEntity<List<ClienteResponseDTO>> listar(@RequestParam(required = false) StatusCliente status){
        return ResponseEntity.ok(clienteService.listar(status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> buscarId(@PathVariable Long id){
        return ResponseEntity.ok(clienteService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> atualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequestDTO clienteRequestDTO){
        return ResponseEntity.ok(clienteService.atualizar(id, clienteRequestDTO));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ClienteResponseDTO> alterarStatus(@PathVariable Long id, @RequestParam StatusCliente status){
        return ResponseEntity.ok(clienteService.alterarStatus(id, status));
    }

    @PatchMapping("/{id}/fechamento")
    public ResponseEntity<ClienteResponseDTO> fechamento(@PathVariable Long id, @RequestBody FechamentoRequestDTO fechamentoRequestDTO){
        return ResponseEntity.ok(clienteService.registrarFechamento(id, fechamentoRequestDTO.getValor()));
    }
    @PatchMapping("/{id}/valor")
    public ResponseEntity<ClienteResponseDTO> valor(@PathVariable Long id, @RequestBody FechamentoRequestDTO fechamentoRequestDTO){
        return ResponseEntity.ok(clienteService.alterarValorNegocio(id, fechamentoRequestDTO.getValor()));

    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id){
        clienteService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
