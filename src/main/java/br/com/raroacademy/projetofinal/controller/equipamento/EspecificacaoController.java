package br.com.raroacademy.projetofinal.controller.equipamento;

import java.net.URI;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.raroacademy.projetofinal.dto.equipamento.CadastroEspecificacaoDTO;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.service.equipamento.EspecificacaoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/especificacoes")
public class EspecificacaoController {

	@Autowired
    private EspecificacaoService especificacaoService;
	
	@GetMapping("/{id}")
	public ResponseEntity<Especificacao> buscarPorId(@PathVariable Long id) {
	    Especificacao especificacao = especificacaoService.buscarPorId(id);
	    return ResponseEntity.ok(especificacao);
	}
	
	@GetMapping
	public ResponseEntity<Page<Especificacao>> listarEspecificacoes(
	        @RequestParam(defaultValue = "0") int pagina,
	        @RequestParam(defaultValue = "10") int tamanho
			) 
	{
	    Pageable paginacao = PageRequest.of(pagina, tamanho);
	    Page<Especificacao> paginaResultado = especificacaoService.listarTodos(paginacao);
	    return ResponseEntity.ok(paginaResultado);
	}

    @PostMapping
    public ResponseEntity<?> cadastrar(@Valid @RequestBody CadastroEspecificacaoDTO dto) {
        var novaEspec = especificacaoService.criar(dto);
        URI locacao = URI.create("/especificacoes/" + novaEspec.getId());
        return ResponseEntity.created(locacao).build();
    }
}