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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/alocacao")
@RequiredArgsConstructor
@Tag(name = "AlocacaoController", description = "Controlador para a alocação de equipamento para colaboradores")
@SecurityRequirement(name = ConfiguracaoSeguranca.SECURITY)
public class AlocacaoController {

    private final AlocacaoService alocacaoService;

    @GetMapping
    @Operation(summary = "Lista as movimentações paginadas", description = "Método para listar as movimentações de forma paginada")
    @ApiResponse(responseCode = "201", description = "Movimentação retornada com sucesso")
    @ApiResponse(responseCode = "400", description = "Movimentação não cadastrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<Page<AlocacaoRespostaDTO>> listarPaginado(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho
    ) {
        Pageable paginacao = PageRequest.of(pagina, tamanho);
        Page<AlocacaoRespostaDTO> paginaResultado = alocacaoService.listarTodas(paginacao);
        return ResponseEntity.ok(paginaResultado);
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
    @ApiResponse(responseCode = "400", description = "Equipamento já associado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> cadastrarPorColaboradorId(@Valid @RequestBody AlocacaoRequisicaoDTO dto) {
        alocacaoService.cadastraPorColaboradorID(dto);
        return ResponseEntity.ok("Movimentação cadastrada com sucesso");
    }

    @PutMapping("/{id}/data-envio")
    @Operation(summary = "Altera data de envio", description = "Método para alterar a data de envio de uma movimentação")
    @ApiResponse(responseCode = "200", description = "Movimentação alterada com sucesso")
    @ApiResponse(responseCode = "400", description = "Movimentação não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> atualizarDataEnvio(@PathVariable Long id, @Valid @RequestBody AlocacaoAtualizarDatasDTO dto) {
        alocacaoService.atualizaDataEnvio(id, dto);
        return ResponseEntity.ok("Data de envio alterada com sucesso");
    }

    @PutMapping("/{id}/data-entrega")
    @Operation(summary = "Altera data de entrega", description = "Método para alterar a data de entrega de uma movimentação")
    @ApiResponse(responseCode = "200", description = "Movimentação alterada com sucesso")
    @ApiResponse(responseCode = "400", description = "Movimentação não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> atualizarDataEntrega(@PathVariable Long id, @Valid @RequestBody AlocacaoAtualizarDatasDTO dto) {
        alocacaoService.atualizaDataEntrega(id, dto);
        return ResponseEntity.ok("Data de entrega alterada com sucesso");
    }

    @PutMapping("/{id}/data-devolucao")
    @Operation(summary = "Altera data de devolução", description = "Método para alterar a data de devolução de uma movimentação")
    @ApiResponse(responseCode = "200", description = "Movimentação alterada com sucesso")
    @ApiResponse(responseCode = "400", description = "Movimentação não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> atualizarDataDevolucao(@PathVariable Long id, @Valid @RequestBody AlocacaoAtualizarDatasDTO dto) {
        alocacaoService.atualizaDataDevolucao(id, dto);
        return ResponseEntity.ok("Data de devolução alterada com sucesso");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deleta uma movimentação", description = "Método para deletar uma movimentação")
    @ApiResponse(responseCode = "200", description = "Movimentação deletada com sucesso")
    @ApiResponse(responseCode = "400", description = "Movimentação não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> deletar(@PathVariable Long id) {
        alocacaoService.deletar(id);
        return ResponseEntity.ok("Movimentação excluída com sucesso");
    }
}
