package br.com.raroacademy.projetofinal.controller.movimentacao;

import br.com.raroacademy.projetofinal.dto.movimentacao.*;
import br.com.raroacademy.projetofinal.service.movimentacao.MovimentacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/movimentacao")
@RequiredArgsConstructor
public class MovimentacaoController {

    private final MovimentacaoService movimentacaoService;

    @GetMapping
    public ResponseEntity<Page<MovimentacaoRespostaDTO>> listarPaginado(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho
    ) {
        Pageable paginacao = PageRequest.of(pagina, tamanho);
        Page<MovimentacaoRespostaDTO> paginaResultado = movimentacaoService.listarTodas(paginacao);
        return ResponseEntity.ok(paginaResultado);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimentacaoRespostaDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(movimentacaoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<String> cadastrar(@Valid @RequestBody MovimentacaoRequisicaoDTO dto) {
        movimentacaoService.criar(dto);
        return ResponseEntity.ok("Movimentação cadastrada com sucesso");
    }

    @PutMapping("/{id}/data-envio")
    public ResponseEntity<String> atualizarDataEnvio(@PathVariable Long id, @Valid @RequestBody MovimentacaoAtualizarEnvioDTO dto) {
        movimentacaoService.atualizaDataEnvio(id, dto);
        return ResponseEntity.ok("Data de envio alterada com sucesso");
    }

    @PutMapping("/{id}/data-entrega")
    public ResponseEntity<String> atualizarDataEntrega(@PathVariable Long id, @Valid @RequestBody MovimentacaoAtualizarEntregaDTO dto) {
        movimentacaoService.atualizaDataEntrega(id, dto);
        return ResponseEntity.ok("Data de entrega alterada com sucesso");
    }

    @PutMapping("/{id}/data-devolucao")
    public ResponseEntity<String> atualizarDataDevolucao(@PathVariable Long id, @Valid @RequestBody MovimentacaoAtualizarDevolucaoDTO dto) {
        movimentacaoService.atualizaDataDevolucao(id, dto);
        return ResponseEntity.ok("Data de devolução alterada com sucesso");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletar(@PathVariable Long id) {
        movimentacaoService.deletar(id);
        return ResponseEntity.ok("Movimentação excluída com sucesso");
    }
}
