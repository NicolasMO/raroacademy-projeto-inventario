package br.com.raroacademy.projetofinal.service.colaborador;

import br.com.raroacademy.projetofinal.TestMocks;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorAtualizacaoParcialDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRespostaDTO;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.repository.colaborador.ColaboradorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@SpringBootTest
@Transactional
public class ColaboradorServiceTests {

    @Autowired
    private ColaboradorService colaboradorService;

    @Autowired
    private ColaboradorRepository colaboradorRepository;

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
    void deveCadastrarColaborador() {
        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
        colaboradorService.salvarColaborador(requisicaoDTO);

        List<Colaborador> colaboradores = colaboradorRepository.findAll();
        assertEquals(1, colaboradores.size());
    }

    @Test
    void deveBuscarPorId() {
        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
        colaboradorService.salvarColaborador(requisicaoDTO);

        ColaboradorRespostaDTO colaborador = colaboradorService.buscarPorId(1L);
        assertEquals("João", colaborador.nome());
    }

    @Test
    void deveRetornarTodosColaboradoresPaginados() {
        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
        colaboradorService.salvarColaborador(requisicaoDTO);

        ColaboradorRequisicaoDTO requisicaoDTO2 = TestMocks.novaRequisicaoColaborador2();
        colaboradorService.salvarColaborador(requisicaoDTO2);

        Pageable pageable = PageRequest.of(0, 10);

        Page<ColaboradorRespostaDTO> colaboradores = colaboradorService.buscarTodosColaboradoresPaginados(pageable);
        assertEquals(1, colaboradores.getTotalPages());

    }

    @Test
    void deveAtualizarColaboradorPorId() {
        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
        colaboradorService.salvarColaborador(requisicaoDTO);

        Colaborador colaborador = colaboradorRepository.findById(1L)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado"));

        String nome = colaborador.getNome();

        ColaboradorRequisicaoDTO requisicaoAtualizacaoDTO = TestMocks.novaRequisicaoColaboradorAtualizado();
        colaboradorService.atualizarPorId(1L, requisicaoAtualizacaoDTO);

        Colaborador colaboradorAtualizado = colaboradorRepository.findById(1L)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado"));

        String nomeAtualizado = colaboradorAtualizado.getNome();

        assertNotEquals(nomeAtualizado, nome);
    }

    @Test
    void deveAtualizarColaboradorParcialmentePorId() {
        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
        colaboradorService.salvarColaborador(requisicaoDTO);

        Colaborador colaborador = colaboradorRepository.findById(1L)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado"));

        String nome = colaborador.getNome();

        ColaboradorAtualizacaoParcialDTO requisicaoAtualizacaoDTO = TestMocks.novaRequisicaoAtualizaParcial();
        colaboradorService.atualizarParcial(1L, requisicaoAtualizacaoDTO);

        Colaborador colaboradorAtualizado = colaboradorRepository.findById(1L)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado"));

        String nomeAtualizado = colaboradorAtualizado.getNome();

        assertNotEquals(nomeAtualizado, nome);
    }

    @Test
    void deveDeletarColaboradorPorId() {
        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
        colaboradorService.salvarColaborador(requisicaoDTO);

        colaboradorService.deletarPorId(1L);

        List<Colaborador> colaboradores = colaboradorRepository.findAll();

        assertEquals(0, colaboradores.size());
    }

    @Test
    void deveDesativarColaborador() {
        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
        colaboradorService.salvarColaborador(requisicaoDTO);

        Colaborador colaborador = colaboradorRepository.findById(1L)
                        .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado"));

        boolean statusAnterior = colaborador.getStatusAtivo();

        colaboradorService.desativarColaborador(1L);

        Colaborador colaboradorInativado = colaboradorRepository.findById(1L)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado"));

        boolean statusNovo = colaboradorInativado.getStatusAtivo();

        assertEquals(false, statusNovo);
        assertNotEquals(statusNovo, statusAnterior);
    }

    @Test
    void deveAtivarColaborador() {
        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
        colaboradorService.salvarColaborador(requisicaoDTO);

        colaboradorService.desativarColaborador(1L);

        Colaborador colaboradorInativado = colaboradorRepository.findById(1L)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado"));

        boolean statusAnterior = colaboradorInativado.getStatusAtivo();

        colaboradorService.ativarColaborador(1L);

        Colaborador colaboradorAtivado = colaboradorRepository.findById(1L)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado"));

        boolean statusNovo = colaboradorAtivado.getStatusAtivo();

        assertEquals(true, statusNovo);
        assertNotEquals(statusNovo, statusAnterior);
    }

    @Test
    void deveRetornarTodosColaboradoresInativados() {
        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
        colaboradorService.salvarColaborador(requisicaoDTO);

        ColaboradorRequisicaoDTO requisicaoDTO2 = TestMocks.novaRequisicaoColaborador2();
        colaboradorService.salvarColaborador(requisicaoDTO2);

        colaboradorService.desativarColaborador(1L);

        Pageable pageable = PageRequest.of(0, 10);

        Page<ColaboradorRespostaDTO> colaboradores = colaboradorService.buscarColaboradoresInativos(pageable);
        assertEquals(1, colaboradores.getContent().size());

    }
}
