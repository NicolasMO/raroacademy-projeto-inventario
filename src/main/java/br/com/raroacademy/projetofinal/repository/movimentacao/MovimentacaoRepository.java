package br.com.raroacademy.projetofinal.repository.movimentacao;

import br.com.raroacademy.projetofinal.model.movimentacao.Movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {
}
