package br.com.raroacademy.projetofinal.controller.equipamento;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.raroacademy.projetofinal.dto.equipamento.CadastroEspecificacaoDTO;
import br.com.raroacademy.projetofinal.service.equipamento.EspecificacaoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/especificacoes")
public class EspecificacaoController {

	@Autowired
    private EspecificacaoService especificacaoService;

    @PostMapping
    public ResponseEntity<?> cadastrar(@Valid @RequestBody CadastroEspecificacaoDTO dto) {
        var novaEspec = especificacaoService.criar(dto);
        return ResponseEntity.ok(novaEspec);
    }
}