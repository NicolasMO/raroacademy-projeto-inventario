package br.com.raroacademy.projetofinal;

import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.AlocacaoEquipamentoRelatorioDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.AlocacaoEquipamentoRespostaDTO;
import br.com.raroacademy.projetofinal.model.alocacao.AlocacaoEquipamento;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.colaborador.EnderecoColaborador;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;
import br.com.raroacademy.projetofinal.repository.alocacao.AlocacaoEquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.alocacao.AlocacaoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EspecificacaoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;
import br.com.raroacademy.projetofinal.service.alocacao.AlocacaoEquipamentoService;
import br.com.raroacademy.projetofinal.service.alocacao.AlocacaoService;
import br.com.raroacademy.projetofinal.service.equipamento.EquipamentoService;
import br.com.raroacademy.projetofinal.service.equipamento.EspecificacaoService;
import br.com.raroacademy.projetofinal.service.equipamento.TipoEquipamentoService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.Month;
import java.util.Set;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
public class AlocacaoEquipamentoTests {

    @Autowired
    private EquipamentoService equipamentoService;

    @Autowired
    private EquipamentoRepository equipamentoRepository;

    @Autowired
    private TipoEquipamentoService tipoEquipamentoService;

    @Autowired
    private TipoEquipamentoRepository tipoEquipamentoRepository;

    @Autowired
    private EspecificacaoService especificacaoService;

    @Autowired
    private EspecificacaoRepository especificacaoRepository;

    @Autowired
    private AlocacaoService alocacaoService;

    @Autowired
    private AlocacaoRepository alocacaoRepository;

    @Autowired
    private AlocacaoEquipamentoRepository alocacaoEquipamentoRepository;

    @Autowired
    private AlocacaoEquipamentoService alocacaoEquipamentoService;

    @PersistenceContext
    private EntityManager entityManager;

    @BeforeEach
    void setup() {
        entityManager.createNativeQuery("DELETE FROM colaborador").executeUpdate();
        entityManager.createNativeQuery("ALTER SEQUENCE colaborador_id_seq RESTART WITH 1").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM endereco_colaborador").executeUpdate();
        entityManager.createNativeQuery("ALTER SEQUENCE endereco_colaborador_id_seq RESTART WITH 1").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM tipos_equipamentos").executeUpdate();
        entityManager.createNativeQuery("ALTER SEQUENCE tipos_equipamentos_id_seq RESTART WITH 1").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM especificacoes").executeUpdate();
        entityManager.createNativeQuery("ALTER SEQUENCE especificacoes_id_seq RESTART WITH 1").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM alocacao_equipamento").executeUpdate();
        entityManager.createNativeQuery("ALTER SEQUENCE alocacao_equipamento_id_seq RESTART WITH 1").executeUpdate();
    }

    @Test
    void deveCadastrarAlocacaoEquipamentoComSucesso() {
        Colaborador colaborador = TestMocks.novoColaborador();
        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();

        entityManager.persist(colaborador);
        colaborador.setEndereco(enderecoColaborador);

        enderecoColaborador.setColaborador(colaborador);
        entityManager.persist(enderecoColaborador);

        TipoEquipamento tipoEquipamento = TestMocks.novoTipoEquipamento();
        entityManager.persist(tipoEquipamento);

        Especificacao especificacao = TestMocks.novaEspecificacao();
        entityManager.persist(especificacao);

        Equipamento equipamento = TestMocks.novoEquipamento();
        equipamento.setTipoEquipamento(tipoEquipamento);
        equipamento.setEspecificacoes(Set.of(especificacao));
        entityManager.persist(equipamento);

        AlocacaoEquipamento alocacaoEquipamento = TestMocks.novaAlocacaoEquipamento();
        alocacaoEquipamento.setColaborador(colaborador);
        alocacaoEquipamento.setEquipamento(equipamento);

        entityManager.persist(alocacaoEquipamento);

        Pageable pageable = PageRequest.of(0, 10);
        Page<AlocacaoEquipamentoRespostaDTO> resposta = alocacaoEquipamentoService.listarTodos(pageable);
        assertEquals(resposta.getContent().size(), 1);
    }

    @Test
    void deveGerarRelatorioDeEquipamentosAlocadosComDevolucaoPrevistaPorPeriodo() {
        Colaborador colaborador = TestMocks.novoColaborador();
        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();

        entityManager.persist(colaborador);
        colaborador.setEndereco(enderecoColaborador);

        enderecoColaborador.setColaborador(colaborador);
        entityManager.persist(enderecoColaborador);

        TipoEquipamento tipoEquipamento = TestMocks.novoTipoEquipamento();
        entityManager.persist(tipoEquipamento);

        Especificacao especificacao = TestMocks.novaEspecificacao();
        entityManager.persist(especificacao);

        Equipamento equipamento = TestMocks.novoEquipamento();
        equipamento.setTipoEquipamento(tipoEquipamento);
        equipamento.setEspecificacoes(Set.of(especificacao));
        entityManager.persist(equipamento);

        AlocacaoEquipamento alocacaoEquipamento = TestMocks.novoEquipamentoAlocado();
        alocacaoEquipamento.setColaborador(colaborador);
        alocacaoEquipamento.setEquipamento(equipamento);

        entityManager.persist(alocacaoEquipamento);

        LocalDate inicio = LocalDate.of(2026, Month.JULY, 1);
        LocalDate fim = LocalDate.of(2026, Month.AUGUST, 31);
        Pageable pageable = PageRequest.of(0, 10);

        AlocacaoEquipamentoRelatorioDTO relatorioDTO = alocacaoEquipamentoService.gerarRelatorioDeEquipamentosAlocadosComDevolucaoPrevistaPorPeriodo(inicio, fim, pageable);
        assertEquals(relatorioDTO.totalPrevisto(), 1);
        assertEquals(relatorioDTO.totalElementos(), 1);
    }

    @Test
    void deveBuscarEquipamentosPorColaborador() {
        Colaborador colaborador = TestMocks.novoColaborador();
        EnderecoColaborador enderecoColaborador = TestMocks.novoEndereco();

        entityManager.persist(colaborador);
        colaborador.setEndereco(enderecoColaborador);

        enderecoColaborador.setColaborador(colaborador);
        entityManager.persist(enderecoColaborador);

        TipoEquipamento tipoEquipamento = TestMocks.novoTipoEquipamento();
        entityManager.persist(tipoEquipamento);

        Especificacao especificacao = TestMocks.novaEspecificacao();
        entityManager.persist(especificacao);

        Equipamento equipamento = TestMocks.novoEquipamento();
        equipamento.setTipoEquipamento(tipoEquipamento);
        equipamento.setEspecificacoes(Set.of(especificacao));
        entityManager.persist(equipamento);

        AlocacaoEquipamento alocacaoEquipamento = TestMocks.novoEquipamentoAlocado();
        alocacaoEquipamento.setColaborador(colaborador);
        alocacaoEquipamento.setEquipamento(equipamento);

        entityManager.persist(alocacaoEquipamento);

        LocalDate inicio = LocalDate.of(2026, Month.JULY, 1);
        LocalDate fim = LocalDate.of(2026, Month.AUGUST, 31);
        Pageable pageable = PageRequest.of(0, 10);

        AlocacaoEquipamentoRelatorioDTO relatorioDTO = alocacaoEquipamentoService.buscarEquipamentosPorColaborador(colaborador.getId(), inicio, fim, pageable);
        assertThat(relatorioDTO);
    }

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
