package br.com.raroacademy.projetofinal.service.colaborador;

import br.com.raroacademy.projetofinal.TestMocks;
import br.com.raroacademy.projetofinal.client.ViaCepClient;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorAtualizacaoParcialDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRespostaDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.EnderecoRequisicaoDTO;
import br.com.raroacademy.projetofinal.mapper.colaborador.ColaboradorMapper;
import br.com.raroacademy.projetofinal.mapper.colaborador.EnderecoMapper;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.repository.colaborador.ColaboradorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ColaboradorServiceTests {

    @Mock
    private ColaboradorRepository colaboradorRepository;

    @Mock
    private ViaCepClient viaCepClient;

    @Mock
    private ColaboradorMapper colaboradorMapper;

    @Mock
    private EnderecoMapper enderecoMapper;

    @InjectMocks
    private ColaboradorService colaboradorService;

    @BeforeEach
    void setup() {

    }

    @Test
    void deveCadastrarColaborador() {
        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaborador();
        Colaborador colaborador = TestMocks.novoColaborador();
        EnderecoRequisicaoDTO enderecoRequisicaoDTO = TestMocks.enderecoRequisicaoDTO();

        when(viaCepClient.getEndereco(anyString()))
                .thenReturn(enderecoRequisicaoDTO);

        when(colaboradorRepository.save(any()))
                .thenReturn(colaborador);

        colaboradorService.salvarColaborador(requisicaoDTO);

        verify(viaCepClient).getEndereco(anyString());
        verify(colaboradorRepository).save(any());
    }

    @Test
    void deveBuscarPorId() {
        Colaborador colaborador = TestMocks.novoColaborador();
        ColaboradorRespostaDTO respostaDTO = TestMocks.novaRespostaDTO();

        when(colaboradorRepository.findById(1L)).thenReturn(Optional.of(colaborador));
        when(colaboradorMapper.toRespostaDTO(colaborador))
                .thenReturn(respostaDTO);

        ColaboradorRespostaDTO resposta = colaboradorService.buscarPorId(1L);

        assertEquals(respostaDTO.nome(), resposta.nome());
    }

    @Test
    void deveRetornarTodosColaboradoresPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        Colaborador colaborador = TestMocks.novoColaborador();
        ColaboradorRespostaDTO respostaDTO = TestMocks.novaRespostaDTO();
        Page<Colaborador> page = new PageImpl<>(List.of(colaborador));

        when(colaboradorRepository.findByStatusAtivoTrue(pageable))
                .thenReturn(page);
        when(colaboradorMapper.toRespostaDTO(colaborador))
                .thenReturn(respostaDTO);

        Page<ColaboradorRespostaDTO> resultado = colaboradorService.buscarTodosColaboradoresPaginados(pageable);

        assertEquals(1, resultado.getContent().size());

    }

    @Test
    void deveAtualizarColaboradorPorId() {
        Colaborador colaborador = TestMocks.novoColaborador();
        ColaboradorRequisicaoDTO requisicaoDTO = TestMocks.novaRequisicaoColaboradorAtualizado();
        EnderecoRequisicaoDTO enderecoRequisicaoDTO = TestMocks.enderecoRequisicaoDTO();

        when(colaboradorRepository.findById(1L)).thenReturn(Optional.of(colaborador));
        when(viaCepClient.getEndereco(anyString()))
                .thenReturn(enderecoRequisicaoDTO);
        doNothing().when(enderecoMapper)
                .atualizar(any(),any(),any(),anyString());
        doNothing().when(colaboradorMapper)
                .atualizarEntidade(any(), any());
        when(colaboradorRepository.save(any())).thenReturn(colaborador);

        colaboradorService.atualizarPorId(1L, requisicaoDTO);

        verify(colaboradorRepository).save(any());
    }

    @Test
    void deveAtualizarColaboradorParcialmentePorId() {
        Colaborador colaborador = TestMocks.novoColaborador();
        ColaboradorAtualizacaoParcialDTO respostaDTO = TestMocks.novaRequisicaoAtualizaParcial();
        EnderecoRequisicaoDTO requisicaoDTO = TestMocks.enderecoRequisicaoDTO();

        when(colaboradorRepository.findById(1L)).thenReturn(Optional.of(colaborador));
        doNothing().when(colaboradorMapper).atualizarParcial(any(), any());
        when(viaCepClient.getEndereco(anyString()))
                .thenReturn(requisicaoDTO);
        doNothing().when(enderecoMapper).atualizarParcial(any(), any(), any(), anyString());
        when(colaboradorRepository.save(any()))
                .thenReturn(colaborador);

        colaboradorService.atualizarParcial(1L, respostaDTO);

        verify(colaboradorRepository).save(any());
    }

    @Test
    void deveDesativarColaborador() {
        Colaborador colaborador = TestMocks.novoColaborador();
        colaborador.setStatusAtivo(true);
        when(colaboradorRepository.findById(1L)).thenReturn(Optional.of(colaborador));
        when(colaboradorRepository.save(any())).thenReturn(colaborador);

        colaboradorService.desativarColaborador(1L);

        assertFalse(colaborador.getStatusAtivo());
    }

    @Test
    void deveAtivarColaborador() {
        Colaborador colaborador = TestMocks.novoColaborador();
        colaborador.setStatusAtivo(false);
        when(colaboradorRepository.findById(1L)).thenReturn(Optional.of(colaborador));
        when(colaboradorRepository.save(any())).thenReturn(colaborador);

        colaboradorService.ativarColaborador(1L);

        assertTrue(colaborador.getStatusAtivo());
    }

    @Test
    void deveRetornarTodosColaboradoresInativados() {
        Pageable pageable = PageRequest.of(0, 10);
        Colaborador inativo = TestMocks.novoColaborador();
        inativo.setStatusAtivo(false);
        Page<Colaborador> page = new PageImpl<>(List.of(inativo));

        when(colaboradorRepository.findByStatusAtivoFalse(pageable)).thenReturn(page);

        Page<ColaboradorRespostaDTO> resultado = colaboradorService.buscarColaboradoresInativos(pageable);

        assertEquals(1, resultado.getContent().size());

    }
}
