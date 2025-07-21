package br.com.raroacademy.projetofinal.colaborador;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import br.com.raroacademy.projetofinal.service.colaborador.ColaboradorService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;



import jakarta.persistence.EntityNotFoundException;
import br.com.raroacademy.projetofinal.dto.colaborador.*;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.colaborador.EnderecoColaborador;
import br.com.raroacademy.projetofinal.exception.colaborador.CpfDuplicadoException;
import br.com.raroacademy.projetofinal.exception.colaborador.EmailDuplicadoException;
import br.com.raroacademy.projetofinal.repository.colaborador.ColaboradorRepository;
import br.com.raroacademy.projetofinal.repository.colaborador.EnderecoColaboradorRepository;
import br.com.raroacademy.projetofinal.client.ViaCepClient;
import br.com.raroacademy.projetofinal.mapper.colaborador.ColaboradorMapper;
import br.com.raroacademy.projetofinal.mapper.colaborador.EnderecoMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class ColaboradorServiceTest {

    @InjectMocks
    private ColaboradorService colaboradorService;

    @Mock private ColaboradorRepository colaboradorRepository;
    @Mock private EnderecoColaboradorRepository enderecoColaboradorRepository;
    @Mock private ViaCepClient viaCepClient;
    @Mock private ColaboradorMapper colaboradorMapper;
    @Mock private EnderecoMapper enderecoMapper;
    @Mock private EntityManager entityManager;


    @Test
    void deveSalvarColaboradorComSucesso() {
        // 🔧 Monta o endereço requisitado (DTO via ViaCep)
        EnderecoRequisicaoDTO enderecoViaCep = new EnderecoRequisicaoDTO(
                "70200-001", "Residencial", "SQN 204 Bloco A", "Asa Norte", "DF", "Distrito Federal", "Centro-Oeste"
        );

        // 🔧 Monta o DTO completo do colaborador
        ColaboradorRequisicaoDTO dto = new ColaboradorRequisicaoDTO(
                "Maicon Oliveira",
                "maicon.oliveira@email.com",
                "12345678901",
                "Desenvolvedor Back-End",
                "(61) 99999-1234",
                enderecoViaCep,
                Date.valueOf("2024-07-15"),
                Date.valueOf("2025-07-15")
        );

        // 🔧 Mocks das entidades
        EnderecoColaborador enderecoEntity = new EnderecoColaborador();
        Colaborador colaboradorEntity = new Colaborador();

        // 🎯 Simula comportamento dos mocks
        when(colaboradorRepository.existsByCpf(dto.cpf())).thenReturn(false);
        when(colaboradorRepository.existsByEmail(dto.email())).thenReturn(false);
        when(viaCepClient.getEndereco("70200001")).thenReturn(enderecoViaCep);
        when(enderecoMapper.toEntity(enderecoViaCep, dto.endereco(), "70200001")).thenReturn(enderecoEntity);
        when(colaboradorMapper.toEntity(dto, enderecoEntity)).thenReturn(colaboradorEntity);

        // 🧪 Executa o método
        assertDoesNotThrow(() -> colaboradorService.salvarColaborador(dto));

        // ✅ Verifica se salvou com sucesso
        verify(colaboradorRepository).save(colaboradorEntity);
    }

    private EnderecoRequisicaoDTO buildEnderecoDTO() {
        return new EnderecoRequisicaoDTO(
                "70200-001",
                "Residencial",
                "SQN 204 Bloco A",
                "Asa Norte",
                "DF",
                "Distrito Federal",
                "Centro-Oeste"
        );
    }
    private ColaboradorRequisicaoDTO buildColaboradorDTO() {
        return new ColaboradorRequisicaoDTO(
                "Maicon Oliveira",
                "maicon1.oliveira@email.com",
                "12345678901",
                "Desenvolvedor Back-End",
                "(61) 99999-1234",
                buildEnderecoDTO(),
                Date.valueOf("2024-07-15"),
                Date.valueOf("2025-07-15")
        );
    }



    @Test
    void deveLancarExcecaoCpfDuplicadoAoSalvar() {
        ColaboradorRequisicaoDTO dto = buildColaboradorDTO();

        when(colaboradorRepository.existsByCpf(dto.cpf())).thenReturn(true);

        assertThrows(CpfDuplicadoException.class, () -> colaboradorService.salvarColaborador(dto));
        verify(colaboradorRepository).existsByCpf(dto.cpf());
    }

    // ✅ Teste: criação com email duplicado
    @Test
    void deveLancarExcecaoEmailDuplicadoAoSalvar() {
        ColaboradorRequisicaoDTO dto = buildColaboradorDTO();
        when(colaboradorRepository.existsByCpf(dto.cpf())).thenReturn(false);
        when(colaboradorRepository.existsByEmail(dto.email())).thenReturn(true);

        assertThrows(EmailDuplicadoException.class, () -> colaboradorService.salvarColaborador(dto));
        verify(colaboradorRepository).existsByEmail(dto.email());
    }



    // ✅ Teste: buscar colaborador por ID
    @Test
    void deveBuscarColaboradorPorIdComSucesso() {
        Long id = 5L;
        Colaborador colaborador = new Colaborador();
        ColaboradorRespostaDTO resposta = new ColaboradorRespostaDTO(
                id,
                "Maicon",
                "maicon@email.com",
                "123",
                "Dev",
                "6199",
                Date.valueOf("2025-07-15"),
                Date.valueOf("2025-08-15"),
                null);

        when(colaboradorRepository.findById(id)).thenReturn(Optional.of(colaborador));
        when(colaboradorMapper.toRespostaDTO(colaborador)).thenReturn(resposta);

        ColaboradorRespostaDTO resultado = colaboradorService.buscarPorId(id);
        assertEquals("Maicon", resultado.nome());
    }

    // ✅ Teste: busca colaborador inexistente
    @Test
    void deveLancarExcecaoAoBuscarIdInexistente() {
        Long id = 99L;
        when(colaboradorRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> colaboradorService.buscarPorId(id));
    }

    // ✅ Teste: desativar colaborador
    @Test
    void deveDesativarColaboradorComSucesso() {
        Long id = 1L;
        Colaborador colaborador = new Colaborador();
        colaborador.setStatusAtivo(true);

        when(colaboradorRepository.findById(id)).thenReturn(Optional.of(colaborador));

        assertDoesNotThrow(() -> colaboradorService.desativarColaborador(id));
        verify(colaboradorRepository).save(colaborador);
        assertFalse(colaborador.getStatusAtivo());
    }

    @Test
    void deveLancarExcecaoQuandoIdNaoExisteAoAtualizar(){
        Long id = 100L;
        ColaboradorRequisicaoDTO dto = buildColaboradorDTO();

        when(colaboradorRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, ()-> colaboradorService.atualizarPorId(id,dto));
    }

    @Test
    void deveLancarExcecaoCpfDuplicadoAoAtualizar() {
        Long id = 1L;
        Colaborador colaboradorExistente = new Colaborador();
        ColaboradorRequisicaoDTO dto = buildColaboradorDTO();

        EnderecoRequisicaoDTO enderecoViaCep = buildEnderecoDTO();
        when(viaCepClient.getEndereco("70200001")).thenReturn(enderecoViaCep);

        when(colaboradorRepository.findById(id)).thenReturn(Optional.of(colaboradorExistente));
        when(colaboradorRepository.cpfDuplicadoParaOutro(id, dto.cpf())).thenReturn(true);

        assertThrows(CpfDuplicadoException.class, () -> colaboradorService.atualizarPorId(id, dto));
    }


    @Test
    void deveLancarExcecaoEmailDuplicadoAoAtualizar() {
        Long id = 2L;

        Colaborador colaborador = new Colaborador();
        ColaboradorRequisicaoDTO dto = buildColaboradorDTO();

        EnderecoRequisicaoDTO enderecoViaCep = buildEnderecoDTO();
        when(viaCepClient.getEndereco("70200001")).thenReturn(enderecoViaCep);

        when(colaboradorRepository.findById(id)).thenReturn(Optional.of(colaborador));
        when(colaboradorRepository.cpfDuplicadoParaOutro(id, dto.cpf())).thenReturn(false);
        when(colaboradorRepository.emailDuplicadoParaOutro(id, dto.email())).thenReturn(true);

        assertThrows(EmailDuplicadoException.class, () -> colaboradorService.atualizarPorId(id, dto));
    }

    @Test
    void deveLancarEcecaoEnderecoInvalidoAoAtualizar() {
        Long id = 3L;
        Colaborador colaborador = new Colaborador(); // sem endereço
        ColaboradorRequisicaoDTO dto = buildColaboradorDTO();
        EnderecoRequisicaoDTO viaCep = buildEnderecoDTO();
        EnderecoColaborador endereco = new EnderecoColaborador();

        when(colaboradorRepository.findById(id)).thenReturn(Optional.of(colaborador));
        when(colaboradorRepository.cpfDuplicadoParaOutro(id, dto.cpf())).thenReturn(false);
        when(colaboradorRepository.emailDuplicadoParaOutro(id, dto.email())).thenReturn(false);
        when(viaCepClient.getEndereco("70200001")).thenReturn(viaCep);
        doNothing().when(enderecoMapper).atualizar(any(), eq(viaCep), eq(dto.endereco()), eq("70200001"));
        doNothing().when(colaboradorMapper).atualizarEntidade(eq(colaborador), eq(dto));

        assertDoesNotThrow(() -> colaboradorService.atualizarPorId(id, dto));
        verify(colaboradorRepository).save(colaborador);
    }

    @Test
    void deveAtualizarColaboradorComSucesso() {
        Long id = 4L;
        Colaborador colaborador = new Colaborador();
        EnderecoColaborador endereco = new EnderecoColaborador();
        colaborador.setEndereco(endereco);

        ColaboradorRequisicaoDTO dto = buildColaboradorDTO();
        EnderecoRequisicaoDTO viaCep = buildEnderecoDTO();

        when(colaboradorRepository.findById(id)).thenReturn(Optional.of(colaborador));
        when(colaboradorRepository.cpfDuplicadoParaOutro(id, dto.cpf())).thenReturn(false);
        when(colaboradorRepository.emailDuplicadoParaOutro(id, dto.email())).thenReturn(false);
        when(viaCepClient.getEndereco("70200001")).thenReturn(viaCep);

        doNothing().when(enderecoMapper).atualizar(endereco, viaCep, dto.endereco(), "70200001");
        doNothing().when(colaboradorMapper).atualizarEntidade(colaborador, dto);

        assertDoesNotThrow(() -> colaboradorService.atualizarPorId(id, dto));
        verify(colaboradorRepository).save(colaborador);
    }

    @Test
    void deveAtualizarParcialComSucesso() {
        Long id = 10L;

        // 🔧 Monta o endereço requisitado (DTO via ViaCep)
        EnderecoRequisicaoDTO enderecoViaCep = new EnderecoRequisicaoDTO(
                "70200-001", "Residencial", "SQN 204 Bloco A", "Asa Norte", "DF", "Distrito Federal", "Centro-Oeste"
        );

        // 🔧 Monta o DTO completo do colaborador
        ColaboradorAtualizacaoParcialDTO dto = new ColaboradorAtualizacaoParcialDTO(
                "Maicon Oliveira",
                "maicon.oliveira@email.com",
                "12345678901",
                "Desenvolvedor Back-End",
                "(61) 99999-1234",
                Date.valueOf("2024-07-15"),
                Date.valueOf("2025-07-15"),
                new EnderecoParcialDTO("70200-001", "Residencial")
        );

        // 🔧 Mocks das entidades
        Colaborador colaborador = new Colaborador();
        EnderecoColaborador endereco = new EnderecoColaborador();
        colaborador.setEndereco(endereco);

        // 🔧 Simula retorno dos mocks
        when(colaboradorRepository.findById(id)).thenReturn(Optional.of(colaborador));
        when(colaboradorRepository.cpfDuplicadoParaOutro(id, dto.cpf())).thenReturn(false);
        when(colaboradorRepository.emailDuplicadoParaOutro(id, dto.email())).thenReturn(false);
        when(viaCepClient.getEndereco("70200001")).thenReturn(enderecoViaCep);

        // 🧠 Simula atualização parcial real
        doAnswer(inv -> {
            Colaborador c = inv.getArgument(0);
            ColaboradorAtualizacaoParcialDTO d = inv.getArgument(1);
            c.setNome(d.nome());
            c.setEmail(d.email());
            c.setCpf(d.cpf());
            c.setCargo(d.cargo());
            c.setTelefone(d.telefone());
            c.setDataAdmissao(d.data_admissao());
            c.setDataDemissao(d.data_demissao());
            return null;
        }).when(colaboradorMapper).atualizarParcial(any(), any());

        doNothing().when(enderecoMapper).atualizarParcial(endereco, enderecoViaCep, dto.endereco(), "70200001");

        // 🧪 Executa e valida
        assertDoesNotThrow(() -> colaboradorService.atualizarParcial(id, dto));

        ArgumentCaptor<Colaborador> captor = ArgumentCaptor.forClass(Colaborador.class);
        verify(colaboradorRepository).save(captor.capture());

        Colaborador atualizado = captor.getValue();
        assertEquals("Maicon Oliveira", atualizado.getNome());
        assertEquals("12345678901", atualizado.getCpf());
        assertEquals("maicon.oliveira@email.com", atualizado.getEmail());
        assertEquals("Desenvolvedor Back-End", atualizado.getCargo());
        assertEquals("(61) 99999-1234", atualizado.getTelefone());
        assertEquals(Date.valueOf("2024-07-15"), atualizado.getDataAdmissao());
        assertEquals(Date.valueOf("2025-07-15"), atualizado.getDataDemissao());
        assertNotNull(atualizado.getEndereco());
    }

    @Test
    void deveBuscarTodosColaboradoresPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        Colaborador colaborador = new Colaborador();
        ColaboradorRespostaDTO resposta = new ColaboradorRespostaDTO(1L, "Maicon", "maicon@email.com", "123", "Dev", "61",Date.valueOf("2025-07-15"), null, null);
        Page<Colaborador> page = new PageImpl<>(List.of(colaborador));

        when(colaboradorRepository.findByStatusAtivoTrue(pageable)).thenReturn(page);
        when(colaboradorMapper.toRespostaDTO(colaborador)).thenReturn(resposta);

        Page<ColaboradorRespostaDTO> resultado = colaboradorService.buscarTodosColaboradoresPaginados(pageable);

        assertEquals(1, resultado.getContent().size());
        assertEquals("Maicon", resultado.getContent().get(0).nome());
    }

    @Test
    void deveBuscarColaboradoresInativos() {
        Pageable pageable = PageRequest.of(0, 10);
        Colaborador colaborador = new Colaborador();
        ColaboradorRespostaDTO resposta = new ColaboradorRespostaDTO(2L, "Inativo", "inativo@email.com", "321", "Tester", "62", Date.valueOf("2025-07-15"), null, null);
        Page<Colaborador> page = new PageImpl<>(List.of(colaborador));

        when(colaboradorRepository.findByStatusAtivoFalse(pageable)).thenReturn(page);
        when(colaboradorMapper.toRespostaDTO(colaborador)).thenReturn(resposta);

        Page<ColaboradorRespostaDTO> resultado = colaboradorService.buscarColaboradoresInativos(pageable);

        assertEquals(1, resultado.getTotalElements());
        assertEquals("Inativo", resultado.getContent().get(0).nome());
    }

    @Test
    void deveBuscarNovasContratacoesPaginadas() {
        Pageable pageable = PageRequest.of(0, 10);
        Date hoje = Date.valueOf(LocalDate.now());
        Date admissaoFutura = Date.valueOf(LocalDate.now().plusDays(1));
        Colaborador colaborador = new Colaborador();
        colaborador.setDataAdmissao(Date.valueOf(LocalDate.now().plusDays(1)));
        ColaboradorRespostaDTO resposta = new ColaboradorRespostaDTO(
                3L,
                "Novo",
                "novo@email.com",
                "999",
                "Analista",
                "63",
                admissaoFutura,
                null,
                null
        );
        Page<Colaborador> page = new PageImpl<>(List.of(colaborador));

        when(colaboradorRepository.findByDataAdmissaoGreaterThanEqual(LocalDate.now(), pageable)).thenReturn(page);
        when(colaboradorMapper.toRespostaDTO(colaborador)).thenReturn(resposta);

        Page<ColaboradorRespostaDTO> resultado = colaboradorService.buscarNovasContratacoesPaginadas(pageable);

        assertFalse(resultado.isEmpty());
        assertEquals("Novo", resultado.getContent().get(0).nome());
    }

    @Test
    void deveAtivarColaboradorComSucesso() {
        Long id = 5L;
        Colaborador colaborador = new Colaborador();
        colaborador.setStatusAtivo(false);

        when(colaboradorRepository.findById(id)).thenReturn(Optional.of(colaborador));

        assertDoesNotThrow(() -> colaboradorService.ativarColaborador(id));
        verify(colaboradorRepository).save(colaborador);
        assertTrue(colaborador.getStatusAtivo());
    }

    @Test
    void deveDeletarColaboradorPorIdComSucesso() {
        Long id = 6L;
        Colaborador colaborador = new Colaborador();

        when(entityManager.find(Colaborador.class, id)).thenReturn(colaborador);
        doNothing().when(entityManager).remove(colaborador);

        assertDoesNotThrow(() -> colaboradorService.deletarPorId(id));
        verify(entityManager).remove(colaborador);
    }

    @Test
    void deveLancarExcecaoAoDeletarColaboradorInexistente() {
        Long id = 99L;
        when(entityManager.find(Colaborador.class, id)).thenReturn(null);

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class, () -> colaboradorService.deletarPorId(id));
        assertEquals("Colaborador com ID 99 não encontrado.", ex.getMessage());
    }

}