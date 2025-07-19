package br.com.raroacademy.projetofinal.service.alocacao.auxiliar;

import br.com.raroacademy.projetofinal.TestMocks;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRecebimentoDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRelatorioDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoResumoProjection;
import br.com.raroacademy.projetofinal.model.alocacao.EquipamentoAlocado;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.repository.alocacao.EquipamentoAlocadoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.service.equipamento.auxiliar.AuxiliarEquipamentoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuxiliarEquipamentoAlocadoServiceTest {

    @Mock
    private EquipamentoRepository equipamentoRepository;

    @Mock
    private EquipamentoAlocadoRepository equipamentoAlocadoRepository;

    @Mock
    private AuxiliarEquipamentoService auxiliarEquipamentoService;

    @InjectMocks
    private AuxiliarEquipamentoAlocadoService auxiliarEquipamentoAlocadoService;

    @Test
    void deveConfirmarRecebimento() {
        Equipamento equipamento = TestMocks.novoEquipamento();
        EquipamentoAlocado alocado = TestMocks.novoEquipamentoAlocado();
        EquipamentoAlocadoRecebimentoDTO recebimentoDTO = TestMocks.novoRecebimento();

        when(auxiliarEquipamentoService.buscarEquipamentoPorNumSerie(recebimentoDTO.numeroSerie()))
                .thenReturn(equipamento);

        when(equipamentoAlocadoRepository.findById(1L))
                .thenReturn(Optional.of(alocado));

        auxiliarEquipamentoAlocadoService.confirmarRecebimento(recebimentoDTO);

        verify(auxiliarEquipamentoService, times(1)).buscarEquipamentoPorNumSerie(recebimentoDTO.numeroSerie());
        verify(auxiliarEquipamentoService, times(1)).salvarEquipamento(equipamento);
        verify(equipamentoAlocadoRepository, times(1)).save(alocado);
    }

    @Test
    void deveListarTodos() {
        Pageable pageable = PageRequest.of(0, 10);
        EquipamentoAlocado alocado = TestMocks.novoEquipamentoAlocado();
        Page<EquipamentoAlocado> paginacao = new PageImpl<>(List.of(alocado), pageable, 1);

        when(equipamentoAlocadoRepository.findAll(pageable))
                .thenReturn(paginacao);

        Page<EquipamentoAlocadoRespostaDTO> respostaDTOS = auxiliarEquipamentoAlocadoService.listarTodos(pageable);

        assertNotNull(respostaDTOS);
        assertEquals(1, respostaDTOS.getContent().size());
        assertEquals("SG001", respostaDTOS.getContent().get(0).numeroSerie());
    }

    @Test
    void deveBuscarPorDataDevolucaoPrevistaEntre() {
        LocalDate inicio = LocalDate.of(2025, Month.JULY, 15);
        LocalDate fim = LocalDate.of(2025, Month.AUGUST, 15);
        Pageable pageable = PageRequest.of(0, 10);
        EquipamentoAlocado alocado = TestMocks.novoEquipamentoAlocado();
        Page<EquipamentoAlocado> paginacao = new PageImpl<>(List.of(alocado), pageable, 1);

        when(equipamentoAlocadoRepository.findByDataDevolucaoPrevistaBetween(inicio, fim, pageable))
                .thenReturn(paginacao);

        Page<EquipamentoAlocadoRespostaDTO> respostaDTOS = auxiliarEquipamentoAlocadoService.buscarPorDataDevolucaoPrevistaEntre(inicio, fim, pageable);

        assertNotNull(respostaDTOS);
        assertEquals(1, respostaDTOS.getContent().size());
        assertEquals("SG001", respostaDTOS.getContent().get(0).numeroSerie());
    }

    @Test
    void gerarRelatorio() {
        LocalDate inicio = LocalDate.of(2025, Month.JULY, 15);
        LocalDate fim = LocalDate.of(2025, Month.AUGUST, 15);
        Pageable pageable = PageRequest.of(0, 10);
        EquipamentoAlocadoResumoProjection resumoProjection = TestMocks.novoAlocadoResumo();
        EquipamentoAlocado alocado = TestMocks.novoEquipamentoAlocado();
        Page<EquipamentoAlocado> paginacao = new PageImpl<>(List.of(alocado), pageable, 1);

        when(equipamentoAlocadoRepository.buscarResumoGeral(inicio, fim))
                .thenReturn(resumoProjection);

        when(equipamentoAlocadoRepository.findByDataDevolucaoPrevistaBetween(inicio, fim, pageable))
                .thenReturn(paginacao);

        EquipamentoAlocadoRelatorioDTO relatorioDTO = auxiliarEquipamentoAlocadoService.gerarRelatorio(inicio, fim, pageable);

        assertNotNull(relatorioDTO);
        assertEquals(1, relatorioDTO.totalElementos());
        assertEquals(1, relatorioDTO.totalPrevisto());
    }

//    @Test
//    void buscarEquipamentosAlocadosPorColaborador() {
//        LocalDate inicio = LocalDate.of(2025, Month.JULY, 15);
//        LocalDate fim = LocalDate.of(2025, Month.AUGUST, 15);
//        Pageable pageable = PageRequest.of(0, 10);
//        EquipamentoAlocadoResumoProjection resumoProjection = TestMocks.novoAlocadoResumo();
//        EquipamentoAlocado alocado = TestMocks.novoEquipamentoAlocado();
//        Page<EquipamentoAlocado> paginacao = new PageImpl<>(List.of(alocado), pageable, 1);
//
//        when(equipamentoAlocadoRepository.findByColaboradorIdAndDataDevolucaoPrevistaBetween(1L, inicio, fim, pageable))
//                .thenReturn(paginacao);
//    }

    @Test
    void buscarResumoPorColaborador() {
        LocalDate inicio = LocalDate.of(2025, Month.JULY, 15);
        LocalDate fim = LocalDate.of(2025, Month.AUGUST, 15);
        EquipamentoAlocadoResumoProjection resumoProjection = TestMocks.novoAlocadoResumo();

        when(equipamentoAlocadoRepository.buscarResumoPorColaborador(1L,inicio, fim))
                .thenReturn(resumoProjection);

        EquipamentoAlocadoResumoProjection resumo = auxiliarEquipamentoAlocadoService.buscarResumoPorColaborador(1L, inicio, fim);

        assertNotNull(resumo);
        assertEquals(1, resumo.getTotalPrevisto());
    }
}