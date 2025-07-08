package br.com.raroacademy.projetofinal.controller.estoque;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.raroacademy.projetofinal.dto.estoque.EstoqueGeralRespostaDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.service.estoque.EstoqueService;

@RestController
@RequestMapping("/estoque")
public class EstoqueController {
	
	@Autowired
	private EstoqueService estoqueService;
	
	@GetMapping("/geral")
	public ResponseEntity<List<EstoqueGeralRespostaDTO>> listarEstoqueGeral(
			@RequestParam(required = false) String tipo,
			@RequestParam(required = false) List<STATUS_EQUIPAMENTO> status
		) 
	{
        List<EstoqueGeralRespostaDTO> estoque = estoqueService.obterEstoqueGeral(tipo, status);
        return ResponseEntity.ok(estoque);
    }
}
