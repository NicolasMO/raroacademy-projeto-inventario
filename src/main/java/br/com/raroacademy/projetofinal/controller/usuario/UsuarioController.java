package br.com.raroacademy.projetofinal.controller.usuario;

import br.com.raroacademy.projetofinal.config.usuario.ConfiguracaoSeguranca;
import br.com.raroacademy.projetofinal.dto.usuario.*;
import br.com.raroacademy.projetofinal.model.usuario.Usuario;
import br.com.raroacademy.projetofinal.service.usuario.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "UsuarioController", description = "Controlador para as operações de CRUD do usuário e para login")
@SecurityRequirement(name = ConfiguracaoSeguranca.SECURITY)
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Autowired
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    @Operation(summary = "Cadastra um usuário", description = "Método para cadastrar um usuário no sistema")
    @ApiResponse(responseCode = "201", description = "Usuário cadastrado com sucesso")
    @ApiResponse(responseCode = "400", description = "Usuário já cadastrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<UsuarioRespostaDTO> criar(@Valid @RequestBody UsuarioRequisicaoDTO dto) {
        Usuario novoUsuario = usuarioService.criarDTO(dto);
        UsuarioRespostaDTO resposta = new UsuarioRespostaDTO(novoUsuario);
        return ResponseEntity.created(URI.create("/usuarios/" + novoUsuario.getId())).body(resposta);
    }

    @GetMapping("/confirmar")
    @Operation(summary = "Confirma o cadastro do usuário", description = "Método para confirmar o cadastro do usuário no sistema")
    @ApiResponse(responseCode = "200", description = "Cadastro confirmado")
    @ApiResponse(responseCode = "400", description = "Link já utilizado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> confirmarCadastro(@RequestParam String token) {
        usuarioService.confirmarCadastro(token);
        return ResponseEntity.ok("Cadastro confirmado com sucesso.");
    }

    @PostMapping("/esqueci-senha")
    @Operation(summary = "Envia o e-mail de recuperação de senha", description = "Método para enviar um e-mail de recuperação de senha quando o usuário solicitar")
    @ApiResponse(responseCode = "201", description = "E-mail enviado com sucesso")
    @ApiResponse(responseCode = "400", description = "E-mail não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> esqueciSenha(@Valid @RequestBody EsqueciSenhaRequisicaoDTO dto) {
        usuarioService.solicitarRecuperacaoSenha(dto.email());
        return ResponseEntity.ok("E-mail de recuperação enviado com sucesso.");
    }

    @PostMapping("/redefinir-senha")
    @Operation(summary = "Altera a senha", description = "Método para concluir a troca da senha")
    @ApiResponse(responseCode = "201", description = "Senha redefinida")
    @ApiResponse(responseCode = "400", description = "Solicitação não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> redefinirSenha(@Valid @RequestBody RedefinirSenhaDTO dto) {
        usuarioService.redefinirSenha(dto.token(), dto.novaSenha());
        return ResponseEntity.ok("Senha redefinida com sucesso.");
    }

    @GetMapping
    @Operation(summary = "Lista os usuários", description = "Método para retornar todos os usuários cadastrados")
    @ApiResponse(responseCode = "200", description = "Usuários retornados")
    @ApiResponse(responseCode = "400", description = "Tabela não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<List<UsuarioRespostaDTO>> listarTodos() {
        List<UsuarioRespostaDTO> usuarios = usuarioService.listarTodos().stream().map(UsuarioRespostaDTO::new).collect(Collectors.toList());

        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um usuário", description = "Método para retornar os dados de um usuário")
    @ApiResponse(responseCode = "200", description = "Usuário retornado")
    @ApiResponse(responseCode = "400", description = "Usuário não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<UsuarioRespostaDTO> buscarPorId(@PathVariable Long id) {
        Usuario usuario = usuarioService.buscarPorId(id);
        return ResponseEntity.ok(new UsuarioRespostaDTO(usuario));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Altera um usuário", description = "Método para alterar os dados de um usuário")
    @ApiResponse(responseCode = "201", description = "Usuário alterado")
    @ApiResponse(responseCode = "400", description = "Usuário não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<UsuarioRespostaDTO> atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequisicaoDTO dto) {
        Usuario atualizado = usuarioService.atualizar(id, dto);
        return ResponseEntity.ok(new UsuarioRespostaDTO(atualizado));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deleta um usuário", description = "Método para deletar um usuário")
    @ApiResponse(responseCode = "200", description = "Usuário deletado")
    @ApiResponse(responseCode = "400", description = "Usuário não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> deletar(@PathVariable Long id) {
        usuarioService.deletar(id);
        return ResponseEntity.ok("Usuário excluído com sucesso.");
    }
    @PostMapping("/reenvio-confirmacao")
    @Operation(summary = "Reenvia e-mail de confirmação", description = "Método para reenviar e-mail para confirmação de cadastro")
    @ApiResponse(responseCode = "201", description = "Novo e-mail de confirmação enviado com sucesso.")
    @ApiResponse(responseCode = "400", description = "E-mail já confirmado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<String> reenviarConfirmacao(@Valid @RequestBody ReenvioConfirmacaoDTO dto) {
        usuarioService.reenviarConfirmacaoCadastro(dto.email());
        return ResponseEntity.ok("Novo e-mail de confirmação enviado com sucesso.");
    }
}
