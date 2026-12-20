package org.example.agencia.service;

import org.example.agencia.DTO.ClienteRequestDTO;
import org.example.agencia.DTO.ClienteResponseDTO;
import org.example.agencia.exceptions.ClientNotFoundException;
import org.example.agencia.exceptions.StatusInvalidException;
import org.example.agencia.exceptions.UsuarioNaoEncontradoException;
import org.example.agencia.exceptions.ValorInvalidoException;
import org.example.agencia.model.Cliente;
import org.example.agencia.model.StatusCliente;
import org.example.agencia.model.User;
import org.example.agencia.repository.ClienteRepository;
import org.example.agencia.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ClienteService {
    private final ClienteRepository clienteRepository;
    private final UserRepository userRepository;
    @Autowired
    public ClienteService(ClienteRepository clienteRepository, UserRepository userRepository) {
        this.clienteRepository = clienteRepository;
        this.userRepository = userRepository;
    }

    public ClienteResponseDTO criar(ClienteRequestDTO dto, Long usuarioId){
        User user = userRepository.findById(usuarioId).orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado."));
        Cliente cliente = new Cliente(dto.getNomeDoNegocio(), user, dto.getNicho(), dto.getCidade(),
                dto.getBairro(), dto.getEmail(), dto.getTelefoneOuWhatsapp(),
                dto.getNota(), dto.getQuantidadeAvaliacoes(), dto.getStatusSiteAtual(),
                dto.getInstagram(), dto.getLinkGoogleMaps());
        Cliente save = clienteRepository.save(cliente);
        return toResponseDTO(save);
    }

    public List<ClienteResponseDTO> listar(StatusCliente status) {
        List<Cliente> clientes;
        if (status == null) {
            clientes = clienteRepository.findAll();
        } else {
            clientes = clienteRepository.findByStatusCliente(status);
        }
        return clientes.stream().map(this::toResponseDTO).toList();
    }

    public ClienteResponseDTO atualizar(Long id, ClienteRequestDTO dto){
        Cliente cliente = buscarEntidade(id);
        cliente.setNomeDoNegocio(dto.getNomeDoNegocio());
        cliente.setNicho(dto.getNicho());
        cliente.setBairro(dto.getBairro());
        cliente.setCidade(dto.getCidade());
        cliente.setEmail(dto.getEmail());
        cliente.setTelefoneOuWhatsapp(dto.getTelefoneOuWhatsapp());
        cliente.setNota(dto.getNota());
        cliente.setQuantidadeAvaliacoes(dto.getQuantidadeAvaliacoes());
        cliente.setStatusSiteAtual(dto.getStatusSiteAtual());
        cliente.setInstagram(dto.getInstagram());
        cliente.setLinkGoogleMaps(dto.getLinkGoogleMaps());
        Cliente save = clienteRepository.save(cliente);
        return toResponseDTO(save);
    }

    @CacheEvict(value = "faturamento", allEntries = true)
    public void deletar(Long id){
        Cliente cliente = buscarEntidade(id);
        clienteRepository.delete(cliente);
    }

    @CacheEvict(value = "faturamento", allEntries = true)
    public ClienteResponseDTO alterarStatus(Long id, StatusCliente novoStatus){
        Cliente cliente = buscarEntidade(id);
        if (novoStatus == StatusCliente.FECHADO) {
            throw new StatusInvalidException("Para fechar um cliente, use o registro de fechamento informando o valor do orçamento.");
        }
        if(novoStatus == StatusCliente.ABORDADO){
            cliente.setDataAbordagem(LocalDate.now());
        }
        if(cliente.getStatusCliente() == StatusCliente.FECHADO) {
            cliente.setValorOrcamento(null);
            cliente.setDataFechamento(null);
        }

        cliente.setStatusCliente(novoStatus);
        Cliente save = clienteRepository.save(cliente);
        return toResponseDTO(save);
    }

    @CacheEvict(value = "faturamento", allEntries = true)
    public ClienteResponseDTO registrarFechamento(Long id, BigDecimal valor){
        Cliente cliente = buscarEntidade(id);
        if(cliente.getStatusCliente() == StatusCliente.FECHADO){
            throw new StatusInvalidException("O cliente já está fechado. Para mudar o valor, use a alteração de valor.");
        }
        validarValor(valor);
        cliente.setValorOrcamento(valor);
        cliente.setStatusCliente(StatusCliente.FECHADO);
        cliente.setDataFechamento(LocalDate.now());

        Cliente save = clienteRepository.save(cliente);
        return toResponseDTO(save);
    }

    @CacheEvict(value = "faturamento", allEntries = true)
    public ClienteResponseDTO alterarValorNegocio(Long id, BigDecimal valorNovo){
        Cliente cliente = buscarEntidade(id);
        if (cliente.getStatusCliente() != StatusCliente.FECHADO){
            throw new StatusInvalidException("Só é possível alterar o valor se o STATUS for: FECHADO");
        }
        validarValor(valorNovo);
        cliente.setValorOrcamento(valorNovo);
        Cliente save = clienteRepository.save(cliente);
        return toResponseDTO(save);
    }

    public ClienteResponseDTO buscarPorId(Long id){
        return toResponseDTO(buscarEntidade(id));
    }

    private Cliente buscarEntidade(Long id){
        return clienteRepository.findById(id).
                orElseThrow(() -> new ClientNotFoundException("Cliente não encontrado"));
    }

    private ClienteResponseDTO toResponseDTO(Cliente c){
        return new ClienteResponseDTO(c.getId(), c.getResponsavel().getId(), c.getResponsavel().getUsername(),
                c.getNomeDoNegocio(), c.getNicho(), c.getCidade(),
                c.getBairro(), c.getEmail(), c.getTelefoneOuWhatsapp(),
                c.getNota(), c.getQuantidadeAvaliacoes(), c.getStatusSiteAtual(),
                c.getInstagram(), c.getLinkGoogleMaps(),
                c.getStatusCliente(), c.getValorOrcamento(),
                c.getDataAbordagem(), c.getDataFechamento());
    }

    private void validarValor(BigDecimal valor){
        if(valor == null || valor.compareTo(BigDecimal.ZERO) <= 0){
            throw new ValorInvalidoException("O Valor DEVE ser maior do que zero.");
        }
    }
}
