package br.com.raroacademy.projetofinal.service.alocacao;

import br.com.raroacademy.projetofinal.TestMocks;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoAtualizarDatasDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoAtualizarDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.exception.equipamento.equipamento.NumeroSerieDuplicadoException;
import br.com.raroacademy.projetofinal.model.alocacao.Alocacao;
import br.com.raroacademy.projetofinal.model.alocacao.EquipamentoAlocado;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.colaborador.EnderecoColaborador;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.repository.alocacao.EquipamentoAlocadoRepository;
import br.com.raroacademy.projetofinal.repository.alocacao.AlocacaoRepository;
import br.com.raroacademy.projetofinal.repository.colaborador.ColaboradorRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EspecificacaoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;
import br.com.raroacademy.projetofinal.service.alocacao.auxiliar.AuxiliarAlocacaoService;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class AlocacaoTests {

    @Mock
    private EquipamentoService equipamentoService;

    @Mock
    private EquipamentoRepository equipamentoRepository;

    @Mock
    private TipoEquipamentoService tipoEquipamentoService;

    @Mock
    private TipoEquipamentoRepository tipoEquipamentoRepository;

    @Mock
    private EspecificacaoService especificacaoService;

    @Mock
    private EspecificacaoRepository especificacaoRepository;


    @Mock
    private AlocacaoRepository alocacaoRepository;

    @Mock
    private EquipamentoAlocadoRepository equipamentoAlocadoRepository;

    @Mock
    private ParametroService parametroService;

    @Mock
    private ColaboradorService colaboradorService;


    private AlocacaoService alocacaoService;

    @Mock
    private ColaboradorRepository colaboradorRepository;

    @InjectMocks
    private AuxiliarAlocacaoService auxiliarAlocacaoService;


    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        alocacaoService = new AlocacaoService(auxiliarAlocacaoService, equipamentoAlocadoRepository);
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

        when(equipamentoRepository.findById(dto.numeroSerie()))
                .thenReturn(Optional.of(equipamento));

        when(colaboradorRepository.findById(colaborador.getId()))
                .thenReturn(Optional.of(colaborador));

        when(alocacaoRepository.save(any(Alocacao.class)))
                .thenReturn(new Alocacao());

        when(equipamentoAlocadoRepository.save(any(EquipamentoAlocado.class)))
                .thenAnswer(ea -> ea.getArgument(0));

        AlocacaoRespostaDTO respostaDTO = alocacaoService.cadastrar(dto);

        assertNotNull(respostaDTO);

        verify(alocacaoRepository).save(any());
        verify(equipamentoAlocadoRepository).save(any());
    }

    @Test
    void naoDevePermitirAlocarMesmoEquipamento() {
        Colaborador colaborador = TestMocks.novoColaborador();
        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();
        colaborador.setEndereco(enderecoColaborador);
        enderecoColaborador.setColaborador(colaborador);

        Equipamento equipamento = TestMocks.novoEquipamento();
        equipamento.setStatus(STATUS_EQUIPAMENTO.ALOCADO);
        equipamento.setTipoEquipamento(TestMocks.novoTipoEquipamento());
        equipamento.setEspecificacoes(Set.of(TestMocks.novaEspecificacao()));

        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao();

        System.out.println("Ok com colaborador");

        when(equipamentoRepository.findById(dto.numeroSerie()))
                .thenReturn(Optional.of(equipamento));

        NumeroSerieDuplicadoException numeroSerieDuplicado = assertThrows(NumeroSerieDuplicadoException.class, () -> {
            alocacaoService.cadastrar(dto);
        });

        assertEquals("Equipamento já alocado", numeroSerieDuplicado.getMessage());

        verify(alocacaoRepository, never()).save(any());
        verify(equipamentoAlocadoRepository, never()).save(any());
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

        assertEquals("400 BAD_REQUEST \"ID do colaborador não informado\"", colaboradorIdNaoExistente.getMessage());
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
        verify(equipamentoAlocadoRepository, times(1)).save(any());
        verify(equipamentoService, times(1)).atualizarEquipamento(anyString(), any(EquipamentoAtualizarDTO.class));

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
        verify(equipamentoAlocadoRepository, times(1)).save(any());
        verify(equipamentoService, times(1)).atualizarEquipamento(anyString(), any(EquipamentoAtualizarDTO.class));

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

    @Test
    void naoDeveEncontrarAlocacaoAoDeletar() {

        assertThrows(ResponseStatusException.class, () -> {
            alocacaoService.deletar(1L);
        });
    }
}
