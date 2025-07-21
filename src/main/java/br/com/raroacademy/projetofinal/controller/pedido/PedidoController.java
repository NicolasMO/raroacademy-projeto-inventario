package br.com.raroacademy.projetofinal.controller.pedido;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.raroacademy.projetofinal.config.usuario.ConfiguracaoSeguranca;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.pedido.PedidoConfirmarEquipamentoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.PedidoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.PedidoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.pedido.PedidoRespostaPaginaDTO;
import br.com.raroacademy.projetofinal.service.pedido.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/pedidos")
@Tag(name = "PedidoController", description = "Controlador para pedidos de novos equipamentos para a Raro")
@SecurityRequirement(name = ConfiguracaoSeguranca.SECURITY)
public class PedidoController {

	@Autowired
	private PedidoService pedidoService;

	@GetMapping("/{id}")
	@Operation(summary = "Busca um pedido", description = "Método para retornar um pedido")
	@ApiResponse(responseCode = "201", description = "Pedido retornado com sucesso")
	@ApiResponse(responseCode = "400", description = "Pedido não cadastrado")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<PedidoRespostaDTO> buscarPorId(@PathVariable Long id) {
		PedidoRespostaDTO resposta = pedidoService.buscarPorId(id);
		return ResponseEntity.ok(resposta);
	}

	@PostMapping
	@Operation(summary = "Cadastra um pedido", description = "Método para pedir novo equipamento")
	@ApiResponse(responseCode = "201", description = "Pedido criado com sucesso")
	@ApiResponse(responseCode = "400", description = "Equipamento já pedido")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<PedidoRespostaDTO> criarEntrega(@RequestBody @Valid PedidoRequisicaoDTO dto) {
		PedidoRespostaDTO resposta = pedidoService.solicitarPedido(dto);
		return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
	}

	@GetMapping("/periodo")
	@Operation(summary = "Lista pedidos", description = "Método para retornar pedidos dentro de um período de tempo")
	@ApiResponse(responseCode = "201", description = "Pedidos retornados com sucesso")
	@ApiResponse(responseCode = "400", description = "Nenhum pedido no período")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<PedidoRespostaPaginaDTO> listarEntregasPorPeriodo(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
			@RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "10") int tamanho) {
		Pageable paginacao = PageRequest.of(pagina, tamanho);
		return ResponseEntity.ok(pedidoService.listarPedidosPorPeriodo(inicio, fim, paginacao));
	}

	@GetMapping("/previsao/pendente")
	@Operation(summary = "Lista pedidos pendentes", description = "Método para retornar pedidos que ainda estão para chegar")
	@ApiResponse(responseCode = "201", description = "Pedidos retornados com sucesso")
	@ApiResponse(responseCode = "400", description = "Nenhum pedido para chegar")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<PedidoRespostaPaginaDTO> listarPendentesPorDataPrevisaoEntrega(@RequestParam LocalDate inicio,
			@RequestParam LocalDate fim, @RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "10") int tamanho) {
		Pageable paginacao = PageRequest.of(pagina, tamanho);
		return ResponseEntity.ok(pedidoService.listarPrevisaoPedidosPendente(inicio, fim, paginacao));
	}

	@GetMapping("/entregues")
	@Operation(summary = "Lista pedidos entregues", description = "Método para retornar pedidos que já foram entregues para a Raro")
	@ApiResponse(responseCode = "201", description = "Pedidos retornados com sucesso")
	@ApiResponse(responseCode = "400", description = "Nenhum pedido entregue")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<PedidoRespostaPaginaDTO> listarEntregues(
			@RequestParam("inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam("fim") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
			@RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "10") int tamanho) {
		Pageable paginacao = PageRequest.of(pagina, tamanho);
		return ResponseEntity.ok(pedidoService.listarEquipamentosEntregues(inicio, fim, paginacao));
	}

	@PatchMapping("/confirmar-equipamento")
	@Operation(summary = "Confirma entrega", description = "Método para confirmar a entrega do equipamento")
	@ApiResponse(responseCode = "201", description = "Recebimento confirmado com sucesso")
	@ApiResponse(responseCode = "400", description = "Nenhum pedido para o equipamento")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<EquipamentoRespostaDTO> confirmarEntregaEquipamento(
			@RequestBody @Valid PedidoConfirmarEquipamentoDTO dto) {
		return ResponseEntity.ok(pedidoService.confirmarEquipamento(dto));
	}

}
