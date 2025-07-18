package br.com.raroacademy.projetofinal.controller.alocacao;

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

import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoAtualizarDatasDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRespostaDTO;
import br.com.raroacademy.projetofinal.service.alocacao.AlocacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/alocacao")
@RequiredArgsConstructor
public class AlocacaoController {

    private final AlocacaoService alocacaoService;

    @GetMapping
    public ResponseEntity<Page<AlocacaoRespostaDTO>> listarPaginado(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho,
            Pageable paginacao
    ) {
        return ResponseEntity.ok(alocacaoService.listarTodas(paginacao));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlocacaoRespostaDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(alocacaoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<AlocacaoRespostaDTO> cadastrar(@Valid @RequestBody AlocacaoRequisicaoDTO dto) {
        return ResponseEntity.ok(alocacaoService.cadastrar(dto));
    }

    @PutMapping("/{id}/data-envio")
    public ResponseEntity<AlocacaoRespostaDTO> atualizarDataEnvio(@PathVariable Long id, @Valid @RequestBody AlocacaoAtualizarDatasDTO dto) {
        
        return ResponseEntity.ok(alocacaoService.atualizaDataEnvio(id, dto));
    }

    @PutMapping("/{id}/data-entrega")
    public ResponseEntity<AlocacaoRespostaDTO> atualizarDataEntrega(@PathVariable Long id, @Valid @RequestBody AlocacaoAtualizarDatasDTO dto) {
        return ResponseEntity.ok(alocacaoService.atualizaDataEntrega(id, dto));
    }

    @PutMapping("/{id}/data-devolucao")
    public ResponseEntity<AlocacaoRespostaDTO> atualizarDataDevolucao(@PathVariable Long id, @Valid @RequestBody AlocacaoAtualizarDatasDTO dto) {
        return ResponseEntity.ok(alocacaoService.atualizaDataDevolucao(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletar(@PathVariable Long id) {
        alocacaoService.deletar(id);
        return ResponseEntity.ok("Alocação excluída com sucesso");
    }
}
