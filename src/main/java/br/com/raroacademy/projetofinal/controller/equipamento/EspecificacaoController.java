package br.com.raroacademy.projetofinal.controller.equipamento;

import br.com.raroacademy.projetofinal.config.usuario.ConfiguracaoSeguranca;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.raroacademy.projetofinal.dto.equipamento.EspecificacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.EspecificacaoRespostaDTO;
import br.com.raroacademy.projetofinal.service.equipamento.EspecificacaoService;
import jakarta.validation.Valid;
	
@RestController
@RequestMapping("/especificacoes")
@Tag(name = "EspecificacaoController", description = "Controlador para as operações de CRUD das especificações de equipamento")
@SecurityRequirement(name = ConfiguracaoSeguranca.SECURITY)
public class EspecificacaoController {

	@Autowired
	private EspecificacaoService especificacaoService;

	@GetMapping("/{id}")
	@Operation(summary = "Busca uma especificação", description = "Método para retornar uma especificação do sistema")
	@ApiResponse(responseCode = "201", description = "Especificação retornada com sucesso")
	@ApiResponse(responseCode = "400", description = "Especificação não encontrada")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<EspecificacaoRespostaDTO> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(especificacaoService.buscarPorId(id));
	}

	@GetMapping
	@Operation(summary = "Lista as especificações de forma paginada", description = "Método para retornar as especificações do sistema com paginação")
	@ApiResponse(responseCode = "201", description = "Especificação retornada com sucesso")
	@ApiResponse(responseCode = "400", description = "Especificação não encontrada")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<Page<EspecificacaoRespostaDTO>> listarEspecificacoes(
		@RequestParam(defaultValue = "0") int pagina,
		@RequestParam(defaultValue = "10") int tamanho
		)
	{
		Pageable paginacao = PageRequest.of(pagina, tamanho);
		Page<EspecificacaoRespostaDTO> paginaResultado = especificacaoService.listarTodos(paginacao);
		return ResponseEntity.ok(paginaResultado);
	}

	@PostMapping
	@Operation(summary = "Cadastra uma especificação", description = "Método para cadastrar uma especificação no sistema")
	@ApiResponse(responseCode = "201", description = "Especificação cadastrada com sucesso")
	@ApiResponse(responseCode = "400", description = "Especificação já cadastrada")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<String> cadastrar(@Valid @RequestBody EspecificacaoRequisicaoDTO dto) {
		especificacaoService.criar(dto);
		return ResponseEntity.ok("Especificação cadastrada com sucesso!");
	}

	@PutMapping("/{id}")
	@Operation(summary = "Altera uma especificação", description = "Método para alterar uma especificação no sistema")
	@ApiResponse(responseCode = "201", description = "Especificação alterada com sucesso")
	@ApiResponse(responseCode = "400", description = "Especificação não encontrada")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<String> atualizar(@PathVariable Long id, @Valid @RequestBody EspecificacaoRequisicaoDTO dto) {
		especificacaoService.atualizar(id, dto);
		return ResponseEntity.ok("Especificação alterada com sucesso!");
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Deleta uma especificação", description = "Método para deletar uma especificação no sistema")
	@ApiResponse(responseCode = "201", description = "Especificação deletada com sucesso")
	@ApiResponse(responseCode = "400", description = "Especificação não encontrada")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<String> deletar(@PathVariable Long id) {
		especificacaoService.deletar(id);
		return ResponseEntity.ok("Especificação excluída com sucesso!");
	}
}