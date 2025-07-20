package br.com.raroacademy.projetofinal.repository.equipamento;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRespostaDTO;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import feign.Param;

public interface EspecificacaoRepository extends JpaRepository<Especificacao, Long> {

	boolean existsByDescricaoAndValor(String descricao, String valor);

	Optional<Especificacao> findByDescricaoIgnoreCaseAndValorIgnoreCase(String descricao, String valor);

}