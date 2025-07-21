package br.com.raroacademy.projetofinal.controller.equipamento;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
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

import br.com.raroacademy.projetofinal.config.usuario.ConfiguracaoSeguranca;
import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRespostaDTO;
import br.com.raroacademy.projetofinal.service.equipamento.EspecificacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/especificacoes")
@Tag(name = "EspecificacaoController", description = "Controlador para as operações de CRUD das especificações de equipamento")
@SecurityRequirement(name = ConfiguracaoSeguranca.SECURITY)
public class EspecificacaoController {

	@Autowired
	private EspecificacaoService especificacaoService;

	@GetMapping
	@Operation(summary = "Lista as especificações de forma paginada", description = "Método para retornar as especificações do sistema com paginação")
	@ApiResponse(responseCode = "201", description = "Especificação retornada com sucesso")
	@ApiResponse(responseCode = "400", description = "Especificação não encontrada")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<Page<EspecificacaoRespostaDTO>> listarTodos(@RequestParam(defaultValue = "0") int pagina,
			@RequestParam(defaultValue = "10") int tamanho) {
		Pageable paginacao = PageRequest.of(pagina, tamanho);
		return ResponseEntity.ok(especificacaoService.listarTodos(paginacao));
	}

	@GetMapping("/{id}")
	@Operation(summary = "Busca uma especificação", description = "Método para retornar uma especificação do sistema")
	@ApiResponse(responseCode = "201", description = "Especificação retornada com sucesso")
	@ApiResponse(responseCode = "400", description = "Especificação não encontrada")
	@ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<EspecificacaoRespostaDTO> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(especificacaoService.buscarPorId(id));
	}

	@PostMapping
    @Operation(summary = "Cadastra uma especificação", description = "Método para cadastrar uma especificação no sistema")
    @ApiResponse(responseCode = "201", description = "Especificação cadastrada com sucesso")
    @ApiResponse(responseCode = "400", description = "Especificação já cadastrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<EspecificacaoRespostaDTO> cadastrar(@Valid @RequestBody EspecificacaoRequisicaoDTO dto) {
		EspecificacaoRespostaDTO criado = especificacaoService.criar(dto);
		return ResponseEntity.status(HttpStatus.CREATED).body(criado);
	}

	@PutMapping("/{id}")
    @Operation(summary = "Altera uma especificação", description = "Método para alterar uma especificação no sistema")
    @ApiResponse(responseCode = "201", description = "Especificação alterada com sucesso")
    @ApiResponse(responseCode = "400", description = "Especificação não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<EspecificacaoRespostaDTO> atualizar(@PathVariable Long id,
			@Valid @RequestBody EspecificacaoRequisicaoDTO dto) {
		return ResponseEntity.ok(especificacaoService.atualizar(id, dto));
	}

	@DeleteMapping("/{id}")
    @Operation(summary = "Deleta uma especificação", description = "Método para deletar uma especificação no sistema")
    @ApiResponse(responseCode = "201", description = "Especificação deletada com sucesso")
    @ApiResponse(responseCode = "400", description = "Especificação não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<String> deletar(@PathVariable Long id) {
		especificacaoService.deletar(id);
		return ResponseEntity.status(HttpStatus.NO_CONTENT).body("Especificação excluída com sucesso!");
	}

}