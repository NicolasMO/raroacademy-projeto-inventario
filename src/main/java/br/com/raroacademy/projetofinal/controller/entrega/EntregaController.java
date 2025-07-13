package br.com.raroacademy.projetofinal.controller.entrega;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.raroacademy.projetofinal.dto.entrega.EntregaRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.entrega.EntregaRespostaDTO;
import br.com.raroacademy.projetofinal.dto.entrega.EntregaRespostaPaginaDTO;
import br.com.raroacademy.projetofinal.service.entrega.EntregaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/entregas")
public class EntregaController {

    @Autowired
    private EntregaService entregaService;

    @PostMapping
    public ResponseEntity<String> criarEntrega(@RequestBody @Valid EntregaRequisicaoDTO dto) {
        entregaService.solicitarEntrega(dto);
        return ResponseEntity.ok("Entrega solicitada com sucesso!");
    }
    
    @GetMapping("/periodo")
    public ResponseEntity<Page<EntregaRespostaDTO>> listarEntregasPorPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @PageableDefault(size = 10, sort = "dataSolicitacao", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<EntregaRespostaDTO> resultado = entregaService.listarEntregasPorPeriodo(inicio, fim, pageable);
        return ResponseEntity.ok(resultado);
    }
    
    @GetMapping("/previsao")
    public EntregaRespostaPaginaDTO listar(
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
            ) 
    {     
        Pageable pageable = PageRequest.of(page, size);
        return entregaService.listarPrevisaoEntrega(inicio, fim, pageable);
    }
    
    @GetMapping("/previsao/tipo")
    public ResponseEntity<EntregaRespostaPaginaDTO> listarPorTipoEPeriodo(
            @RequestParam("tipo") String tipoEquipamento,
            @RequestParam("inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam("fim") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            Pageable paginacao
            ) 
    {    
        EntregaRespostaPaginaDTO resposta = entregaService.listarPrevisaoEntregaPorTipo(tipoEquipamento, inicio, fim, paginacao);
        return ResponseEntity.ok(resposta);
    }

}
