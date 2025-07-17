package br.com.raroacademy.projetofinal;

import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoAtualizarDatasDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRespostaDTO;
import br.com.raroacademy.projetofinal.model.alocacao.Alocacao;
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
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@SpringBootTest
@Transactional
public class AlocacaoTestes {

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
        entityManager.createNativeQuery("DELETE FROM alocacao").executeUpdate();
        entityManager.createNativeQuery("ALTER SEQUENCE alocacao_id_seq RESTART WITH 1").executeUpdate();
    }

    @Test
    void deveCadastrarAlocacaoComSucesso() {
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

        Alocacao alocacao = TestMocks.novaAlocacao();
        alocacao.setColaborador(colaborador);
        alocacao.setEquipamento(equipamento);

        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao(alocacao);
        alocacaoService.cadastrar(dto);

        List<Alocacao> alocacoes = alocacaoRepository.findAll();
        assertEquals(alocacoes.size(), 1);
    }

    @Test
    void deveListarTodasAlocacoesPaginadas() {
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

        Alocacao alocacao = TestMocks.novaAlocacao();
        alocacao.setColaborador(colaborador);
        alocacao.setEquipamento(equipamento);

        entityManager.persist(alocacao);

        Pageable pageable = PageRequest.of(0, 10);
        Page<AlocacaoRespostaDTO> respostaDTOS = alocacaoService.listarTodas(pageable);

        System.out.println(respostaDTOS.getContent());
        assertEquals(respostaDTOS.getContent().size(), 1);

    }

    @Test
    void deveBuscarAlocacaoPorId() {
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

        Alocacao alocacao = TestMocks.novaAlocacao();
        alocacao.setColaborador(colaborador);
        alocacao.setEquipamento(equipamento);

        entityManager.persist(alocacao);

        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao(alocacao);

        alocacaoService.cadastrar(dto);

        Optional<Alocacao> alocacaoEncontrada = alocacaoRepository.findById(1L);
        assertThat(alocacaoEncontrada);
    }

    @Test
    void deveAtualizarDataEnvioAlocacao() {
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

        Alocacao alocacao = TestMocks.novaAlocacao();
        alocacao.setColaborador(colaborador);
        alocacao.setEquipamento(equipamento);

        entityManager.persist(alocacao);

        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao(alocacao);

        alocacaoService.cadastrar(dto);
        System.out.println("Alocação cadastrada!");

        LocalDate dataEnvioAnterior = dto.dataEnvio();

        AlocacaoAtualizarDatasDTO atualizarDatasDTO = new AlocacaoAtualizarDatasDTO(
                LocalDate.of(2025, Month.AUGUST, 2)
        );

        Optional<Alocacao> alocacaoEncontrada = alocacaoRepository.findById(1L);

        alocacaoService.atualizaDataEnvio(alocacaoEncontrada.get().getId(), atualizarDatasDTO);
        System.out.println("Data de envio alterada!");
        System.out.println("Data de envio anterior: " + dataEnvioAnterior);
        System.out.println("Data de envio nova: " + alocacaoEncontrada.get().getDataEnvio());
        assertNotEquals(dataEnvioAnterior, alocacaoEncontrada.get().getDataEnvio());
    }

    @Test
    void deveAtualizarDataEntregaAlocacao() {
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

        Alocacao alocacao = TestMocks.novaAlocacao();
        alocacao.setColaborador(colaborador);
        alocacao.setEquipamento(equipamento);

        entityManager.persist(alocacao);

        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao(alocacao);

        alocacaoService.cadastrar(dto);
        System.out.println("Alocação cadastrada!");

        LocalDate dataEntregaAnterior = dto.dataEntrega();

        AlocacaoAtualizarDatasDTO atualizarDatasDTO = new AlocacaoAtualizarDatasDTO(
                LocalDate.of(2025, Month.AUGUST, 9)
        );

        Optional<Alocacao> alocacaoEncontrada = alocacaoRepository.findById(1L);

        alocacaoService.atualizaDataEntrega(alocacaoEncontrada.get().getId(), atualizarDatasDTO);
        System.out.println("Data de entrega alterada!");
        System.out.println("Data de entrega anterior: " + dataEntregaAnterior);
        System.out.println("Data de entrega nova: " + alocacaoEncontrada.get().getDataEntrega());
        assertNotEquals(dataEntregaAnterior, alocacaoEncontrada.get().getDataEntrega());
    }

    @Test
    void deveAtualizarDataDevolucaoAlocacao() {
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

        Alocacao alocacao = TestMocks.novaAlocacao();
        alocacao.setColaborador(colaborador);
        alocacao.setEquipamento(equipamento);

        entityManager.persist(alocacao);

        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao(alocacao);

        alocacaoService.cadastrar(dto);
        System.out.println("Alocação cadastrada!");

        LocalDate dataDevolucaoAnterior = dto.dataDevolucao();

        AlocacaoAtualizarDatasDTO atualizarDatasDTO = new AlocacaoAtualizarDatasDTO(
                LocalDate.of(2026, Month.AUGUST, 9)
        );

        Optional<Alocacao> alocacaoEncontrada = alocacaoRepository.findById(1L);

        alocacaoService.atualizaDataDevolucao(alocacaoEncontrada.get().getId(), atualizarDatasDTO);
        System.out.println("Data de devolucao alterada!");
        System.out.println("Data de devolucao anterior: " + dataDevolucaoAnterior);
        System.out.println("Data de devolucao nova: " + alocacaoEncontrada.get().getDataDevolucao());
        assertNotEquals(dataDevolucaoAnterior, alocacaoEncontrada.get().getDataDevolucao());
    }

    @Test
    void deveDeletarAlocacao() {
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

        Alocacao alocacao = TestMocks.novaAlocacao();
        alocacao.setColaborador(colaborador);
        alocacao.setEquipamento(equipamento);

        entityManager.persist(alocacao);

        AlocacaoRequisicaoDTO dto = TestMocks.novaRequisicaoAlocacao(alocacao);

        alocacaoService.cadastrar(dto);
        System.out.println("Alocação cadastrada!");

        Optional<Alocacao> alocacaoEncontrada = alocacaoRepository.findById(1L);
        System.out.println("Alocação cadastrada: ");
        System.out.println(alocacaoEncontrada);

        List<Alocacao> alocacoesAntes = alocacaoRepository.findAll();

        alocacaoService.deletar(alocacaoEncontrada.get().getId());
        List<Alocacao> alocacoesDepois = alocacaoRepository.findAll();
        System.out.println("Alocações:");
        for(Alocacao a : alocacoesDepois) {
            System.out.println(a);
        }

        assertNotEquals(alocacoesAntes.size(), alocacoesDepois.size());
    }
}
