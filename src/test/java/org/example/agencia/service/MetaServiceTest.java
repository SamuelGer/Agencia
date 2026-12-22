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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MetaServiceTest {

    private static final int OBJETIVO = 5;

    // Datas relativas a hoje: o service usa LocalDate.now(), então datas fixas venceriam com o tempo.
    private final LocalDate hoje = LocalDate.now();
    private final LocalDate ontem = hoje.minusDays(1);
    private final LocalDate inicio = hoje.minusDays(30);

    @Mock
    private MetaRepository metaRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @InjectMocks
    private MetaService metaService;

    @Test
    void metaBatidaContinuaConcluidaDepoisDoPrazo(){
        MetaResponseDTO resultado = listarMeta(ontem, 5);
        assertThat(resultado.getStatusMeta()).isEqualTo(StatusMeta.CONCLUIDA);
        assertThat(resultado.getFechados()).isEqualTo(5);
    }

    @Test
    void metaBatidaAntesDoPrazoFicaConcluida(){
        assertThat(listarMeta(hoje.plusDays(10), 6).getStatusMeta()).isEqualTo(StatusMeta.CONCLUIDA);
    }

    @Test
    void metaNaoBatidaDepoisDoPrazoFicaVencida(){
        assertThat(listarMeta(ontem, 4).getStatusMeta()).isEqualTo(StatusMeta.VENCIDA);
    }

    @Test
    void metaNaoBatidaNoUltimoDiaAindaFicaAtiva(){
        assertThat(listarMeta(hoje, 4).getStatusMeta()).isEqualTo(StatusMeta.ATIVA);
    }

    @Test
    void criarComFimAntesDoInicioLancaExcecao(){
        MetaRequestDTO dto = metaRequest(hoje, ontem);
        assertThrows(DataInvalidaException.class, () -> metaService.criar(dto));
        verify(metaRepository, never()).save(any());
    }

    @Test
    void criarMetaDeUmDiaSalvaOsDadosRecebidos(){
        MetaRequestDTO dto = metaRequest(hoje, hoje);
        when(dto.getObjetivo()).thenReturn(OBJETIVO);
        when(metaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        MetaResponseDTO resultado = metaService.criar(dto);
        assertThat(resultado.getObjetivo()).isEqualTo(OBJETIVO);
        assertThat(resultado.getDataInicio()).isEqualTo(hoje);
        assertThat(resultado.getDataFim()).isEqualTo(hoje);
        assertThat(resultado.getStatusMeta()).isEqualTo(StatusMeta.ATIVA);
        verify(metaRepository).save(any());
    }

    @Test
    void deletarMetaInexistenteLancaExcecao(){
        when(metaRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(MetaNotFoundException.class, () -> metaService.deletar(1L));
        verify(metaRepository, never()).deleteById(any());
    }

    // A contagem só responde para FECHADO e para o período exato da meta: se o service pedir outra coisa, o teste falha.
    private MetaResponseDTO listarMeta(LocalDate fim, long fechados){
        when(metaRepository.findAll()).thenReturn(List.of(new Meta(OBJETIVO, inicio, fim)));
        when(clienteRepository.countByStatusClienteAndDataFechamentoBetween(StatusCliente.FECHADO, inicio, fim))
                .thenReturn(fechados);
        return metaService.listar().getFirst();
    }

    // O DTO só tem getters, então o teste usa um mock para simular o JSON recebido.
    private MetaRequestDTO metaRequest(LocalDate dataInicio, LocalDate dataFim){
        MetaRequestDTO dto = mock(MetaRequestDTO.class);
        when(dto.getDataInicio()).thenReturn(dataInicio);
        when(dto.getDataFim()).thenReturn(dataFim);
        return dto;
    }
}
