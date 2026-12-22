package org.example.agencia.controller;

import jakarta.validation.Valid;
import org.example.agencia.DTO.MetaRequestDTO;
import org.example.agencia.DTO.MetaResponseDTO;
import org.example.agencia.service.MetaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/metas")
public class MetaController {
    private final MetaService metaService;

    @Autowired
    public MetaController(MetaService metaService) {
        this.metaService = metaService;
    }

    @PostMapping
    public ResponseEntity<MetaResponseDTO> criar(@Valid @RequestBody MetaRequestDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(metaService.criar(dto));
    }

    @GetMapping
    public ResponseEntity<List<MetaResponseDTO>> listar(){
        return ResponseEntity.ok(metaService.listar());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id){
        metaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
