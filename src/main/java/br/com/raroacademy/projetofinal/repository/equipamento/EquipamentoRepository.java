package br.com.raroacademy.projetofinal.repository.equipamento;

import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;

public interface EquipamentoRepository extends JpaRepository<Equipamento, String>{
    long countByTipoEquipamentoId(Long tipoEquipamentoId);

    long countByTipoEquipamentoIdAndStatus(Long tipoEquipamentoId, STATUS_EQUIPAMENTO status);


}
