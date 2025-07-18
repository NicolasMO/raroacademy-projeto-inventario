package br.com.raroacademy.projetofinal;

import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoAtualizarDatasDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.EquipamentoAtualizarDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.exception.equipamento.NumeroSerieDuplicadoException;
import br.com.raroacademy.projetofinal.model.alocacao.Alocacao;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.colaborador.EnderecoColaborador;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.repository.alocacao.AlocacaoEquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.alocacao.AlocacaoRepository;
import br.com.raroacademy.projetofinal.repository.colaborador.ColaboradorRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EspecificacaoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;
import br.com.raroacademy.projetofinal.service.alocacao.AlocacaoService;
import br.com.raroacademy.projetofinal.service.colaborador.ColaboradorService;
import br.com.raroacademy.projetofinal.service.equipamento.EquipamentoService;
import br.com.raroacademy.projetofinal.service.equipamento.EspecificacaoService;
import br.com.raroacademy.projetofinal.service.equipamento.TipoEquipamentoService;
import br.com.raroacademy.projetofinal.service.parametro.ParametroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class AlocacaoTests {

    @Mock
    private EquipamentoService equipamentoService;

    @Mock
    private EquipamentoRepository equipamentoRepository;

    @InjectMocks
    private TipoEquipamentoService tipoEquipamentoService;

    @Mock
    private TipoEquipamentoRepository tipoEquipamentoRepository;

    @InjectMocks
    private EspecificacaoService especificacaoService;

    @Mock
    private EspecificacaoRepository especificacaoRepository;

    @InjectMocks
    private AlocacaoService alocacaoService;

    @Mock
    private AlocacaoRepository alocacaoRepository;

    @Mock
    private AlocacaoEquipamentoRepository alocacaoEquipamentoRepository;

    @Mock
    private ParametroService parametroService;

    @InjectMocks
    private ColaboradorService colaboradorService;

    @Mock
    private ColaboradorRepository colaboradorRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    void deveCadastrarAlocacaoComSucesso() {
        Colaborador colaborador = TestMocks.novoColaborador();
        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();
        colaborador.setEndereco(enderecoColaborador);
        enderecoColaborador.setColaborador(colaborador);

        Equipamento equipamento = TestMocks.novoEquipamento();
        equipamento.setTipoEquipamento(TestMocks.novoTipoEquipamento());
        equipamento.setEspecificacoes(Set.of(TestMocks.novaEspecificacao()));

        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao();

        when(colaboradorRepository.findById(dto.colaboradorId()))
                .thenReturn(Optional.of(colaborador));

        when(equipamentoRepository.findById(dto.numeroSerie()))
                .thenReturn(Optional.of(equipamento));

        alocacaoService.cadastrar(dto);

        verify(alocacaoRepository, times(1)).save(any());
        verify(alocacaoEquipamentoRepository, times(1)).save(any());
        verify(equipamentoService, times(1)).atualizar(anyString(), any(EquipamentoAtualizarDTO.class), any(STATUS_EQUIPAMENTO.class));
    }

    @Test
    void naoDevePermitirAlocarMesmoEquipamento() {
        Colaborador colaborador = TestMocks.novoColaborador();
        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();
        colaborador.setEndereco(enderecoColaborador);
        enderecoColaborador.setColaborador(colaborador);

        Equipamento equipamento = TestMocks.novoEquipamento();
        equipamento.setTipoEquipamento(TestMocks.novoTipoEquipamento());
        equipamento.setEspecificacoes(Set.of(TestMocks.novaEspecificacao()));

        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao();

        when(colaboradorRepository.findById(dto.colaboradorId()))
                .thenReturn(Optional.of(colaborador));

        when(equipamentoRepository.findById(dto.numeroSerie()))
                .thenReturn(Optional.of(equipamento));

        alocacaoService.cadastrar(dto);
        equipamento.setStatus(STATUS_EQUIPAMENTO.ENVIADO);

        verify(alocacaoRepository, times(1)).save(any());
        verify(alocacaoEquipamentoRepository, times(1)).save(any());
        verify(equipamentoService, times(1)).atualizar(anyString(), any(EquipamentoAtualizarDTO.class), any(STATUS_EQUIPAMENTO.class));

        Exception numeroSerieDuplicado = assertThrows(NumeroSerieDuplicadoException.class, () -> {
            alocacaoService.cadastrar(dto);
        });

        assertEquals("Equipamento já enviado", numeroSerieDuplicado.getMessage());
    }

    @Test
    void naoDevePermitirAlocarSemColaboradorId() {
        Colaborador colaborador = TestMocks.novoColaborador();
        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();
        colaborador.setEndereco(enderecoColaborador);
        enderecoColaborador.setColaborador(colaborador);

        Equipamento equipamento = TestMocks.novoEquipamento();
        equipamento.setTipoEquipamento(TestMocks.novoTipoEquipamento());
        equipamento.setEspecificacoes(Set.of(TestMocks.novaEspecificacao()));

        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacaoSemColaborador();

        when(equipamentoRepository.findById(dto.numeroSerie()))
                .thenReturn(Optional.of(equipamento));

        Exception colaboradorIdNaoExistente = assertThrows(ResponseStatusException.class, () -> {
            alocacaoService.cadastrar(dto);
        });

        assertEquals("400 BAD_REQUEST \"Campo de ID não informado\"", colaboradorIdNaoExistente.getMessage());
    }

    @Test
    void deveListarTodasAlocacoesPaginadas() {
        Colaborador colaborador = TestMocks.novoColaborador();
        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();
        colaborador.setEndereco(enderecoColaborador);
        enderecoColaborador.setColaborador(colaborador);

        Equipamento equipamento = TestMocks.novoEquipamento();
        equipamento.setTipoEquipamento(TestMocks.novoTipoEquipamento());
        equipamento.setEspecificacoes(Set.of(TestMocks.novaEspecificacao()));

        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao();

        when(colaboradorRepository.findById(dto.colaboradorId()))
                .thenReturn(Optional.of(colaborador));

        when(equipamentoRepository.findById(dto.numeroSerie()))
                .thenReturn(Optional.of(equipamento));

        alocacaoService.cadastrar(dto);

        Pageable pageable = PageRequest.of(0, 10);
        Alocacao alocacao = new Alocacao();
        alocacao.setId(1L);
        alocacao.setEquipamento(equipamento);
        alocacao.setColaborador(colaborador);
        alocacao.setDataEnvio(dto.dataEnvio());
        alocacao.setDataEntrega(dto.dataEntrega());

        Page<Alocacao> paginaAlocacao = new PageImpl<>(List.of(alocacao), pageable, 1);
        when(alocacaoRepository.findAll(pageable))
                .thenReturn(paginaAlocacao);

        Page<AlocacaoRespostaDTO> respostaDTOS = alocacaoService.listarTodas(pageable);

        verify(alocacaoRepository, times(1)).save(any());
        verify(alocacaoEquipamentoRepository, times(1)).save(any());
        verify(equipamentoService, times(1)).atualizar(anyString(), any(EquipamentoAtualizarDTO.class), any(STATUS_EQUIPAMENTO.class));

        verify(alocacaoRepository, times(1)).findAll(pageable);
        assertEquals(1, respostaDTOS.getContent().size());

    }

    @Test
    void deveBuscarAlocacaoPorId() {
        Colaborador colaborador = TestMocks.novoColaborador();
        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();
        colaborador.setEndereco(enderecoColaborador);
        enderecoColaborador.setColaborador(colaborador);

        Equipamento equipamento = TestMocks.novoEquipamento();
        equipamento.setTipoEquipamento(TestMocks.novoTipoEquipamento());
        equipamento.setEspecificacoes(Set.of(TestMocks.novaEspecificacao()));

        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao();

        when(colaboradorRepository.findById(dto.colaboradorId()))
                .thenReturn(Optional.of(colaborador));

        when(equipamentoRepository.findById(dto.numeroSerie()))
                .thenReturn(Optional.of(equipamento));

        alocacaoService.cadastrar(dto);

        Alocacao buscada = new Alocacao();
        buscada.setId(1L);
        buscada.setColaborador(colaborador);
        buscada.setEquipamento(equipamento);

        when(alocacaoRepository.findById(1L))
                .thenReturn(Optional.of(buscada));

        AlocacaoRespostaDTO respostaDTO = alocacaoService.buscarPorId(1L);

        verify(alocacaoRepository, times(1)).save(any());
        verify(alocacaoRepository, times(1)).findById(any());
        verify(alocacaoEquipamentoRepository, times(1)).save(any());
        verify(equipamentoService, times(1)).atualizar(anyString(), any(EquipamentoAtualizarDTO.class), any(STATUS_EQUIPAMENTO.class));

        assertEquals(1L, respostaDTO.id());
    }

    @Test
    void deveAtualizarDataEnvioAlocacao() {
        Colaborador colaborador = TestMocks.novoColaborador();
        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();
        colaborador.setEndereco(enderecoColaborador);
        enderecoColaborador.setColaborador(colaborador);

        Equipamento equipamento = TestMocks.novoEquipamento();
        equipamento.setTipoEquipamento(TestMocks.novoTipoEquipamento());
        equipamento.setEspecificacoes(Set.of(TestMocks.novaEspecificacao()));

        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao();

        LocalDate dataEnvioAnterior = dto.dataEnvio();

        AlocacaoAtualizarDatasDTO atualizarDatasDTO = new AlocacaoAtualizarDatasDTO(
                LocalDate.of(2025, Month.AUGUST, 2)
        );

        when(colaboradorRepository.findById(dto.colaboradorId()))
                .thenReturn(Optional.of(colaborador));

        when(equipamentoRepository.findById(dto.numeroSerie()))
                .thenReturn(Optional.of(equipamento));

        Alocacao anterior = new Alocacao();
        anterior.setId(1L);
        anterior.setColaborador(colaborador);
        anterior.setEquipamento(equipamento);
        anterior.setDataEnvio(dataEnvioAnterior);

        when(alocacaoRepository.save(any(Alocacao.class)))
                .thenReturn(anterior);

        alocacaoService.cadastrar(dto);

        when(alocacaoRepository.findById(1L))
                .thenReturn(Optional.of(anterior));

        ArgumentCaptor<Alocacao> captor = ArgumentCaptor.forClass(Alocacao.class);
        when(alocacaoRepository.save(captor.capture()))
                .thenReturn(anterior);

        alocacaoService.atualizaDataEnvio(1L, atualizarDatasDTO);
        verify(alocacaoRepository, times(2)).save(any(Alocacao.class));
        verify(alocacaoRepository, times(1)).findById(1L);

        Alocacao nova = captor.getValue();
        assertEquals(atualizarDatasDTO.data(), nova.getDataEnvio());


    }

//    @Test
//    void deveAtualizarDataEntregaAlocacao() {
//        Colaborador colaborador = TestMocks.novoColaborador();
//        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();
//
//        colaborador.setEndereco(enderecoColaborador);
//
//        enderecoColaborador.setColaborador(colaborador);
//        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
//        colaboradorService.salvarColaborador(requisicaoDTO);
//
//        TipoEquipamento tipoEquipamento = TestMocks.novoTipoEquipamento();
//        TipoEquipamentoRequisicaoDTO tipoEquipamentoRequisicaoDTO = TestMocks.novaRequisicaoTipoEquipamento();
//        tipoEquipamentoService.criar(tipoEquipamentoRequisicaoDTO);
//
//        Especificacao especificacao = TestMocks.novaEspecificacao();
//        EspecificacaoRequisicaoDTO especificacaoRequisicaoDTO = TestMocks.novaRequisicaoEspecificacao();
//        especificacaoService.criar(especificacaoRequisicaoDTO);
//
//        Equipamento equipamento = TestMocks.novoEquipamento();
//        equipamento.setTipoEquipamento(tipoEquipamento);
//        equipamento.setEspecificacoes(Set.of(especificacao));
//        EquipamentoRequisicaoDTO equipamentoRequisicaoDTO = TestMocks.novaRequisicaoEquipamento();
//        equipamentoService.criar(equipamentoRequisicaoDTO);
//
//        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao();
//
//        alocacaoService.cadastrar(dto);
//        System.out.println("Alocação cadastrada!");
//
//        LocalDate dataEntregaAnterior = dto.dataEntrega();
//
//        AlocacaoAtualizarDatasDTO atualizarDatasDTO = TestMocks.novaData();
//
//        Optional<Alocacao> alocacaoEncontrada = alocacaoRepository.findById(1L);
//
//        alocacaoService.atualizaDataEntrega(alocacaoEncontrada.get().getId(), atualizarDatasDTO);
//        System.out.println("Data de entrega alterada!");
//        System.out.println("Data de entrega anterior: " + dataEntregaAnterior);
//        System.out.println("Data de entrega nova: " + alocacaoEncontrada.get().getDataEntrega());
//        assertNotEquals(alocacaoEncontrada.get().getDataEntrega(), dataEntregaAnterior);
//    }
//
//    @Test
//    void deveAtualizarDataDevolucaoAlocacao() {
//        Colaborador colaborador = TestMocks.novoColaborador();
//        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();
//
//        colaborador.setEndereco(enderecoColaborador);
//
//        enderecoColaborador.setColaborador(colaborador);
//        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
//        colaboradorService.salvarColaborador(requisicaoDTO);
//
//        TipoEquipamento tipoEquipamento = TestMocks.novoTipoEquipamento();
//        TipoEquipamentoRequisicaoDTO tipoEquipamentoRequisicaoDTO = TestMocks.novaRequisicaoTipoEquipamento();
//        tipoEquipamentoService.criar(tipoEquipamentoRequisicaoDTO);
//
//        Especificacao especificacao = TestMocks.novaEspecificacao();
//        EspecificacaoRequisicaoDTO especificacaoRequisicaoDTO = TestMocks.novaRequisicaoEspecificacao();
//        especificacaoService.criar(especificacaoRequisicaoDTO);
//
//        Equipamento equipamento = TestMocks.novoEquipamento();
//        equipamento.setTipoEquipamento(tipoEquipamento);
//        equipamento.setEspecificacoes(Set.of(especificacao));
//        EquipamentoRequisicaoDTO equipamentoRequisicaoDTO = TestMocks.novaRequisicaoEquipamento();
//        equipamentoService.criar(equipamentoRequisicaoDTO);
//
//        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao();
//
//        alocacaoService.cadastrar(dto);
//        System.out.println("Alocação cadastrada!");
//
//        LocalDate dataDevolucaoAnterior = dto.dataDevolucao();
//
//        AlocacaoAtualizarDatasDTO atualizarDatasDTO = new AlocacaoAtualizarDatasDTO(
//                LocalDate.of(2026, Month.AUGUST, 9)
//        );
//
//        Optional<Alocacao> alocacaoEncontrada = alocacaoRepository.findById(1L);
//
//        alocacaoService.atualizaDataDevolucao(alocacaoEncontrada.get().getId(), atualizarDatasDTO);
//        System.out.println("Data de devolucao alterada!");
//        System.out.println("Data de devolucao anterior: " + dataDevolucaoAnterior);
//        System.out.println("Data de devolucao nova: " + alocacaoEncontrada.get().getDataDevolucao());
//        assertNotEquals(alocacaoEncontrada.get().getDataDevolucao(), dataDevolucaoAnterior);
//    }
//
//    @Test
//    void deveDeletarAlocacao() {
//        Colaborador colaborador = TestMocks.novoColaborador();
//        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();
//
//        colaborador.setEndereco(enderecoColaborador);
//
//        enderecoColaborador.setColaborador(colaborador);
//        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
//        colaboradorService.salvarColaborador(requisicaoDTO);
//
//        TipoEquipamento tipoEquipamento = TestMocks.novoTipoEquipamento();
//        TipoEquipamentoRequisicaoDTO tipoEquipamentoRequisicaoDTO = TestMocks.novaRequisicaoTipoEquipamento();
//        tipoEquipamentoService.criar(tipoEquipamentoRequisicaoDTO);
//
//        Especificacao especificacao = TestMocks.novaEspecificacao();
//        EspecificacaoRequisicaoDTO especificacaoRequisicaoDTO = TestMocks.novaRequisicaoEspecificacao();
//        especificacaoService.criar(especificacaoRequisicaoDTO);
//
//        Equipamento equipamento = TestMocks.novoEquipamento();
//        equipamento.setTipoEquipamento(tipoEquipamento);
//        equipamento.setEspecificacoes(Set.of(especificacao));
//        EquipamentoRequisicaoDTO equipamentoRequisicaoDTO = TestMocks.novaRequisicaoEquipamento();
//        equipamentoService.criar(equipamentoRequisicaoDTO);
//
//        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao();
//
//        alocacaoService.cadastrar(dto);
//        System.out.println("Alocação cadastrada!");
//
//        Optional<Alocacao> alocacaoEncontrada = alocacaoRepository.findById(1L);
//        System.out.println("Alocação cadastrada: ");
//        System.out.println(alocacaoEncontrada);
//
//        List<Alocacao> alocacoesAntes = alocacaoRepository.findAll();
//
//        alocacaoService.deletar(alocacaoEncontrada.get().getId());
//        List<Alocacao> alocacoesDepois = alocacaoRepository.findAll();
//        System.out.println("Alocações:");
//        for(Alocacao a : alocacoesDepois) {
//            System.out.println(a);
//        }
//
//        assertNotEquals(alocacoesDepois.size(), alocacoesAntes.size());
//    }
//
//    @Test
//    void naoDeveEncontrarAlocacaoAoDeletar() {
//
//        assertThrows(ResponseStatusException.class, () -> {
//            alocacaoService.deletar(1L);
//        });
//    }
//
//    @Test
//    void deveAtualizarTempoConsumoSePossivel() {
//        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
//        colaboradorService.salvarColaborador(requisicaoDTO);
//
//        ColaboradorRequisicaoDTO requisicaoDTO2 = TestMocks.novaRequisicaoColaborador2();
//        colaboradorService.salvarColaborador(requisicaoDTO2);
//
//        TipoEquipamentoRequisicaoDTO tipoEquipamentoRequisicaoDTO = TestMocks.novaRequisicaoTipoEquipamento();
//        tipoEquipamentoService.criar(tipoEquipamentoRequisicaoDTO);
//
//        EspecificacaoRequisicaoDTO especificacaoRequisicaoDTO = TestMocks.novaRequisicaoEspecificacao();
//        especificacaoService.criar(especificacaoRequisicaoDTO);
//
//        EquipamentoRequisicaoDTO equipamentoRequisicaoDTO = TestMocks.novaRequisicaoEquipamento();
//        equipamentoService.criar(equipamentoRequisicaoDTO);
//
//        EquipamentoRequisicaoDTO equipamentoRequisicaoDTO2 = TestMocks.novaRequisicaoEquipamento2();
//        equipamentoService.criar(equipamentoRequisicaoDTO2);
//
//        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao();
//        AlocacaoRequisicaoDTO dto2 = TestMocks.novaRequisicaoAlocacao2();
//
//        alocacaoService.cadastrar(dto);
//        alocacaoService.cadastrar(dto2);
//
//        List<Alocacao> alocacoes = alocacaoRepository.findAll();
//        for(Alocacao a : alocacoes){
//            System.out.println(a);
//        }
//
//        assertEquals(2, alocacoes.size());
//    }
}
