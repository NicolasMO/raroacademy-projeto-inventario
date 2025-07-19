package br.com.raroacademy.projetofinal.equipamento.equipamento;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Set;

import org.springframework.stereotype.Component;

import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;

@Component
public class TestMocksEquipamento {
	public static Equipamento novoEquipamento(TipoEquipamento tipo, Set<Especificacao> especificacoes) {
        return new Equipamento(
            "NS123",
            "Modelo X",
            "Marca Y",
            LocalDate.now(),
            0,
            STATUS_EQUIPAMENTO.DISPONIVEL,
            tipo,
            especificacoes
        );
    }

	public static EquipamentoRequisicaoDTO novaRequisicaoEquipamento(Long tipoId, Set<Long> especificacoesIds) {
	    return new EquipamentoRequisicaoDTO(
	        "NS123",
	        "Modelo X",
	        "Marca Y",
	        LocalDate.now(),
	        STATUS_EQUIPAMENTO.DISPONIVEL,
	        tipoId,
	        new ArrayList<>(especificacoesIds) 
	    );
	}
}