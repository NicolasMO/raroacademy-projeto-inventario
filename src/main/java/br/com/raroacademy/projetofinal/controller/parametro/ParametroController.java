package br.com.raroacademy.projetofinal.controller.parametro;

import br.com.raroacademy.projetofinal.config.usuario.ConfiguracaoSeguranca;
import br.com.raroacademy.projetofinal.dto.parametro.ParametroDTO;
import br.com.raroacademy.projetofinal.model.parametro.Parametro;
import br.com.raroacademy.projetofinal.service.parametro.ParametroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parametros")
@Tag(name = "ParametroController", description = "Controlador para operações CRUD de parâmetros de equipamentos (Tempo médio de entrega, taxa média de defeito, etc.)")
@SecurityRequirement(name = ConfiguracaoSeguranca.SECURITY)
public class ParametroController {

    @Autowired
    private ParametroService parametroService;

    @PostMapping
    @Operation(summary = "Cadastra o parâmetro", description = "Método para cadastrar um parâmetro")
    @ApiResponse(responseCode = "201", description = "Parâmetro criado com sucesso.")
    @ApiResponse(responseCode = "400", description = "Parâmetro já criado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> criar(@Valid @RequestBody ParametroDTO dto) {
        parametroService.criar(dto);
        return ResponseEntity.ok("Parâmetro criado com sucesso.");
    }

    @GetMapping
    @Operation(summary = "Lista os parâmetros", description = "Método para listar os parâmetros dos equipamentos")
    @ApiResponse(responseCode = "200", description = "Parâmetros retornados com sucesso")
    @ApiResponse(responseCode = "400", description = "Nenhum parâmetro cadastrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<List<Parametro>> listar() {
        return ResponseEntity.ok(parametroService.listar());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Altera um parâmetro", description = "Método para alterar as informações de um parâmetro")
    @ApiResponse(responseCode = "201", description = "Parâmetro atualizado com sucesso.")
    @ApiResponse(responseCode = "400", description = "Parâmetro não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> atualizar(@PathVariable Long id, @Valid @RequestBody ParametroDTO dto) {
        parametroService.atualizar(id, dto);
        return ResponseEntity.ok("Parâmetro atualizado com sucesso.");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deleta parâmetro", description = "Método para deletar um parâmetro")
    @ApiResponse(responseCode = "200", description = "Parâmetro removido com sucesso.")
    @ApiResponse(responseCode = "400", description = "Parâmetro não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> deletar(@PathVariable Long id) {
        parametroService.deletar(id);
        return ResponseEntity.ok("Parâmetro removido com sucesso.");
    }
}
