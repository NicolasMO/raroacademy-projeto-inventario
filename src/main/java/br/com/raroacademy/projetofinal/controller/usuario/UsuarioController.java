package br.com.raroacademy.projetofinal.controller.usuario;

import br.com.raroacademy.projetofinal.dto.usuario.EsqueciSenhaRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.usuario.RedefinirSenhaDTO;
import br.com.raroacademy.projetofinal.dto.usuario.UsuarioRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.usuario.UsuarioRespostaDTO;
import br.com.raroacademy.projetofinal.model.usuario.Usuario;
import br.com.raroacademy.projetofinal.service.usuario.UsuarioServico;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioServico usuarioServico;

    @Autowired
    public UsuarioController(UsuarioServico usuarioServico) {
        this.usuarioServico = usuarioServico;
    }

    @PostMapping
    public ResponseEntity<Usuario> criar(@RequestBody Usuario usuario) {
        Usuario novoUsuario = usuarioServico.criar(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoUsuario);
    }

    @PostMapping("/esqueci-senha")
    public ResponseEntity<String> esqueciSenha(@RequestBody EsqueciSenhaRequisicaoDTO dto) {
        usuarioServico.solicitarRecuperacaoSenha(dto.email());
        return ResponseEntity.ok("E-mail de recuperação enviado com sucesso.");
    }
    @PostMapping("/redefinir-senha")
    public ResponseEntity<String> redefinirSenha(@RequestBody RedefinirSenhaDTO dto) {
        usuarioServico.redefinirSenha(dto.token(), dto.novaSenha());
        return ResponseEntity.ok("Senha redefinida com sucesso.");
    }

    @GetMapping
    public ResponseEntity<List<UsuarioRespostaDTO>> listarTodos() {
        List<UsuarioRespostaDTO> usuarios = usuarioServico.listarTodos().stream()
                .map(usuario -> new UsuarioRespostaDTO(
                        (long) usuario.getId(),
                        usuario.getNome(),
                        usuario.getEmail()))
                .toList();

        return ResponseEntity.ok(usuarios);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioRespostaDTO> atualizar(
            @PathVariable Long id,
            @RequestBody UsuarioRequisicaoDTO dto) {

        Usuario usuarioAtualizado = usuarioServico.atualizar(id, dto);

        UsuarioRespostaDTO resposta = new UsuarioRespostaDTO(
                (long) usuarioAtualizado.getId(),
                usuarioAtualizado.getNome(),
                usuarioAtualizado.getEmail()
        );

        return ResponseEntity.ok(resposta);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        usuarioServico.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
