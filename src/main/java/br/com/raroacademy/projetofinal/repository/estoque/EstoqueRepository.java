package br.com.raroacademy.projetofinal.repository.estoque;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.raroacademy.projetofinal.dto.estoque.EstoqueGeralRespostaDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;

public interface EstoqueRepository extends JpaRepository<Equipamento, String>{
	@Query("""
	        SELECT new br.com.raroacademy.projetofinal.dto.estoque.EstoqueGeralRespostaDTO(
	            t.nome,
	            t.estoqueMinimo,
	            COUNT(e)
	        )
	        FROM Equipamento e
	        JOIN e.tipoEquipamento t
	        WHERE (:tipo IS NULL OR LOWER(t.nome) LIKE LOWER(CONCAT('%', CAST(:tipo AS string), '%')))
			    AND (:status IS NULL OR e.status IN :status)
	        GROUP BY t.id, t.nome, t.estoqueMinimo
	        ORDER BY t.nome
	    """)
	    List<EstoqueGeralRespostaDTO> listarEstoquePorTipoEStatus(
	    		@Param("tipo") String tipo,
	    		@Param("status") List<STATUS_EQUIPAMENTO> status
		);
}
