package br.com.raroacademy.projetofinal.controller.equipamento;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.raroacademy.projetofinal.dto.equipamento.CadastroEspecificacaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.CadastroTipoEquipamentoDTO;
import br.com.raroacademy.projetofinal.service.equipamento.TipoEquipamentoService;

@RestController
@RequestMapping("/tipo-equipamento")
public class TipoEquipamentoController {

	@Autowired
    private TipoEquipamentoService tipoEquipamentoService;

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody CadastroTipoEquipamentoDTO dto) {
        var novoTipoEquip = tipoEquipamentoService.criar(dto);
        return ResponseEntity.ok(novoTipoEquip);
    }
}