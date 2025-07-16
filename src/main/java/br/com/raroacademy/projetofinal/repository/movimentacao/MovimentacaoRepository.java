package br.com.raroacademy.projetofinal.repository.movimentacao;

import br.com.raroacademy.projetofinal.model.movimentacao.Movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {
    @Query("""
        SELECT m FROM Movimentacao m 
        WHERE m.equipamento.tipoEquipamento.id = :tipoEquipamentoId
        AND m.dataEnvio IS NOT NULL
        ORDER BY m.dataEnvio ASC
    """)
    List<Movimentacao> buscarTodosEnviosPorTipo(Long tipoEquipamentoId);

}
