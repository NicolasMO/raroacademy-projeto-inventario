package br.com.raroacademy.projetofinal;

import br.com.raroacademy.projetofinal.dto.equipamento.EquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;
import br.com.raroacademy.projetofinal.service.equipamento.EquipamentoService;
import br.com.raroacademy.projetofinal.service.equipamento.TipoEquipamentoService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class ProjetofinalApplicationTests {

	private EquipamentoService equipamentoService;

	private EquipamentoRepository equipamentoRepository;

	private TipoEquipamentoService tipoEquipamentoService;

	private TipoEquipamentoRepository tipoEquipamentoRepository;

	@Test
	void deveCadastrarUsuarioComSucesso() {

	}

	@Test
	void deveCadastrarTipoEquipamentoComSucesso() {
		TipoEquipamentoRequisicaoDTO dto = new TipoEquipamentoRequisicaoDTO(
				"Notebook",
				5,
				20
		);

		tipoEquipamentoService.criar(dto);

		List<TipoEquipamento> encontrado = tipoEquipamentoRepository.findAll();
		assertEquals(1, encontrado.size());
		assertEquals("Notebook", encontrado.get(0).getNome());
	}

	@Test
	void deveCadastrarEquipamentoComSucesso() {
		List<Long> especificacoes = new ArrayList<>();
		especificacoes.add(3L);

		LocalDate aquisicao = LocalDate.of(2022, Month.SEPTEMBER, 1);

		EquipamentoRequisicaoDTO dto = new EquipamentoRequisicaoDTO(
				"SG001",
				"Galaxy S20",
				"Samsung",
				aquisicao,
				2L,
				especificacoes
		);
	}

}
