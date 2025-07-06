package br.com.raroacademy.projetofinal.repository.usuario;

import br.com.raroacademy.projetofinal.model.usuario.TokenRecuperacaoSenha;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TokenRecuperacaoSenhaRepositorio extends JpaRepository<TokenRecuperacaoSenha, Long> {
    Optional<TokenRecuperacaoSenha> buscarPorToken(String token);
}
