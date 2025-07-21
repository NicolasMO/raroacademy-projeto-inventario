package br.com.raroacademy.projetofinal.controller.equipamento;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.raroacademy.projetofinal.config.usuario.ConfiguracaoSeguranca;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.AtualizarTipoEquipamentoEstoqueMinimoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRespostaDTO;
import br.com.raroacademy.projetofinal.service.equipamento.TipoEquipamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/tipos-equipamentos")
@Tag(name = "TipoEquipamentoController", description = "Controlador para as operações de CRUD do tipo do equipamento")
@SecurityRequirement(name = ConfiguracaoSeguranca.SECURITY)
public class TipoEquipamentoController {

	@Autowired
	private TipoEquipamentoService tipoEquipamentoService;

	@GetMapping("/{id}")
    @Operation(summary = "Busca um tipo de equipamento", description = "Método para retornar um tipo de equipamento do sistema")
    @ApiResponse(responseCode = "200", description = "Tipo retornado com sucesso")
    @ApiResponse(responseCode = "400", description = "Tipo não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<TipoEquipamentoRespostaDTO> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(tipoEquipamentoService.buscarPorId(id));
	}

	@GetMapping
    @Operation(summary = "Busca tipos de equipamento de forma paginada", description = "Método para retornar um tipo de equipamento do sistema com paginação")
    @ApiResponse(responseCode = "200", description = "Tipos retornados com sucesso")
    @ApiResponse(responseCode = "400", description = "Tipo não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<Page<TipoEquipamentoRespostaDTO>> listarTodos(@RequestParam(defaultValue = "0") int pagina,
			@RequestParam(defaultValue = "10") int tamanho) {
		Pageable paginacao = PageRequest.of(pagina, tamanho);
		return ResponseEntity.ok(tipoEquipamentoService.listarTodos(paginacao));
	}

	@PostMapping
    @Operation(summary = "Cadastra tipo de equipamento", description = "Método para cadastrar um tipo de equipamento no sistema")
    @ApiResponse(responseCode = "201", description = "Tipo cadastrado com sucesso")
    @ApiResponse(responseCode = "400", description = "Tipo já cadastrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<TipoEquipamentoRespostaDTO> cadastrar(@Valid @RequestBody TipoEquipamentoRequisicaoDTO dto) {
		TipoEquipamentoRespostaDTO criado = tipoEquipamentoService.criar(dto);
		return ResponseEntity.status(HttpStatus.CREATED).body(criado);
	}

	@PutMapping("/{id}")
    @Operation(summary = "Altera um tipo de equipamento", description = "Método para alterar um tipo de equipamento no sistema")
    @ApiResponse(responseCode = "201", description = "Tipo alterado com sucesso")
    @ApiResponse(responseCode = "400", description = "Tipo não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<TipoEquipamentoRespostaDTO> atualizar(@PathVariable Long id,
			@Valid @RequestBody TipoEquipamentoRequisicaoDTO dto) {
		TipoEquipamentoRespostaDTO atualizado = tipoEquipamentoService.atualizarTipoEquipamento(id, dto);
		return ResponseEntity.status(HttpStatus.CREATED).body(atualizado);
	}

	@PatchMapping("/{id}/estoque-minimo")
    @Operation(summary = "Altera o estoque mínimo de um tipo de equipamento", description = "Método para alterar o estoque mínimo de um tipo de equipamento no sistema")
    @ApiResponse(responseCode = "201", description = "Estoque mínimo alterado com sucesso")
    @ApiResponse(responseCode = "400", description = "Tipo não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<TipoEquipamentoRespostaDTO> atualizarEstoqueMinimo(@PathVariable Long id,
			@Valid @RequestBody AtualizarTipoEquipamentoEstoqueMinimoDTO dto) {
		TipoEquipamentoRespostaDTO atualizado = tipoEquipamentoService.atualizarEstoqueMinimo(id, dto);
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(atualizado);
	}

	@DeleteMapping("/{id}")
    @Operation(summary = "Deleta um tipo de equipamento", description = "Método para deletar um tipo de equipamento no sistema")
    @ApiResponse(responseCode = "200", description = "Tipo deletado com sucesso")
    @ApiResponse(responseCode = "400", description = "Tipo não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
	public ResponseEntity<String> deletar(@PathVariable Long id) {
		tipoEquipamentoService.deletar(id);
		return ResponseEntity.status(HttpStatus.NO_CONTENT).body("Tipo de equipamento deletado com sucesso");
	}

}