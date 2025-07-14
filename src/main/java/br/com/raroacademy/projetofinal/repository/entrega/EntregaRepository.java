package br.com.raroacademy.projetofinal.repository.entrega;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import br.com.raroacademy.projetofinal.model.entregas.Entrega;
import br.com.raroacademy.projetofinal.model.entregas.EquipamentoEntrega;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;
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
	Page<Entrega> findEntregasComEquipamentosPendentes(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim, Pageable paginacao);
	
	@Query("SELECT DISTINCT e FROM Entrega e " +
		       "JOIN FETCH e.equipamentos eq " +
		       "JOIN FETCH eq.especificacoes espec " +
		       "WHERE e.dataPrevisaoEntrega BETWEEN :inicio AND :fim " +
		       "AND eq.entregue = true")
	Page<Entrega> findEntregasComEquipamentosEntregues(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim, Pageable paginacao);
	
	@Query("SELECT DISTINCT e FROM Entrega e " +
		       "JOIN FETCH e.equipamentos eq " +
		       "JOIN FETCH eq.tipoEquipamento " +
		       "JOIN FETCH eq.especificacoes " +
		       "WHERE e.dataPrevisaoEntrega BETWEEN :inicio AND :fim " +
		       "AND eq.entregue = false AND eq.tipoEquipamento = :tipo")
	Page<Entrega> findEntregasPorTipoEquipamento(@Param("tipo") TipoEquipamento tipo,
	                                             @Param("inicio") LocalDate inicio,
	                                             @Param("fim") LocalDate fim,
	                                             Pageable pageable);
	
	@Query("SELECT e FROM EquipamentoEntrega e WHERE e.id = :id")
    Optional<EquipamentoEntrega> buscarEquipamentoEntregaPorId(@Param("id") Long id);
	

	@Query("SELECT COUNT(eq) FROM EquipamentoEntrega eq " +
	       "WHERE eq.entrega.dataPrevisaoEntrega BETWEEN :inicio AND :fim " +
	       "AND eq.tipoEquipamento = :tipo")
	long contarTotalPorTipo(@Param("tipo") TipoEquipamento tipo,
	                        @Param("inicio") LocalDate inicio,
	                        @Param("fim") LocalDate fim);

	@Query("SELECT COUNT(eq) FROM EquipamentoEntrega eq " +
	       "WHERE eq.entrega.dataPrevisaoEntrega BETWEEN :inicio AND :fim " +
	       "AND eq.entregue = true AND eq.tipoEquipamento = :tipo")
	long contarEntreguesPorTipo(@Param("tipo") TipoEquipamento tipo,
	                            @Param("inicio") LocalDate inicio,
	                            @Param("fim") LocalDate fim);
	
	@Query("SELECT COUNT(equip) FROM EquipamentoEntrega equip WHERE equip.entrega.dataPrevisaoEntrega BETWEEN :inicio AND :fim")
	long contarTotalEquipamentosSolicitados(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
	
	@Query("SELECT COUNT(equip) FROM EquipamentoEntrega equip WHERE equip.entregue = true AND equip.entrega.dataPrevisaoEntrega BETWEEN :inicio AND :fim")
	long contarTotalEquipamentosEntregues(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

	
}