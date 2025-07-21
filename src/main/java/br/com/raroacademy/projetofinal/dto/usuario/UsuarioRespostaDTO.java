package br.com.raroacademy.projetofinal.dto.usuario;

import br.com.raroacademy.projetofinal.model.usuario.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO para responder ao cadastrado do usuário")
public record UsuarioRespostaDTO(
        @Schema(description = "Identificador do cadastro do usuário")
        Long id,
        @Schema(description = "Nome do usuário cadastrado")
        String nome,
        @Schema(description = "E-mail do usuário cadastrado")
        String email
) {

    public UsuarioRespostaDTO(Usuario usuario) {
        this((long) usuario.getId(), usuario.getNome(), usuario.getEmail());
    }
}
