package br.com.raroacademy.projetofinal.repository.alocacao;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoResumoProjection;
import br.com.raroacademy.projetofinal.model.alocacao.EquipamentoAlocado;

@Repository
public interface EquipamentoAlocadoRepository extends JpaRepository<EquipamentoAlocado, Long> {
	
	@Query(value = "SELECT COUNT(*) AS totalPrevisto, " +
		            "SUM(CASE WHEN devolvido = TRUE THEN 1 ELSE 0 END) AS totalEntregue, " +
		            "SUM(CASE WHEN devolvido = FALSE THEN 1 ELSE 0 END) AS totalPendente " +  // tiramos vírgula
		            "FROM alocacao_equipamento " +
		            "WHERE data_devolucao_prevista BETWEEN :inicio AND :fim", 
		    nativeQuery = true)
	EquipamentoAlocadoResumoProjection buscarResumoGeral(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

	@Query("SELECT " +
			"COUNT(ea) AS totalPrevisto, " +
			"SUM(CASE WHEN ea.devolvido = true THEN 1 ELSE 0 END) AS totalEntregue, " +
			"SUM(CASE WHEN ea.devolvido = false THEN 1 ELSE 0 END) AS totalPendente " +
			"FROM EquipamentoAlocado ea " +
			"WHERE ea.colaborador.id = :colaboradorId " + 
			"AND ea.dataDevolucaoPrevista BETWEEN :inicio AND :fim")
	EquipamentoAlocadoResumoProjection buscarResumoPorColaborador(@Param("colaboradorId") Long colaboradorId, @Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    Page<EquipamentoAlocado> findByDataDevolucaoPrevistaBetween(LocalDate inicio, LocalDate fim, Pageable pageable);
    
    Page<EquipamentoAlocado> findByColaboradorId(Long colaboradorId, Pageable pageable);

    Page<EquipamentoAlocado> findByColaboradorIdAndDataDevolucaoPrevistaBetween(Long colaboradorId, LocalDate inicio, LocalDate fim, Pageable pageable);

}
