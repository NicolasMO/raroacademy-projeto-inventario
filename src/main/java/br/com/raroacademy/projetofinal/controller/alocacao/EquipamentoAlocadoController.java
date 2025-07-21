package br.com.raroacademy.projetofinal.controller.alocacao;

import java.time.LocalDate;

import br.com.raroacademy.projetofinal.config.usuario.ConfiguracaoSeguranca;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoConfirmacaoColaboradorDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoDevolucaoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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

import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoConfirmacaoColaboradorDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRecebimentoDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRelatorioDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoDevolucaoDTO;
import br.com.raroacademy.projetofinal.service.alocacao.EquipamentoAlocadoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/alocacao/equipamentos")
@Tag(name = "EquipamentoAlocadoController", description = "Controlador para pedidos de novos equipamentos para a Raro")
@SecurityRequirement(name = ConfiguracaoSeguranca.SECURITY)
public class EquipamentoAlocadoController {

	@Autowired
	private EquipamentoAlocadoService equipamentoAlocadoService;

	@GetMapping
	@Operation(summary = "Lista alocações", description = "Método para retornar as alocações de forma paginada")
	@ApiResponse(responseCode = "201", description = "Alocações retornadas com sucesso")
	@ApiResponse(responseCode = "400", description = "Nenhuma alocação encontrada")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<Page<EquipamentoAlocadoRespostaDTO>> listarTodos(@RequestParam(defaultValue = "0") int pagina,
			@RequestParam(defaultValue = "10") int tamanho, Pageable paginacao) {
		return ResponseEntity.ok(equipamentoAlocadoService.listarTodos(paginacao));
	}

	@GetMapping("/relatorio")
	@Operation(summary = "Gera relatório", description = "Método para gerar um relatório sobre os equipamentos alocados em um período")
	@ApiResponse(responseCode = "201", description = "Relatório gerado com sucesso")
	@ApiResponse(responseCode = "400", description = "Nenhuma alocação nesse período")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<EquipamentoAlocadoRelatorioDTO> gerarRelatorioDeEquipamentosAlocados(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
			@RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "10") int tamanho,
			Pageable paginacao) {
		return ResponseEntity
				.ok(equipamentoAlocadoService.gerarRelatorioDeEquipamentosAlocados(inicio, fim, paginacao));
	}

	@GetMapping("/colaborador/{id}")
	@Operation(summary = "Busca certas alocações", description = "Método para listar alocações por colaborador")
	@ApiResponse(responseCode = "201", description = "Alocações retornadas com sucesso")
	@ApiResponse(responseCode = "400", description = "Nenhuma alocação para este colaborador")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<EquipamentoAlocadoRelatorioDTO> listarEquipamentosPorColaborador(@PathVariable Long id,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
			@RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "10") int tamanho,
			Pageable paginacao) {
		return ResponseEntity
				.ok(equipamentoAlocadoService.buscarEquipamentosPorColaborador(id, inicio, fim, paginacao));
	}

	@PutMapping("/confirmar-recebimento")
	@Operation(summary = "Confirma recebimento", description = "Método para confirmar o recebimento de um equipamento devolvido")
	@ApiResponse(responseCode = "201", description = "Confirmação realizada com sucesso")
	@ApiResponse(responseCode = "400", description = "Nenhuma devolução para o equipamento")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<String> confirmarRecebimento(@RequestBody @Valid EquipamentoAlocadoRecebimentoDTO dto) {
		equipamentoAlocadoService.confirmarRecebimentoEquipamento(dto);
		return ResponseEntity.ok("Equipamento recebido com sucesso.");
	}

	@PutMapping("/{id}/confirmacao/colaborador")
	@Operation(summary = "Confirma alocação", description = "Método para confirmar a alocação para um colaborador")
	@ApiResponse(responseCode = "201", description = "Alocação confirmada com sucesso")
	@ApiResponse(responseCode = "400", description = "Nenhuma alocação para este colaborador")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<EquipamentoAlocadoRespostaDTO> confirmarAlocacaoColaborador(@PathVariable Long id,
			@RequestBody @Valid AlocacaoConfirmacaoColaboradorDTO dto) {
		EquipamentoAlocadoRespostaDTO resposta = equipamentoAlocadoService.confirmarAlocacaoPorColaborador(id, dto);
		return ResponseEntity.ok(resposta);
	}

	@PutMapping("/{id}/devolucao/colaborador")
	@Operation(summary = "Registra devolução", description = "Método para registrar uma devolução")
	@ApiResponse(responseCode = "201", description = "Devolução cadastrada com sucesso")
	@ApiResponse(responseCode = "400", description = "Devolução não cadastrada")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<EquipamentoAlocadoRespostaDTO> registrarDevolucao(@PathVariable Long id,
			@RequestBody @Valid EquipamentoDevolucaoDTO dto) {
		EquipamentoAlocadoRespostaDTO resposta = equipamentoAlocadoService.registrarDevolucao(id, dto);
		return ResponseEntity.ok(resposta);
	}

}
