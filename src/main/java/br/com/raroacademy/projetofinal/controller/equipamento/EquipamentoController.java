package br.com.raroacademy.projetofinal.controller.equipamento;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.raroacademy.projetofinal.dto.equipamento.CadastroEquipamentoDTO;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.service.equipamento.EquipamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/equipamentos")
@RequiredArgsConstructor
public class EquipamentoController {

    private final EquipamentoService equipamentoService;

    @GetMapping("/{numeroSerie}")
    public ResponseEntity<Equipamento> buscarPorNumeroSerie(@PathVariable String numeroSerie) {
        Equipamento equipamento = equipamentoService.buscarPorNumeroSerie(numeroSerie);
        return ResponseEntity.ok(equipamento);
    }
    
    @GetMapping
    public ResponseEntity<Page<Equipamento>> listarPaginado(
    		@RequestParam(defaultValue = "0") int pagina,
    	    @RequestParam(defaultValue = "10") int tamanho
    		) 
    {
    	Pageable paginacao = PageRequest.of(pagina, tamanho);
        Page<Equipamento> paginaResultado = equipamentoService.listarPaginado(paginacao);
        return ResponseEntity.ok(paginaResultado);
    }
    
    @PostMapping
    public ResponseEntity<Equipamento> cadastrar(@Valid @RequestBody CadastroEquipamentoDTO dto) {
        Equipamento novo = equipamentoService.criar(dto);
        URI locacao = URI.create("/equipamentos/" + novo.getNumeroSerie());
        return ResponseEntity.created(locacao).build();
    }
    
    @DeleteMapping("/{numeroSerie}")
    public ResponseEntity<Void> deletar(@PathVariable String numeroSerie) {
        equipamentoService.deletar(numeroSerie);
        return ResponseEntity.noContent().build();
    }
}
