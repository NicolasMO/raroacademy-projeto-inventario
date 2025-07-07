package br.com.raroacademy.projetofinal.controller.equipamento;

import java.net.URI;

import org.springframework.beans.factory.annotation.Autowired;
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

import br.com.raroacademy.projetofinal.dto.equipamento.CadastroTipoEquipamentoDTO;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;
import br.com.raroacademy.projetofinal.service.equipamento.TipoEquipamentoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/tipos-equipamentos")
public class TipoEquipamentoController {

	@Autowired
    private TipoEquipamentoService tipoEquipamentoService;
	
	@GetMapping("/{id}")
    public ResponseEntity<TipoEquipamento> buscarPorId(@PathVariable Long id) {
        TipoEquipamento tipo = tipoEquipamentoService.buscarPorId(id);
        return ResponseEntity.ok(tipo);
    }
	
	@GetMapping
    public ResponseEntity<Page<TipoEquipamento>> listarPaginado(
        @RequestParam(defaultValue = "0") int pagina,
        @RequestParam(defaultValue = "10") int tamanho
		) 
	{
        Pageable paginacao = PageRequest.of(pagina, tamanho);
        Page<TipoEquipamento> paginaResultado = tipoEquipamentoService.listarPaginado(paginacao);
        return ResponseEntity.ok(paginaResultado);
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@Valid @RequestBody CadastroTipoEquipamentoDTO dto) {
        var novoTipoEquip = tipoEquipamentoService.criar(dto);
        URI locacao = URI.create("/tipos-equipamentos/" + novoTipoEquip.getId());
        return ResponseEntity.created(locacao).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        tipoEquipamentoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
    
}