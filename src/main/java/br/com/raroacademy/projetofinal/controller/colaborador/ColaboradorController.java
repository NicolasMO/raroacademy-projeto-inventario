package br.com.raroacademy.projetofinal.controller.colaborador;

import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorAtualizacaoParcialDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRespostaDTO;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.service.colaborador.ColaboradorService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/colaborador")
public class ColaboradorController {

    @Autowired
    private ColaboradorService service;

    @PostMapping
    public void criar(@RequestBody @Valid ColaboradorRequisicaoDTO colaboradorRequisicaoDTO){
        service.salvarColaborador(colaboradorRequisicaoDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ColaboradorRespostaDTO> buscaPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping
    public ResponseEntity<Page<ColaboradorRespostaDTO>> buscarTodosColaboradores() {
        return ResponseEntity.ok(service.buscarTodosColaboradoresPaginados());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletarPorId( @PathVariable Long id) {
        service.deletarPorId(id);
        return ResponseEntity.ok("Colaborador excluído com sucesso!");
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> atualizar( @PathVariable Long id, @RequestBody @Valid ColaboradorRequisicaoDTO dto ) {
        service.atualizarPorId(id, dto);
        return ResponseEntity.ok("Colaborador atualizado com sucesso!");
    }

    @PatchMapping("/{id}")
    public ResponseEntity<String> atualizarParcial(  @PathVariable Long id,@Valid @RequestBody ColaboradorAtualizacaoParcialDTO dto) {
        service.atualizarParcial(id, dto);
        return ResponseEntity.ok("Colaborador atualizado parcialmente!");
    }

    @GetMapping("/inativos")
    public ResponseEntity<Page<ColaboradorRespostaDTO>> listarInativos() {
        return ResponseEntity.ok(service.buscarColaboradoresInativos());
    }

}
