package br.com.raroacademy.projetofinal.controller.alocacao;

import br.com.raroacademy.projetofinal.config.usuario.ConfiguracaoSeguranca;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoAtualizarDatasDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRespostaDTO;
import br.com.raroacademy.projetofinal.service.alocacao.AlocacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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

@RestController
@RequestMapping("/alocacao")
@RequiredArgsConstructor
@Tag(name = "AlocacaoController", description = "Controlador para a alocação de equipamento para colaboradores")
@SecurityRequirement(name = ConfiguracaoSeguranca.SECURITY)
public class AlocacaoController {

    private final AlocacaoService alocacaoService;

    @GetMapping
    @Operation(summary = "Lista as movimentações paginadas", description = "Método para listar as movimentações de forma paginada")
    @ApiResponse(responseCode = "201", description = "Movimentações retornadas com sucesso")
    @ApiResponse(responseCode = "400", description = "Nenhuma movimentação cadastrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<Page<AlocacaoRespostaDTO>> listarPaginado(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho,
            Pageable paginacao
    ) {
        return ResponseEntity.ok(alocacaoService.listarTodas(paginacao));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma movimentação", description = "Método para retornar uma movimentação")
    @ApiResponse(responseCode = "201", description = "Movimentação retornada com sucesso")
    @ApiResponse(responseCode = "400", description = "Movimentação não cadastrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<AlocacaoRespostaDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(alocacaoService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cadastra a alocação", description = "Método para alocar um equipamento para um colaborador")
    @ApiResponse(responseCode = "201", description = "Movimentação criada com sucesso")
    @ApiResponse(responseCode = "400", description = "Equipamento já alocado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<AlocacaoRespostaDTO> cadastrar(@Valid @RequestBody AlocacaoRequisicaoDTO dto) {
        return ResponseEntity.ok(alocacaoService.cadastrar(dto));
    }

    @PutMapping("/{id}/data-envio")
    @Operation(summary = "Altera data de envio", description = "Método para alterar a data de envio de uma movimentação")
    @ApiResponse(responseCode = "200", description = "Movimentação alterada com sucesso")
    @ApiResponse(responseCode = "400", description = "Movimentação não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<AlocacaoRespostaDTO> atualizarDataEnvio(@PathVariable Long id, @Valid @RequestBody AlocacaoAtualizarDatasDTO dto) {

        return ResponseEntity.ok(alocacaoService.atualizaDataEnvio(id, dto));
    }

    @PutMapping("/{id}/data-entrega")
    @Operation(summary = "Altera data de entrega", description = "Método para alterar a data de entrega de uma movimentação")
    @ApiResponse(responseCode = "200", description = "Movimentação alterada com sucesso")
    @ApiResponse(responseCode = "400", description = "Movimentação não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<AlocacaoRespostaDTO> atualizarDataEntrega(@PathVariable Long id, @Valid @RequestBody AlocacaoAtualizarDatasDTO dto) {
        return ResponseEntity.ok(alocacaoService.atualizaDataEntrega(id, dto));
    }

    @PutMapping("/{id}/data-devolucao")
    @Operation(summary = "Altera data de devolução", description = "Método para alterar a data de devolução de uma movimentação")
    @ApiResponse(responseCode = "200", description = "Movimentação alterada com sucesso")
    @ApiResponse(responseCode = "400", description = "Movimentação não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<AlocacaoRespostaDTO> atualizarDataDevolucao(@PathVariable Long id, @Valid @RequestBody AlocacaoAtualizarDatasDTO dto) {
        return ResponseEntity.ok(alocacaoService.atualizaDataDevolucao(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deleta uma movimentação", description = "Método para deletar uma movimentação")
    @ApiResponse(responseCode = "200", description = "Movimentação deletada com sucesso")
    @ApiResponse(responseCode = "400", description = "Movimentação não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> deletar(@PathVariable Long id) {
        alocacaoService.deletar(id);
        return ResponseEntity.ok("Alocação excluída com sucesso");
    }
}
