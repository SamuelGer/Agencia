package org.example.agencia.service;

import org.example.agencia.DTO.MetaRequestDTO;
import org.example.agencia.DTO.MetaResponseDTO;
import org.example.agencia.exceptions.DataInvalidaException;
import org.example.agencia.exceptions.MetaNotFoundException;
import org.example.agencia.model.Meta;
import org.example.agencia.model.StatusCliente;
import org.example.agencia.model.StatusMeta;
import org.example.agencia.repository.ClienteRepository;
import org.example.agencia.repository.MetaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class MetaService {
    private final MetaRepository metaRepository;
    private final ClienteRepository clienteRepository;
    @Autowired
    public MetaService(MetaRepository metaRepository, ClienteRepository clienteRepository) {
        this.metaRepository = metaRepository;
        this.clienteRepository = clienteRepository;
    }

    public MetaResponseDTO criar(MetaRequestDTO dto){
        if(dto.getDataFim().isBefore(dto.getDataInicio())){
            throw new DataInvalidaException("A data de fim não pode ser antes da data de início.");
        }
        Meta meta = new Meta(dto.getObjetivo(), dto.getDataInicio(), dto.getDataFim());
        Meta save = metaRepository.save(meta);
        return toResponseDTO(save);
    }

    public List<MetaResponseDTO> listar(){
        List<Meta> meta = metaRepository.findAll();
        return meta.stream().map(this::toResponseDTO).toList();
    }

    public void deletar(Long id){
        metaRepository.findById(id)
                .orElseThrow(() -> new MetaNotFoundException("Meta não encontrada"));
        metaRepository.deleteById(id);
    }

    private MetaResponseDTO toResponseDTO(Meta meta){
        long contagem = clienteRepository.countByStatusClienteAndDataFechamentoBetween(StatusCliente.FECHADO,
                meta.getDataInicio(), meta.getDataFim());

        return new MetaResponseDTO(meta.getId(),
                meta.getObjetivo(),
                meta.getDataInicio(),
                meta.getDataFim(),
                contagem,
                calcularStatus(contagem, meta, LocalDate.now())
        );
    }

    private StatusMeta calcularStatus(long fechados, Meta meta, LocalDate hoje){
        if(fechados >= meta.getObjetivo()){
            return StatusMeta.CONCLUIDA;
        }
        if(hoje.isAfter(meta.getDataFim())){
            return StatusMeta.VENCIDA;
        }
        return StatusMeta.ATIVA;
    }
}
