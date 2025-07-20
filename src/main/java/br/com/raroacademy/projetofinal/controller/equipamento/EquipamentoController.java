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

import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoAtualizarDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRespostaDTO;
import br.com.raroacademy.projetofinal.service.equipamento.EquipamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/equipamentos")
@RequiredArgsConstructor
@Tag(name = "EquipamentoController", description = "Controlador para as operações de CRUD do equipamento")
@SecurityRequirement(name = ConfiguracaoSeguranca.SECURITY)
public class EquipamentoController {

	@Autowired
    private final EquipamentoService equipamentoService;

    
    @GetMapping
    @Operation(summary = "Lista os equipamentos de forma paginada", description = "Método para retornar os equipamentos com paginação")
    @ApiResponse(responseCode = "201", description = "Equipamentos retornados com sucesso")
    @ApiResponse(responseCode = "400", description = "Equipamentos não encontrados")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<Page<EquipamentoRespostaDTO>> listarTodos(
    		@RequestParam(defaultValue = "0") int pagina,
    	    @RequestParam(defaultValue = "10") int tamanho,
    	    Pageable paginacao
    		) 
    {
        return ResponseEntity.ok(equipamentoService.listarTodos(paginacao));
    }
    
    @PostMapping
    @Operation(summary = "Cadastra os equipamentos", description = "Método para cadastrar os equipamentos")
    @ApiResponse(responseCode = "201", description = "Equipamento cadastrado com sucesso")
    @ApiResponse(responseCode = "400", description = "Equipamento já cadastrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<EquipamentoRespostaDTO> cadastrar(@Valid @RequestBody EquipamentoRequisicaoDTO dto) {
    	EquipamentoRespostaDTO criado = equipamentoService.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @GetMapping("/{numeroSerie}")
    @Operation(summary = "Busca um equipamento", description = "Método para retornar um equipamento do sistema")
    @ApiResponse(responseCode = "201", description = "Equipamento retornado com sucesso")
    @ApiResponse(responseCode = "400", description = "Equipamento não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<EquipamentoRespostaDTO> buscarPorNumeroSerie(@PathVariable String numeroSerie) {
        return ResponseEntity.ok(equipamentoService.buscarPorNumeroSerie(numeroSerie));
    }
    
    @PutMapping("/{numeroSerie}")
    @Operation(summary = "Altera um equipamento", description = "Método para alterar um equipamento do sistema")
    @ApiResponse(responseCode = "201", description = "Equipamento alterado com sucesso")
    @ApiResponse(responseCode = "400", description = "Equipamento não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<EquipamentoRespostaDTO> atualizar(@PathVariable String numeroSerie, @Valid @RequestBody EquipamentoAtualizarDTO dto) {
        return ResponseEntity.ok(equipamentoService.atualizarEquipamento(numeroSerie, dto));
    }
    
    @DeleteMapping("/{numeroSerie}")
    @Operation(summary = "Deleta um equipamento", description = "Método para deletar um equipamento do sistema")
    @ApiResponse(responseCode = "201", description = "Equipamento deletado com sucesso")
    @ApiResponse(responseCode = "400", description = "Equipamento não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> deletar(@PathVariable String numeroSerie) {
        equipamentoService.deletarEquipamento(numeroSerie);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body("Equipamento excluído com sucesso!");
    }

}
