package br.com.raroacademy.projetofinal.controller.usuario;

import br.com.raroacademy.projetofinal.config.usuario.ConfiguracaoSeguranca;
import br.com.raroacademy.projetofinal.dto.usuario.LoginRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.usuario.LoginRespostaDTO;
import br.com.raroacademy.projetofinal.model.usuario.Usuario;
import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepository;
import br.com.raroacademy.projetofinal.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/autenticacao")
@Tag(name = "AutenticacaoController", description = "Controlador para as operações de login e logout")
@SecurityRequirement(name = ConfiguracaoSeguranca.SECURITY)
public class AutenticacaoController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder codificadorSenha;
    private final JwtService jwtService;

    public AutenticacaoController(
        UsuarioRepository usuarioRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.codificadorSenha = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    @Operation(summary = "Realiza o login", description = "Método para realizar o login do usuário")
    @ApiResponse(responseCode = "200", description = "Usuário logado com sucesso")
    @ApiResponse(responseCode = "400", description = "Email ou senha inválidos")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<LoginRespostaDTO> login(@RequestBody LoginRequisicaoDTO dadosLogin) {
        Optional<Usuario> usuarioOptional = usuarioRepository.findByEmail(dadosLogin.email());

        if (usuarioOptional.isEmpty() || !codificadorSenha.matches(dadosLogin.senha(), usuarioOptional.get().getSenha())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new LoginRespostaDTO("Email ou senha inválidos"));
        }

        Usuario usuario = usuarioOptional.get();

        if (!usuario.isAtivo()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new LoginRespostaDTO("Conta ainda não confirmada."));
        }

        String tokenJwt = jwtService.gerarToken(usuario.getEmail());

        return ResponseEntity.ok(new LoginRespostaDTO(tokenJwt));
    }

    @PostMapping("/logout")
    @Operation(summary = "Realiza o logout", description = "Método para realizar o logout")
    @ApiResponse(responseCode = "200", description = "Usuário deslogado com sucesso")
    @ApiResponse(responseCode = "400", description = "Usuário não autenticado")
    @ApiResponse(responseCode = "500", description = "Erro no servidor")
    public ResponseEntity<LoginRespostaDTO> fazerLogout(HttpServletRequest requisicao) throws ServletException {
        requisicao.logout();
        return ResponseEntity.ok(new LoginRespostaDTO("Logout realizado com sucesso."));
    }
}
