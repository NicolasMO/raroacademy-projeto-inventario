package br.com.raroacademy.projetofinal.service.alocacao;

import br.com.raroacademy.projetofinal.repository.alocacao.AlocacaoRepository;
import br.com.raroacademy.projetofinal.repository.alocacao.EquipamentoAlocadoRepository;
import br.com.raroacademy.projetofinal.repository.colaborador.ColaboradorRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EspecificacaoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;
import br.com.raroacademy.projetofinal.service.colaborador.ColaboradorService;
import br.com.raroacademy.projetofinal.service.equipamento.EquipamentoService;
import br.com.raroacademy.projetofinal.service.equipamento.EspecificacaoService;
import br.com.raroacademy.projetofinal.service.equipamento.TipoEquipamentoService;
import br.com.raroacademy.projetofinal.service.parametro.ParametroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;


@ExtendWith(MockitoExtension.class)
public class AlocacaoEquipamentoTests {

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
    private EquipamentoAlocadoRepository equipamentoAlocadoRepository;

    @Mock
    private ParametroService parametroService;

    @InjectMocks
    private ColaboradorService colaboradorService;

    @Mock
    private ColaboradorRepository colaboradorRepository;

//    @PersistenceContext
//    private EntityManager entityManager;

    @BeforeEach
    void setup() {
//        entityManager.createNativeQuery("DELETE FROM colaborador").executeUpdate();
//        entityManager.createNativeQuery("ALTER SEQUENCE colaborador_id_seq RESTART WITH 1").executeUpdate();
//        entityManager.createNativeQuery("DELETE FROM endereco_colaborador").executeUpdate();
//        entityManager.createNativeQuery("ALTER SEQUENCE endereco_colaborador_id_seq RESTART WITH 1").executeUpdate();
//        entityManager.createNativeQuery("DELETE FROM tipos_equipamentos").executeUpdate();
//        entityManager.createNativeQuery("ALTER SEQUENCE tipos_equipamentos_id_seq RESTART WITH 1").executeUpdate();
//        entityManager.createNativeQuery("DELETE FROM especificacoes").executeUpdate();
//        entityManager.createNativeQuery("ALTER SEQUENCE especificacoes_id_seq RESTART WITH 1").executeUpdate();
//        entityManager.createNativeQuery("DELETE FROM alocacao_equipamento").executeUpdate();
//        entityManager.createNativeQuery("ALTER SEQUENCE alocacao_equipamento_id_seq RESTART WITH 1").executeUpdate();
        MockitoAnnotations.initMocks(this);
    }

    @Test
    void deveListarAlocacaoEquipamentoPaginado() {
//        Colaborador colaborador = TestMocks.novoColaborador();
//        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();
//
//        entityManager.persist(colaborador);
//        colaborador.setEndereco(enderecoColaborador);
//
//        enderecoColaborador.setColaborador(colaborador);
//        entityManager.persist(enderecoColaborador);
//
//        TipoEquipamento tipoEquipamento = TestMocks.novoTipoEquipamento();
//        entityManager.persist(tipoEquipamento);
//
//        Especificacao especificacao = TestMocks.novaEspecificacao();
//        entityManager.persist(especificacao);
//
//        Equipamento equipamento = TestMocks.novoEquipamento();
//        equipamento.setTipoEquipamento(tipoEquipamento);
//        equipamento.setEspecificacoes(Set.of(especificacao));
//        entityManager.persist(equipamento);
//
//        AlocacaoEquipamento alocacaoEquipamento = TestMocks.novaAlocacaoEquipamento();
//        alocacaoEquipamento.setColaborador(colaborador);
//        alocacaoEquipamento.setEquipamento(equipamento);
//
//        entityManager.persist(alocacaoEquipamento);
//
//        Pageable pageable = PageRequest.of(0, 10);
//        Page<AlocacaoEquipamentoRespostaDTO> resposta = alocacaoEquipamentoService.listarTodos(pageable);
//        assertEquals(resposta.getContent().size(), 1);

    }

//    @Test
//    void deveGerarRelatorioDeEquipamentosAlocadosComDevolucaoPrevistaPorPeriodo() {
//        Colaborador colaborador = TestMocks.novoColaborador();
//        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();
//
//        entityManager.persist(colaborador);
//        colaborador.setEndereco(enderecoColaborador);
//
//        enderecoColaborador.setColaborador(colaborador);
//        entityManager.persist(enderecoColaborador);
//
//        TipoEquipamento tipoEquipamento = TestMocks.novoTipoEquipamento();
//        entityManager.persist(tipoEquipamento);
//
//        Especificacao especificacao = TestMocks.novaEspecificacao();
//        entityManager.persist(especificacao);
//
//        Equipamento equipamento = TestMocks.novoEquipamento();
//        equipamento.setTipoEquipamento(tipoEquipamento);
//        equipamento.setEspecificacoes(Set.of(especificacao));
//        entityManager.persist(equipamento);
//
//        AlocacaoEquipamento alocacaoEquipamento = TestMocks.novoEquipamentoAlocado();
//        alocacaoEquipamento.setColaborador(colaborador);
//        alocacaoEquipamento.setEquipamento(equipamento);
//
//        entityManager.persist(alocacaoEquipamento);
//
//        LocalDate inicio = LocalDate.of(2026, Month.JULY, 1);
//        LocalDate fim = LocalDate.of(2026, Month.AUGUST, 31);
//        Pageable pageable = PageRequest.of(0, 10);
//
//        AlocacaoEquipamentoRelatorioDTO relatorioDTO = alocacaoEquipamentoService.gerarRelatorioDeEquipamentosAlocadosComDevolucaoPrevistaPorPeriodo(inicio, fim, pageable);
//        assertEquals(relatorioDTO.totalPrevisto(), 1);
//        assertEquals(relatorioDTO.totalElementos(), 1);
//    }
//
//    @Test
//    void deveBuscarEquipamentosPorColaborador() {
//        Colaborador colaborador = TestMocks.novoColaborador();
//        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();
//
//        entityManager.persist(colaborador);
//        colaborador.setEndereco(enderecoColaborador);
//
//        enderecoColaborador.setColaborador(colaborador);
//        entityManager.persist(enderecoColaborador);
//
//        TipoEquipamento tipoEquipamento = TestMocks.novoTipoEquipamento();
//        entityManager.persist(tipoEquipamento);
//
//        Especificacao especificacao = TestMocks.novaEspecificacao();
//        entityManager.persist(especificacao);
//
//        Equipamento equipamento = TestMocks.novoEquipamento();
//        equipamento.setTipoEquipamento(tipoEquipamento);
//        equipamento.setEspecificacoes(Set.of(especificacao));
//        entityManager.persist(equipamento);
//
//        AlocacaoEquipamento alocacaoEquipamento = TestMocks.novoEquipamentoAlocado();
//        alocacaoEquipamento.setColaborador(colaborador);
//        alocacaoEquipamento.setEquipamento(equipamento);
//
//        entityManager.persist(alocacaoEquipamento);
//
//        LocalDate inicio = LocalDate.of(2026, Month.JULY, 1);
//        LocalDate fim = LocalDate.of(2026, Month.AUGUST, 31);
//        Pageable pageable = PageRequest.of(0, 10);
//
//        AlocacaoEquipamentoRelatorioDTO relatorioDTO = alocacaoEquipamentoService.buscarEquipamentosPorColaborador(colaborador.getId(), inicio, fim, pageable);
//        assertThat(relatorioDTO);
//    }

    // Verificar novamente
    @Test
    void deveConfirmarRecebimentoEquipamento() {
//        Colaborador colaborador = TestMocks.novoColaborador();
//        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();
//
//        entityManager.persist(colaborador);
//        colaborador.setEndereco(enderecoColaborador);
//
//        enderecoColaborador.setColaborador(colaborador);
//        entityManager.persist(enderecoColaborador);
//
//        TipoEquipamento tipoEquipamento = TestMocks.novoTipoEquipamento();
//        entityManager.persist(tipoEquipamento);
//
//        Especificacao especificacao = TestMocks.novaEspecificacao();
//        entityManager.persist(especificacao);
//
//        Equipamento equipamento = TestMocks.novoEquipamento();
//        equipamento.setTipoEquipamento(tipoEquipamento);
//        equipamento.setEspecificacoes(Set.of(especificacao));
//        entityManager.persist(equipamento);
//
//        AlocacaoEquipamento alocacaoEquipamento = TestMocks.novoEquipamentoAlocado();
//        alocacaoEquipamento.setColaborador(colaborador);
//        alocacaoEquipamento.setEquipamento(equipamento);
//
//        entityManager.persist(alocacaoEquipamento);
//
//        AlocacaoEquipamentoRecebimentoDTO recebimentoDTO = TestMocks.novoRecebimento(alocacaoEquipamento, equipamento);
//
//        alocacaoEquipamentoService.confirmarRecebimentoEquipamento(recebimentoDTO);
//
//        assertEquals(STATUS_EQUIPAMENTO.ALOCADO, equipamento.getStatus());

    }
}
