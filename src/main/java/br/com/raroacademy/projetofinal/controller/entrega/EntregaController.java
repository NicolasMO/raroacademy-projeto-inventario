package br.com.raroacademy.projetofinal.controller.entrega;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.raroacademy.projetofinal.dto.entrega.EntregaConfirmarEquipamentoDTO;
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
    
    @GetMapping("/{id}")
    public ResponseEntity<EntregaRespostaDTO> buscarPorId(@PathVariable Long id) {
        EntregaRespostaDTO resposta = entregaService.buscarPorId(id);
        return ResponseEntity.ok(resposta);
    }

    @PostMapping
    public ResponseEntity<String> criarEntrega(@RequestBody @Valid EntregaRequisicaoDTO dto) {
        entregaService.solicitarEntrega(dto);
        return ResponseEntity.ok("Entrega solicitada com sucesso!");
    }
    
    /*
     * 	Lista entregas que tiveram data de solicitação entre determinado periodo
     */
    @GetMapping("/periodo")
    public ResponseEntity<EntregaRespostaPaginaDTO> listarEntregasPorPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
            ) 
    {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "dataSolicitacao"));
        EntregaRespostaPaginaDTO resposta = entregaService.listarEntregasPorPeriodo(inicio, fim, pageable);
        return ResponseEntity.ok(resposta);
    }
    
    
    /*
     * 	Lista os equipamentos que tem previsão de entrega entre determinado periodo
     */
    @GetMapping("/previsao/pendente")
    public ResponseEntity<EntregaRespostaPaginaDTO> listarPendentesPorDataPrevisaoEntrega(
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
            ) 
    {     
        Pageable pageable = PageRequest.of(page, size);
        EntregaRespostaPaginaDTO resposta = entregaService.listarPrevisaoEntregaPendente(inicio, fim, pageable);
        return ResponseEntity.ok(resposta);
    }
    
    /*
     * 	Lista os equipamentos que tem previsão de entrega entre determinado periodo
     *  e tipo de equipamento já existente em banco
     */
    @GetMapping("/previsao/pendente/tipo")
    public ResponseEntity<EntregaRespostaPaginaDTO> listarPendentesPorTipoEPeriodo(
            @RequestParam("tipoEquipamento") String tipoEquipamento,
            @RequestParam("inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam("fim") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            Pageable paginacao
            ) 
    {    
    	System.out.println(tipoEquipamento);
        EntregaRespostaPaginaDTO resposta = entregaService.listarPrevisaaoEntregaPendentePorTipo(tipoEquipamento, inicio, fim, paginacao);
        return ResponseEntity.ok(resposta);
    }
    
    /*
     * 	Lista os equipamentos que tem previsão de entrega entre determinado periodo
     *	e seus equipamentos já chegaram
     */
    @GetMapping("/entregues")
    public ResponseEntity<EntregaRespostaPaginaDTO> listarEntregues(
        @RequestParam("inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
        @RequestParam("fim") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
        Pageable paginacao
        ) 
    {
        EntregaRespostaPaginaDTO resposta = entregaService.listarEquipamentosEntregues(inicio, fim, paginacao);
        return ResponseEntity.ok(resposta);
    }

    /*
     * Confirmar entrega de equipamento, populando estoque
     */
    @PatchMapping("/confirmar-equipamento")
    public ResponseEntity<String> confirmarEntregaEquipamento(@RequestBody @Valid EntregaConfirmarEquipamentoDTO dto) {
        entregaService.confirmarEquipamento(dto);
        return ResponseEntity.ok("Equipamento entregue e registrado no estoque.");
    }


}
