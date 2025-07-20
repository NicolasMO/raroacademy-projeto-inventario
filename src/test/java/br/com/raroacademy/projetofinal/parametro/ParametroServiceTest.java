package br.com.raroacademy.projetofinal.parametro;

import br.com.raroacademy.projetofinal.dto.parametro.ParametroDTO;
import br.com.raroacademy.projetofinal.dto.parametro.TempoEnvioRegiaoDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;
import br.com.raroacademy.projetofinal.model.parametro.Parametro;
import br.com.raroacademy.projetofinal.model.parametro.TempoEnvioPorRegiao;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.parametro.ParametroRepository;
import br.com.raroacademy.projetofinal.service.parametro.ParametroService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParametroServiceTest {

    @Mock
    private ParametroRepository parametroRepository;

    @Mock
    private TipoEquipamentoRepository tipoEquipamentoRepository;

    @Mock
    private EquipamentoRepository equipamentoRepository;

    @InjectMocks
    private ParametroService parametroService;

    @Test
    void deveCriarParametroComSucesso() {
        TempoEnvioRegiaoDTO tempoDTO = new TempoEnvioRegiaoDTO("Sul", 5);
        ParametroDTO dto = new ParametroDTO(10, 20, 1.5, List.of(tempoDTO), 1L);

        TipoEquipamento tipoEquipamento = new TipoEquipamento();
        tipoEquipamento.setId(1L);

        when(tipoEquipamentoRepository.findById(1L)).thenReturn(Optional.of(tipoEquipamento));
        when(parametroRepository.save(any(Parametro.class))).thenAnswer(inv -> inv.getArgument(0));

        parametroService.criar(dto);

        verify(parametroRepository).save(any(Parametro.class));
    }

    @Test
    void deveLancarExcecaoAoCriarParametroComTipoEquipamentoInexistente() {
        ParametroDTO dto = new ParametroDTO(10, 20, 1.5, List.of(new TempoEnvioRegiaoDTO("Norte", 3)), 99L);

        when(tipoEquipamentoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> parametroService.criar(dto));
    }

    @Test
    void deveListarParametros() {
        when(parametroRepository.findAll()).thenReturn(List.of(new Parametro(), new Parametro()));
        List<Parametro> parametros = parametroService.listar();
        assertEquals(2, parametros.size());
        verify(parametroRepository).findAll();
    }

    @Test
    void deveAtualizarTempoEnvioPorRegiaoExistente() {
        Parametro parametro = new Parametro();
        TempoEnvioPorRegiao tempo = new TempoEnvioPorRegiao();
        tempo.setRegiao("Sul");
        tempo.setTempoEnvioDias(4);
        tempo.setParametro(parametro);
        parametro.setTemposEnvio(List.of(tempo));

        when(parametroRepository.findByTipoEquipamentoId(1L)).thenReturn(Optional.of(parametro));
        when(parametroRepository.save(any())).thenReturn(parametro);

        parametroService.atualizarTempoEnvioPorRegiao(1L, "Sul", 6);

        assertEquals(5, tempo.getTempoEnvioDias());
    }

    @Test
    void deveAdicionarNovaRegiaoAoAtualizarTempoEnvio() {
        Parametro parametro = new Parametro();
        parametro.setTemposEnvio(new java.util.ArrayList<>());

        when(parametroRepository.findByTipoEquipamentoId(1L)).thenReturn(Optional.of(parametro));
        when(parametroRepository.save(any())).thenReturn(parametro);

        parametroService.atualizarTempoEnvioPorRegiao(1L, "Centro-Oeste", 7);

        assertEquals(1, parametro.getTemposEnvio().size());
        assertEquals("Centro-Oeste", parametro.getTemposEnvio().get(0).getRegiao());
    }

    @Test
    void deveAtualizarTempoConsumoEstoque() {
        Parametro parametro = new Parametro();
        parametro.setTempoMedioConsumoEstoqueDias(4);

        when(parametroRepository.findByTipoEquipamentoId(1L)).thenReturn(Optional.of(parametro));

        parametroService.atualizarTempoConsumoEstoque(1L, 6);

        assertEquals(5, parametro.getTempoMedioConsumoEstoqueDias());
    }

    @Test
    void deveCriarNovoParametroSeNaoExistirParaAtualizarTempoConsumo() {
        TipoEquipamento tipo = new TipoEquipamento();
        tipo.setId(1L);

        when(parametroRepository.findByTipoEquipamentoId(1L)).thenReturn(Optional.empty());
        when(tipoEquipamentoRepository.findById(1L)).thenReturn(Optional.of(tipo));
        when(parametroRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        parametroService.atualizarTempoConsumoEstoque(1L, 5);

        verify(parametroRepository, atLeastOnce()).save(any(Parametro.class));
    }

    @Test
    void deveAtualizarTaxaMediaDeDefeituosos() {
        Long tipoEquipamentoId = 1L;

        when(equipamentoRepository.countByTipoEquipamentoId(tipoEquipamentoId)).thenReturn(10L);
        when(equipamentoRepository.countByTipoEquipamentoIdAndStatus(tipoEquipamentoId, STATUS_EQUIPAMENTO.DANIFICADO)).thenReturn(3L);

        Parametro parametroExistente = new Parametro();
        parametroExistente.setTaxaMediaDefeituososPercentual(0.0);

        when(parametroRepository.findByTipoEquipamentoId(tipoEquipamentoId)).thenReturn(Optional.of(parametroExistente));
        when(parametroRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        parametroService.atualizarTaxaMediaDefeituosos(tipoEquipamentoId);

        verify(parametroRepository).save(parametroExistente);
        assertEquals(30.00, parametroExistente.getTaxaMediaDefeituososPercentual());
    }

    @Test
    void deveLancarExcecaoAoCriarNovoParametroComTipoInexistente() {
        Long tipoEquipamentoId = 999L;

        when(tipoEquipamentoRepository.findById(tipoEquipamentoId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            parametroService.atualizarTaxaMediaDefeituosos(tipoEquipamentoId);
        });

        assertTrue(exception.getMessage().contains("Tipo de equipamento não encontrado"));
    }

    @Test
    void deveManterTemposExistentesAoAdicionarNovaRegiao() {
        TempoEnvioPorRegiao tempoExistente = new TempoEnvioPorRegiao();
        tempoExistente.setRegiao("Norte");
        tempoExistente.setTempoEnvioDias(2);

        Parametro parametro = new Parametro();
        parametro.setTemposEnvio(new java.util.ArrayList<>(List.of(tempoExistente)));

        when(parametroRepository.findByTipoEquipamentoId(1L)).thenReturn(Optional.of(parametro));
        when(parametroRepository.save(any())).thenReturn(parametro);

        parametroService.atualizarTempoEnvioPorRegiao(1L, "Sul", 5);

        assertEquals(2, parametro.getTemposEnvio().size());
        assertTrue(parametro.getTemposEnvio().stream().anyMatch(t -> t.getRegiao().equals("Norte")));
        assertTrue(parametro.getTemposEnvio().stream().anyMatch(t -> t.getRegiao().equals("Sul")));
    }

    @Test
    void deveLancarExcecaoSeTipoEquipamentoNaoExisteAoAtualizarConsumo() {
        when(parametroRepository.findByTipoEquipamentoId(123L)).thenReturn(Optional.empty());
        when(tipoEquipamentoRepository.findById(123L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                parametroService.atualizarTempoConsumoEstoque(123L, 10)
        );

        assertTrue(ex.getMessage().contains("Tipo de equipamento não encontrado"));
    }

    @Test
    void naoDeveLancarExcecaoSeTotalEquipamentosForZeroNaTaxaDeDefeitos() {
        Long tipoId = 1L;

        when(equipamentoRepository.countByTipoEquipamentoId(tipoId)).thenReturn(0L);
        when(parametroRepository.findByTipoEquipamentoId(tipoId)).thenReturn(Optional.of(new Parametro()));

        assertDoesNotThrow(() -> parametroService.atualizarTaxaMediaDefeituosos(tipoId));
    }

    @Test
    void deveAtualizarTempoIgnorandoCaseDaRegiao() {
        Parametro parametro = new Parametro();
        TempoEnvioPorRegiao tempo = new TempoEnvioPorRegiao();
        tempo.setRegiao("Sul");
        tempo.setTempoEnvioDias(3);
        tempo.setParametro(parametro);
        parametro.setTemposEnvio(List.of(tempo));

        when(parametroRepository.findByTipoEquipamentoId(1L)).thenReturn(Optional.of(parametro));
        when(parametroRepository.save(any())).thenReturn(parametro);

        parametroService.atualizarTempoEnvioPorRegiao(1L, "sul", 5);

        assertEquals(4, tempo.getTempoEnvioDias());
    }
}
