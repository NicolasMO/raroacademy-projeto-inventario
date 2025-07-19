package br.com.raroacademy.projetofinal.parametro;

import br.com.raroacademy.projetofinal.dto.parametro.ParametroDTO;
import br.com.raroacademy.projetofinal.dto.parametro.TempoEnvioRegiaoDTO;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;
import br.com.raroacademy.projetofinal.model.parametro.Parametro;
import br.com.raroacademy.projetofinal.model.parametro.TempoEnvioPorRegiao;
import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.parametro.ParametroRepositorio;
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
    private ParametroRepositorio parametroRepositorio;

    @Mock
    private TipoEquipamentoRepository tipoEquipamentoRepository;

    @InjectMocks
    private ParametroService parametroService;

    @Test
    void deveCriarParametroComSucesso() {
        TempoEnvioRegiaoDTO tempoDTO = new TempoEnvioRegiaoDTO("Sul", 5);
        ParametroDTO dto = new ParametroDTO(10, 20, 1.5, List.of(tempoDTO), 1L);

        TipoEquipamento tipoEquipamento = new TipoEquipamento();
        tipoEquipamento.setId(1L);

        when(tipoEquipamentoRepository.findById(1L)).thenReturn(Optional.of(tipoEquipamento));
        when(parametroRepositorio.save(any(Parametro.class))).thenAnswer(inv -> inv.getArgument(0));

        parametroService.criar(dto);

        verify(parametroRepositorio).save(any(Parametro.class));
    }

    @Test
    void deveLancarExcecaoAoCriarParametroComTipoEquipamentoInexistente() {
        ParametroDTO dto = new ParametroDTO(10, 20, 1.5, List.of(new TempoEnvioRegiaoDTO("Norte", 3)), 99L);

        when(tipoEquipamentoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> parametroService.criar(dto));
    }

    @Test
    void deveListarParametros() {
        when(parametroRepositorio.findAll()).thenReturn(List.of(new Parametro(), new Parametro()));
        List<Parametro> parametros = parametroService.listar();
        assertEquals(2, parametros.size());
        verify(parametroRepositorio).findAll();
    }

    @Test
    void deveAtualizarTempoEnvioPorRegiaoExistente() {
        Parametro parametro = new Parametro();
        TempoEnvioPorRegiao tempo = new TempoEnvioPorRegiao();
        tempo.setRegiao("Sul");
        tempo.setTempoEnvioDias(4);
        tempo.setParametro(parametro);
        parametro.setTemposEnvio(List.of(tempo));

        when(parametroRepositorio.findByTipoEquipamentoId(1L)).thenReturn(Optional.of(parametro));
        when(parametroRepositorio.save(any())).thenReturn(parametro);

        parametroService.atualizarTempoEnvioPorRegiao(1L, "Sul", 6);

        assertEquals(5, tempo.getTempoEnvioDias());
    }

    @Test
    void deveAdicionarNovaRegiaoAoAtualizarTempoEnvio() {
        Parametro parametro = new Parametro();
        parametro.setTemposEnvio(new java.util.ArrayList<>());

        when(parametroRepositorio.findByTipoEquipamentoId(1L)).thenReturn(Optional.of(parametro));
        when(parametroRepositorio.save(any())).thenReturn(parametro);

        parametroService.atualizarTempoEnvioPorRegiao(1L, "Centro-Oeste", 7);

        assertEquals(1, parametro.getTemposEnvio().size());
        assertEquals("Centro-Oeste", parametro.getTemposEnvio().get(0).getRegiao());
    }

    @Test
    void deveAtualizarTempoConsumoEstoque() {
        Parametro parametro = new Parametro();
        parametro.setTempoMedioConsumoEstoqueDias(4);

        when(parametroRepositorio.findByTipoEquipamentoId(1L)).thenReturn(Optional.of(parametro));

        parametroService.atualizarTempoConsumoEstoque(1L, 6);

        assertEquals(5, parametro.getTempoMedioConsumoEstoqueDias());
    }

    @Test
    void deveCriarNovoParametroSeNaoExistirParaAtualizarTempoConsumo() {
        TipoEquipamento tipo = new TipoEquipamento();
        tipo.setId(1L);

        when(parametroRepositorio.findByTipoEquipamentoId(1L)).thenReturn(Optional.empty());
        when(tipoEquipamentoRepository.findById(1L)).thenReturn(Optional.of(tipo));
        when(parametroRepositorio.save(any())).thenAnswer(inv -> inv.getArgument(0));

        parametroService.atualizarTempoConsumoEstoque(1L, 5);

        verify(parametroRepositorio, atLeastOnce()).save(any(Parametro.class));
    }
}
