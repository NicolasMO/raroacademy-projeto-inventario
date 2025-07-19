package br.com.raroacademy.projetofinal.controller.alocacao;

import java.time.LocalDate;

import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoConfirmacaoColaboradorDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoDevolucaoDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRecebimentoDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRelatorioDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRespostaDTO;
import br.com.raroacademy.projetofinal.service.alocacao.EquipamentoAlocadoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/alocacoes/equipamentos")
public class EquipamentoAlocadoController {

	@Autowired
	private EquipamentoAlocadoService equipamentoAlocadoService;

	@GetMapping
	public ResponseEntity<Page<EquipamentoAlocadoRespostaDTO>> listarTodos(@RequestParam(defaultValue = "0") int pagina,
			@RequestParam(defaultValue = "10") int tamanho, Pageable paginacao) {
		return ResponseEntity.ok(equipamentoAlocadoService.listarTodos(paginacao));
	}

	@GetMapping("/relatorio")
	public ResponseEntity<EquipamentoAlocadoRelatorioDTO> gerarRelatorioDeEquipamentosAlocados(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
			@RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "10") int tamanho,
			Pageable paginacao) {
		return ResponseEntity
				.ok(equipamentoAlocadoService.gerarRelatorioDeEquipamentosAlocados(inicio, fim, paginacao));
	}

	@GetMapping("/colaborador/{id}")
	public ResponseEntity<EquipamentoAlocadoRelatorioDTO> listarEquipamentosPorColaborador(@PathVariable Long id,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
			@RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "10") int tamanho,
			Pageable paginacao) {
		return ResponseEntity
				.ok(equipamentoAlocadoService.buscarEquipamentosPorColaborador(id, inicio, fim, paginacao));
	}

	@PutMapping("/confirmar-recebimento")
	public ResponseEntity<String> confirmarRecebimento(@RequestBody @Valid EquipamentoAlocadoRecebimentoDTO dto) {
		equipamentoAlocadoService.confirmarRecebimentoEquipamento(dto);
		return ResponseEntity.ok("Equipamento recebido com sucesso.");
	}

	@PutMapping("/{id}/confirmacao/colaborador")
	public ResponseEntity<EquipamentoAlocadoRespostaDTO> confirmarAlocacaoColaborador(
			@PathVariable Long id,
			@RequestBody @Valid AlocacaoConfirmacaoColaboradorDTO dto
	) {
		EquipamentoAlocadoRespostaDTO resposta = equipamentoAlocadoService.confirmarAlocacaoPorColaborador(id, dto);
		return ResponseEntity.ok(resposta);
	}

	@PutMapping("/{id}/devolucao/colaborador")
	public ResponseEntity<EquipamentoAlocadoRespostaDTO> registrarDevolucao(
			@PathVariable Long id,
			@RequestBody @Valid EquipamentoDevolucaoDTO dto
	) {
		EquipamentoAlocadoRespostaDTO resposta = equipamentoAlocadoService.registrarDevolucao(id, dto);
		return ResponseEntity.ok(resposta);
	}

}
