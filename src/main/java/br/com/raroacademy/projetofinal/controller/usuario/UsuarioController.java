package br.com.raroacademy.projetofinal.controller.usuario;

import br.com.raroacademy.projetofinal.dto.usuario.*;
import br.com.raroacademy.projetofinal.model.usuario.Usuario;
import br.com.raroacademy.projetofinal.service.usuario.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Autowired
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<UsuarioRespostaDTO> criar(@Valid @RequestBody UsuarioRequisicaoDTO dto) {
        Usuario novoUsuario = usuarioService.criarDTO(dto);
        UsuarioRespostaDTO resposta = new UsuarioRespostaDTO(novoUsuario);
        return ResponseEntity.created(URI.create("/usuarios/" + novoUsuario.getId())).body(resposta);
    }

    @GetMapping("/confirmar")
    public ResponseEntity<String> confirmarCadastro(@RequestParam String token) {
        usuarioService.confirmarCadastro(token);
        return ResponseEntity.ok("Cadastro confirmado com sucesso.");
    }

    @PostMapping("/esqueci-senha")
    public ResponseEntity<String> esqueciSenha(@Valid @RequestBody EsqueciSenhaRequisicaoDTO dto) {
        usuarioService.solicitarRecuperacaoSenha(dto.email());
        return ResponseEntity.ok("E-mail de recuperação enviado com sucesso.");
    }

    @PostMapping("/redefinir-senha")
    public ResponseEntity<String> redefinirSenha(@Valid @RequestBody RedefinirSenhaDTO dto) {
        usuarioService.redefinirSenha(dto.token(), dto.novaSenha());
        return ResponseEntity.ok("Senha redefinida com sucesso.");
    }

    @GetMapping
    public ResponseEntity<List<UsuarioRespostaDTO>> listarTodos() {
        List<UsuarioRespostaDTO> usuarios = usuarioService.listarTodos().stream().map(UsuarioRespostaDTO::new).collect(Collectors.toList());

        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioRespostaDTO> buscarPorId(@PathVariable Long id) {
        Usuario usuario = usuarioService.buscarPorId(id);
        return ResponseEntity.ok(new UsuarioRespostaDTO(usuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioRespostaDTO> atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequisicaoDTO dto) {
        Usuario atualizado = usuarioService.atualizar(id, dto);
        return ResponseEntity.ok(new UsuarioRespostaDTO(atualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletar(@PathVariable Long id) {
        usuarioService.deletar(id);
        return ResponseEntity.ok("Usuário excluído com sucesso.");
    }
    @PostMapping("/reenvio-confirmacao")
    public ResponseEntity<String> reenviarConfirmacao(@Valid @RequestBody ReenvioConfirmacaoDTO dto) {
        usuarioService.reenviarConfirmacaoCadastro(dto.email());
        return ResponseEntity.ok("Novo e-mail de confirmação enviado com sucesso.");
    }
}
