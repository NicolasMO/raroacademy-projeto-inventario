package br.com.raroacademy.projetofinal.service.alocacao;

import br.com.raroacademy.projetofinal.TestMocks;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoConfirmacaoColaboradorDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.*;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.model.alocacao.EquipamentoAlocado;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.repository.alocacao.EquipamentoAlocadoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.service.alocacao.auxiliar.AuxiliarEquipamentoAlocadoService;
import br.com.raroacademy.projetofinal.service.equipamento.auxiliar.AuxiliarEquipamentoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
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
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class AlocacaoEquipamentoTests {


    @Mock
    private AuxiliarEquipamentoAlocadoService auxiliarEquipamentoAlocadoService;

    @Mock
    private EquipamentoAlocadoRepository equipamentoAlocadoRepository;

    @Mock
    private AuxiliarEquipamentoService auxiliarEquipamentoService;

    @Mock
    private EquipamentoRepository equipamentoRepository;

    @InjectMocks
    private EquipamentoAlocadoService equipamentoAlocadoService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    void deveListarAlocacaoEquipamentoPaginado() {
        Pageable pageable = PageRequest.of(0,10);

        EquipamentoAlocadoRespostaDTO respostaDTO = TestMocks.novaRespostaAlocado();
        Page<EquipamentoAlocadoRespostaDTO> pagina = new PageImpl<>(List.of(respostaDTO), pageable, 1);

        when(auxiliarEquipamentoAlocadoService.listarTodos(pageable))
                .thenReturn(pagina);

        Page<EquipamentoAlocadoRespostaDTO> listagem = equipamentoAlocadoService.listarTodos(pageable);

        assertNotNull(listagem);
        assertEquals(1, listagem.getContent().size());
        assertEquals("SG001", listagem.getContent().get(0).numeroSerie());
        assertEquals(STATUS_EQUIPAMENTO.ALOCADO, listagem.getContent().get(0).status());

        verify(auxiliarEquipamentoAlocadoService).listarTodos(pageable);
    }

    @Test
    void deveGerarRelatorioDeEquipamentosAlocadosComDevolucaoPrevistaPorPeriodo() {
        LocalDate inicio = LocalDate.of(2025, Month.JULY, 15);
        LocalDate fim = LocalDate.of(2025, Month.AUGUST, 15);
        Pageable pageable = PageRequest.of(0,10);

        EquipamentoAlocadoRelatorioDTO relatorioDTO = TestMocks.novoRelatrioAlocado();

        when(auxiliarEquipamentoAlocadoService.gerarRelatorio(inicio, fim, pageable))
                .thenReturn(relatorioDTO);

        EquipamentoAlocadoRelatorioDTO relatorio = equipamentoAlocadoService.gerarRelatorioDeEquipamentosAlocados(inicio, fim, pageable);

        assertNotNull(relatorio);
        assertEquals(1, relatorio.totalElementos());
        assertEquals(1, relatorio.totalPrevisto());
        assertEquals("SG001", relatorio.detalhes().get(0).numeroSerie());
    }

    @Test
    void deveBuscarEquipamentosPorColaborador() {
        LocalDate inicio = LocalDate.of(2025, Month.JULY, 15);
        LocalDate fim = LocalDate.of(2025, Month.AUGUST, 15);
        Pageable pageable = PageRequest.of(0,10);

        Colaborador colaborador = TestMocks.novoColaborador();
        EquipamentoAlocado equipamentoAlocado = TestMocks.novoEquipamentoAlocado();
        Page<EquipamentoAlocado> paginaAlocado = new PageImpl<>(List.of(equipamentoAlocado), pageable, 1);

        EquipamentoAlocadoResumoProjection resumo = TestMocks.novoAlocadoResumo();

        when(auxiliarEquipamentoAlocadoService.buscarEquipamentosAlocadosPorColaborador(colaborador.getId(), inicio, fim, pageable))
                .thenReturn(paginaAlocado);

        when(auxiliarEquipamentoAlocadoService.buscarResumoPorColaborador(colaborador.getId(), inicio, fim))
                .thenReturn(resumo);

        EquipamentoAlocadoRelatorioDTO relatorio = equipamentoAlocadoService.buscarEquipamentosPorColaborador(colaborador.getId(), inicio, fim, pageable);

        assertNotNull(relatorio);
        assertEquals(1, relatorio.totalElementos());
        assertEquals(1, relatorio.totalPrevisto());
        assertEquals("SG001", relatorio.detalhes().get(0).numeroSerie());
    }

    @Test
    void deveConfirmarAlocacaoPorColaborador() {
        EquipamentoAlocado equipamentoAlocado = TestMocks.novoEquipamentoAlocado();
        AlocacaoConfirmacaoColaboradorDTO confirmacaoColaboradorDTO = TestMocks.novaConfirmacaoAlocadoColaborador();

        when(equipamentoAlocadoRepository.findById(1L))
                .thenReturn(Optional.of(equipamentoAlocado));

        when(equipamentoAlocadoRepository.save(equipamentoAlocado))
                .thenReturn(equipamentoAlocado);

        EquipamentoAlocadoRespostaDTO respostaDTO = equipamentoAlocadoService.confirmarAlocacaoPorColaborador(1L, confirmacaoColaboradorDTO);

        assertNotNull(respostaDTO);
        assertEquals("SG001", respostaDTO.numeroSerie());
    }

    @Test
    void deveRegistrarDevolucao() {
        EquipamentoAlocado equipamentoAlocado = TestMocks.novoEquipamentoAlocado();
        EquipamentoDevolucaoDTO devolucaoDTO = TestMocks.novaDevolucao();

        when(equipamentoAlocadoRepository.findById(1L))
                .thenReturn(Optional.of(equipamentoAlocado));

        when(equipamentoAlocadoRepository.save(equipamentoAlocado))
                .thenReturn(equipamentoAlocado);

        EquipamentoAlocadoRespostaDTO respostaDTO = equipamentoAlocadoService.registrarDevolucao(1L, devolucaoDTO);

        assertNotNull(respostaDTO);
        assertEquals("Teste", respostaDTO.observacao());
    }

    // Verificar novamente
    @Test
    void deveConfirmarRecebimentoEquipamento() {
//        Equipamento equipamento = TestMocks.novoEquipamento();
//        EquipamentoAlocado equipamentoAlocado = TestMocks.novoEquipamentoAlocado();
//        EquipamentoAlocadoRecebimentoDTO recebimentoDTO = TestMocks.novoRecebimento();
//
//        equipamento.setNumeroSerie(recebimentoDTO.numeroSerie());
//        equipamentoAlocado.getEquipamento().setNumeroSerie(recebimentoDTO.numeroSerie());
//
//        when(auxiliarEquipamentoService.buscarEquipamentoPorNumSerie(recebimentoDTO.numeroSerie()))
//                .thenReturn(equipamento);
//
//        when(equipamentoAlocadoRepository.findById(1L))
//                .thenReturn(Optional.of(equipamentoAlocado));
//
//        when(auxiliarEquipamentoService.salvarEquipamento(equipamento))
//                .thenReturn(equipamento);
//
//        when(equipamentoAlocadoRepository.save(equipamentoAlocado))
//                .thenReturn(equipamentoAlocado);
//
//        equipamentoAlocadoService.confirmarRecebimentoEquipamento(recebimentoDTO);
//
//        verify(auxiliarEquipamentoService).buscarEquipamentoPorNumSerie(recebimentoDTO.numeroSerie());
//        verify(auxiliarEquipamentoService).salvarEquipamento(equipamento);
//        verify(equipamentoAlocadoRepository).findById(1L);
//        verify(equipamentoAlocadoRepository).save(equipamentoAlocado);
    }
}
