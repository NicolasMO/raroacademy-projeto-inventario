package br.com.raroacademy.projetofinal.repository.entrega;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import br.com.raroacademy.projetofinal.model.entregas.Entrega;
import feign.Param;

@Repository
public interface EntregaRepository extends JpaRepository<Entrega, Long> {
	
	@EntityGraph(attributePaths = {"equipamentos", "equipamentos.especificacoes"})
    Page<Entrega> findAll(Pageable pageable);

	@EntityGraph(attributePaths = {"equipamentos", "equipamentos.tipoEquipamento", "equipamentos.especificacoes"})
	Page<Entrega> findByDataSolicitacaoBetween(LocalDate inicio, LocalDate fim, Pageable pageable);
	
	@Query("SELECT DISTINCT e FROM Entrega e " +
		       "JOIN FETCH e.equipamentos eq " +
		       "JOIN FETCH eq.especificacoes espec " +
		       "WHERE e.dataPrevisaoEntrega BETWEEN :inicio AND :fim " +
		       "AND eq.entregue = false")
	List<Entrega> findEntregasComEquipamentosPendentes(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

}