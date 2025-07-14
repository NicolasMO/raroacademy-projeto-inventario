package br.com.raroacademy.projetofinal.controller.colaborador;

import br.com.raroacademy.projetofinal.config.usuario.ConfiguracaoSeguranca;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRespostaDTO;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.service.colaborador.ColaboradorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/colaborador")
@Tag(name = "ColaboradorController", description = "Controlador para as operações de CRUD do colaborador")
@SecurityRequirement(name = ConfiguracaoSeguranca.SECURITY)
public class ColaboradorController {

    @Autowired
    private ColaboradorService service;

    @PostMapping
    @Operation(summary = "Cadastra um colaborador", description = "Método para cadastrar um colaborador no sistema")
    @ApiResponse(responseCode = "201", description = "Colaborador cadastrado com sucesso")
    @ApiResponse(responseCode = "400", description = "Equipamento não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public void criar(@RequestBody ColaboradorRequisicaoDTO colaboradorRequisicaoDTO){
        service.salvarColaborador(colaboradorRequisicaoDTO);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retorna um colaborador", description = "Método para retornar os dados de um colaborador do sistema")
    @ApiResponse(responseCode = "201", description = "Colaborador retornado com sucesso")
    @ApiResponse(responseCode = "400", description = "Colaborador não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ColaboradorRespostaDTO buscaPorId(@PathVariable Long id){
        return service.buscarPorId(id);
    }

    @GetMapping
    @Operation(summary = "Retorna todos os colaboradores", description = "Método para retornar os dados dos colaboradores do sistema")
    @ApiResponse(responseCode = "201", description = "Colaboradores retornados com sucesso")
    @ApiResponse(responseCode = "400", description = "Colaboradores não encontrados")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public List<Colaborador> buscarTodosColaboradores(){
        return service.buscarTodosColaboradores();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deleta um colaborador", description = "Método para deletar os dados de um colaborador do sistema")
    @ApiResponse(responseCode = "201", description = "Colaborador excluído com sucesso")
    @ApiResponse(responseCode = "400", description = "Colaborador não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> deletarPorId(@PathVariable Long id) {
        service.deletarPorId(id);
        return ResponseEntity.ok("Colaborador excluído com sucesso!");
    }

}
