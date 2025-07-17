package br.com.raroacademy.projetofinal;

import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRespostaDTO;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.repository.colaborador.ColaboradorRepository;
import br.com.raroacademy.projetofinal.service.colaborador.ColaboradorService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
public class ColaboradorTests {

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
        assertEquals(colaboradores.size(), 1);
    }

    @Test
    void deveBuscarPorId() {
        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
        colaboradorService.salvarColaborador(requisicaoDTO);

        ColaboradorRespostaDTO colaborador = colaboradorService.buscarPorId(1L);
        assertEquals(colaborador.id(), 1L);
    }

    @Test
    void deveRetornarTodosColaboradoresPaginados() {

    }
}
