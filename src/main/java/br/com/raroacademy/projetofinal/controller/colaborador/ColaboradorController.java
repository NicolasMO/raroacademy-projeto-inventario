package br.com.raroacademy.projetofinal.controller.colaborador;


import br.com.raroacademy.projetofinal.config.usuario.ConfiguracaoSeguranca;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorAtualizacaoParcialDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRespostaDTO;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.service.colaborador.ColaboradorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/colaborador")
@Tag(name = "ColaboradorController", description = "Controlador para operações CRUD com colaborador")
@SecurityRequirement(name = ConfiguracaoSeguranca.SECURITY)
public class ColaboradorController {

    @Autowired
    private ColaboradorService service;

    @PostMapping
    @Operation(summary = "Cadastra um colaborador", description = "Método para cadastrar um colaborador")
    @ApiResponse(responseCode = "201", description = "Colaboradaor criado com sucesso!")
    @ApiResponse(responseCode = "400", description = "Colaborador já cadastrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<Map<String, String>> criar(@Valid @RequestBody  ColaboradorRequisicaoDTO dto) {
        service.salvarColaborador(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of("mensagem", "Colaborador criado com sucesso!")
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um colaborador", description = "Método para retornar os dados de uma colaborador")
    @ApiResponse(responseCode = "201", description = "Colaborador retornado com sucesso")
    @ApiResponse(responseCode = "400", description = "Colaborador não cadastrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<?> buscaPorId(@PathVariable Long id) {
        ColaboradorRespostaDTO dto = service.buscarPorId(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    @Operation(summary = "Lista os colaboradores", description = "Método para listar os colaboradores de forma paginada")
    @ApiResponse(responseCode = "201", description = "Colaboradores retornados com sucesso")
    @ApiResponse(responseCode = "400", description = "Nenhum colaborador cadastrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<Page<ColaboradorRespostaDTO>> buscarTodosColaboradores(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable paginacao = PageRequest.of(page, size);
        Page<ColaboradorRespostaDTO> paginaResultado = service.buscarTodosColaboradoresPaginados(paginacao);

        return ResponseEntity.ok(paginaResultado);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deleta um colaborador", description = "Método para deletar um colaborador específico")
    @ApiResponse(responseCode = "200", description = "Colaborador excluído com sucesso!")
    @ApiResponse(responseCode = "400", description = "Colaborador não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<Map<String, String>> deletarPorId(@PathVariable Long id) {
        service.deletarPorId(id);
        return ResponseEntity.ok(Map.of("mensagem", "Colaborador excluído com sucesso!"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Altera um colaborador", description = "Método para alterar os dados de um colaborador")
    @ApiResponse(responseCode = "200", description = "Colaborador atualizado com sucesso!")
    @ApiResponse(responseCode = "400", description = "Colaborador não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<Map<String, String>> atualizar(@PathVariable Long id, @RequestBody @Valid ColaboradorRequisicaoDTO dto) {
        service.atualizarPorId(id, dto);
        return ResponseEntity.ok(Map.of("mensagem", "Colaborador atualizado com sucesso!"));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Altera parcialmente um colaborador", description = "Método para alterar uma informação de um colaborador")
    @ApiResponse(responseCode = "200", description = "Atualização parcial concluída com sucesso!")
    @ApiResponse(responseCode = "400", description = "Colaborador não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<Map<String, String>> atualizarParcial(@PathVariable Long id, @Valid @RequestBody ColaboradorAtualizacaoParcialDTO dto) {
        service.atualizarParcial(id, dto);
        return ResponseEntity.ok(Map.of("mensagem", "Atualização parcial concluída com sucesso!"));
    }

    @GetMapping("/inativos")
    @Operation(summary = "Lista os inativos", description = "Método para listar os colaboradores inativos de forma paginada")
    @ApiResponse(responseCode = "201", description = "Colaboradores retornados com sucesso")
    @ApiResponse(responseCode = "400", description = "Nenhum colaborador inativado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<Page<ColaboradorRespostaDTO>> listarInativos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable paginacao = PageRequest.of(page, size);
        Page<ColaboradorRespostaDTO> paginaResultado =  service.buscarColaboradoresInativos(paginacao);
        return ResponseEntity.ok(paginaResultado);
    }

    @PatchMapping("/{id}/desativar")
    @Operation(summary = "Desativa um colaborador", description = "Método para desativar um colaborador da empresa")
    @ApiResponse(responseCode = "200", description = "Colaborador desativado com sucesso!")
    @ApiResponse(responseCode = "400", description = "Colaborador não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<Map<String, String>> desativar(@PathVariable Long id) {
        service.desativarColaborador(id);
        return ResponseEntity.ok(Map.of("mensagem", "Colaborador desativado com sucesso!"));
    }

    @PatchMapping("/{id}/ativar")
    @Operation(summary = "Ativa um colaborador", description = "Método para reativar um colaborador da empresa")
    @ApiResponse(responseCode = "200", description = "Colaborador reativado com sucesso!")
    @ApiResponse(responseCode = "400", description = "Colaborador não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<Map<String, String>> ativar(@PathVariable Long id) {
        service.ativarColaborador(id);
        return ResponseEntity.ok(Map.of("mensagem", "Colaborador reativado com sucesso!"));
    }

    @GetMapping("/novas-contratacoes")
    @Operation(summary = "Lista os colaboradores novos", description = "Método para listar os colaboradores que serão admitidos na empresa")
    @ApiResponse(responseCode = "201", description = "Novos colaboradores retornados com sucesso")
    @ApiResponse(responseCode = "400", description = "Nenhum colaborador novo")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<Page<ColaboradorRespostaDTO>> buscarNovasContratacoes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable paginacao = PageRequest.of(page, size, Sort.by("dataAdmissao").ascending());

        Page<ColaboradorRespostaDTO> paginaResultado = service.buscarNovasContratacoesPaginadas(paginacao);

        return ResponseEntity.ok(paginaResultado);
    }

}