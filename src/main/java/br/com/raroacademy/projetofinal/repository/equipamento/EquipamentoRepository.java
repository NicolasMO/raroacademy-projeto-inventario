package br.com.raroacademy.projetofinal.repository.equipamento;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;

public interface EquipamentoRepository extends JpaRepository<Equipamento, String> {

}
