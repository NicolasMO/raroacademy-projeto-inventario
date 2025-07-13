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

@Repository
public interface EntregaRepository extends JpaRepository<Entrega, Long> {
	
	@Query("SELECT DISTINCT e FROM Entrega e "
			+ "LEFT JOIN FETCH e.equipamentos eq "
			+ "LEFT JOIN FETCH eq.especificacoes")
	List<Entrega> findAllComEquipamentosEEspecificacoes();

	@EntityGraph(attributePaths = {"equipamentos", "equipamentos.especificacoes"})
	@Query("SELECT e FROM Entrega e")
	Page<Entrega> findAllComEquipamentos(Pageable pageable);
	
	@EntityGraph(attributePaths = {"equipamentos", "equipamentos.especificacoes"})
    Page<Entrega> findAll(Pageable pageable);

	@EntityGraph(attributePaths = {"equipamentos", "equipamentos.tipoEquipamento", "equipamentos.especificacoes"})
	Page<Entrega> findByDataSolicitacaoBetween(LocalDate inicio, LocalDate fim, Pageable pageable);
}