package br.com.raroacademy.projetofinal.controller.colaborador;


import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorAtualizacaoParcialDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRespostaDTO;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.service.colaborador.ColaboradorService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/colaborador")
public class ColaboradorController {

    @Autowired
    private ColaboradorService service;

    @PostMapping
    public ResponseEntity<Map<String, String>> criar(@Valid @RequestBody  ColaboradorRequisicaoDTO dto) {
        service.salvarColaborador(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of("mensagem", "Colaborador criado com sucesso!")
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscaPorId(@PathVariable Long id) {
        ColaboradorRespostaDTO dto = service.buscarPorId(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<Page<ColaboradorRespostaDTO>> buscarTodosColaboradores(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable paginacao = PageRequest.of(page, size);
        Page<ColaboradorRespostaDTO> paginaResultado = service.buscarTodosColaboradoresPaginados(paginacao);

        return ResponseEntity.ok(paginaResultado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletarPorId(@PathVariable Long id) {
        service.deletarPorId(id);
        return ResponseEntity.ok(Map.of("mensagem", "Colaborador excluído com sucesso!"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> atualizar(@PathVariable Long id, @RequestBody @Valid ColaboradorRequisicaoDTO dto) {
        service.atualizarPorId(id, dto);
        return ResponseEntity.ok(Map.of("mensagem", "Colaborador atualizado com sucesso!"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, String>> atualizarParcial(@PathVariable Long id, @Valid @RequestBody ColaboradorAtualizacaoParcialDTO dto) {
        service.atualizarParcial(id, dto);
        return ResponseEntity.ok(Map.of("mensagem", "Atualização parcial concluída com sucesso!"));
    }

    @GetMapping("/inativos")
    public ResponseEntity<Page<ColaboradorRespostaDTO>> listarInativos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable paginacao = PageRequest.of(page, size);
        Page<ColaboradorRespostaDTO> paginaResultado =  service.buscarColaboradoresInativos(paginacao);
        return ResponseEntity.ok(paginaResultado);
    }

    @PatchMapping("/{id}/desativar")
    public ResponseEntity<Map<String, String>> desativar(@PathVariable Long id) {
        service.desativarColaborador(id);
        return ResponseEntity.ok(Map.of("mensagem", "Colaborador desativado com sucesso!"));
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<Map<String, String>> ativar(@PathVariable Long id) {
        service.ativarColaborador(id);
        return ResponseEntity.ok(Map.of("mensagem", "Colaborador reativado com sucesso!"));
    }

    @GetMapping("/novas-contratacoes")
    public ResponseEntity<Page<ColaboradorRespostaDTO>> buscarNovasContratacoes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable paginacao = PageRequest.of(page, size, Sort.by("dataAdmissao").ascending());

        Page<ColaboradorRespostaDTO> paginaResultado = service.buscarNovasContratacoesPaginadas(paginacao);

        return ResponseEntity.ok(paginaResultado);
    }

}