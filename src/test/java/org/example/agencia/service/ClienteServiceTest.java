package org.example.agencia.service;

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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
 class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private ClienteService clienteService;

    @Test
    void registrarFechamentoSemValorLancaExcecao(){
        Cliente cliente = new Cliente();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        assertThrows(ValorInvalidoException.class, () -> clienteService.registrarFechamento(1L, null));
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void registrarFechamentoComValorZeroLancaExcecao(){
        Cliente cliente = new Cliente();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        assertThrows(ValorInvalidoException.class, () -> clienteService.registrarFechamento(1L, BigDecimal.ZERO));
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void registrarFechamentoClienteJaFechadoLancaExcecao(){
        Cliente cliente = new Cliente();
        cliente.setStatusCliente(StatusCliente.FECHADO);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        assertThrows(StatusInvalidException.class, () -> clienteService.registrarFechamento(1L, BigDecimal.valueOf(10)));
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void alterarValorClienteNaoFechadoLancaExcecao(){
        Cliente cliente = new Cliente();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        assertThrows(StatusInvalidException.class, () -> clienteService.alterarValorNegocio(1L, BigDecimal.valueOf(10)));
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void registrarFechamentoComValorValidoFechaCliente(){
        Cliente cliente = novoCliente();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        ClienteResponseDTO resultado = clienteService.registrarFechamento(1L, new BigDecimal("1500.00"));
        assertThat(resultado.getStatusCliente()).isEqualTo(StatusCliente.FECHADO);
        assertThat(resultado.getValorOrcamento()).isEqualByComparingTo("1500.00");
        assertThat(resultado.getDataFechamento()).isEqualTo(LocalDate.now());
        verify(clienteRepository).save(cliente);
    }

    @Test
    void alterarStatusSaindoDeFechadoResetaValorEData(){
        Cliente cliente = novoCliente();
        cliente.setStatusCliente(StatusCliente.FECHADO);
        cliente.setValorOrcamento(new BigDecimal("1500.00"));
        cliente.setDataFechamento(LocalDate.now());
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        ClienteResponseDTO resultado = clienteService.alterarStatus(1L, StatusCliente.REUNIAO);
        assertThat(resultado.getStatusCliente()).isEqualTo(StatusCliente.REUNIAO);
        assertThat(resultado.getValorOrcamento()).isNull();
        assertThat(resultado.getDataFechamento()).isNull();
        verify(clienteRepository).save(cliente);
    }

    @Test
    void alterarStatusParaFechadoLancaExcecao(){
        Cliente cliente = new Cliente();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        assertThrows(StatusInvalidException.class, () -> clienteService.alterarStatus(1L, StatusCliente.FECHADO));
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void alterarStatusParaAbordadoRegistraDataDaAbordagem(){
        Cliente cliente = novoCliente();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        ClienteResponseDTO resultado = clienteService.alterarStatus(1L, StatusCliente.ABORDADO);
        assertThat(resultado.getStatusCliente()).isEqualTo(StatusCliente.ABORDADO);
        assertThat(resultado.getDataAbordagem()).isEqualTo(LocalDate.now());
        verify(clienteRepository).save(cliente);
    }

    @Test
    void alterarValorClienteFechadoAtualizaValor(){
        // Data fixa no passado: se o método trocasse a data por "hoje", o teste pegaria.
        LocalDate dataFechamento = LocalDate.of(2026, 12, 1);
        Cliente cliente = novoCliente();
        cliente.setStatusCliente(StatusCliente.FECHADO);
        cliente.setValorOrcamento(new BigDecimal("1500.00"));
        cliente.setDataFechamento(dataFechamento);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        ClienteResponseDTO resultado = clienteService.alterarValorNegocio(1L, new BigDecimal("2000.00"));
        assertThat(resultado.getValorOrcamento()).isEqualByComparingTo("2000.00");
        assertThat(resultado.getDataFechamento()).isEqualTo(dataFechamento);
        verify(clienteRepository).save(cliente);
    }

    @Test
    void alterarValorClienteFechadoComValorInvalidoLancaExcecao(){
        Cliente cliente = novoCliente();
        cliente.setStatusCliente(StatusCliente.FECHADO);
        cliente.setValorOrcamento(new BigDecimal("1500.00"));
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        assertThrows(ValorInvalidoException.class, () -> clienteService.alterarValorNegocio(1L, new BigDecimal("-5")));
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void buscarClienteInexistenteLancaExcecao(){
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ClientNotFoundException.class, () -> clienteService.buscarPorId(99L));
    }

    @Test
    void criarComUsuarioInexistenteLancaExcecao(){
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(UsuarioNaoEncontradoException.class, () -> clienteService.criar(null, 99L));
        verify(clienteRepository, never()).save(any());
    }

    private Cliente novoCliente(){
        User responsavel = new User("samuel", "senha", "samuel@email.com");
        return new Cliente("Teste", responsavel,
                null,null, null, null,
                null, null, null,
                null, null, null);
    }
}
