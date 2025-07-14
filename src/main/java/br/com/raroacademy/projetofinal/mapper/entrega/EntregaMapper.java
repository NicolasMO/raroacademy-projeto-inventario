package br.com.raroacademy.projetofinal.mapper.entrega;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import br.com.raroacademy.projetofinal.dto.entrega.EntregaRespostaDTO;
import br.com.raroacademy.projetofinal.dto.entrega.EquipamentoEntregaDTO;
import br.com.raroacademy.projetofinal.dto.entrega.EquipamentoEntregaEspecificacaoDTO;
import br.com.raroacademy.projetofinal.model.entregas.Entrega;
import br.com.raroacademy.projetofinal.model.entregas.EquipamentoEntrega;
import br.com.raroacademy.projetofinal.model.entregas.EquipamentoEntregaEspecificacao;

@Component
public class EntregaMapper {
	
	public EntregaRespostaDTO paraEntregaRespostaDTO(Entrega entrega) {
		List<EquipamentoEntregaDTO> equipamentosDTO = entrega.getEquipamentos()
				.stream()
				.map(this::paraEquipamentoEntregaDTO)
				.collect(Collectors.toList());
		
		return new EntregaRespostaDTO(
				entrega.getId(),
				entrega.getDataSolicitacao(),
				entrega.getDataPrevisaoEntrega(),
				entrega.getDataEntrega(),
				entrega.getStatus().name(),
				equipamentosDTO
			);
	}
	
	public EquipamentoEntregaDTO paraEquipamentoEntregaDTO(EquipamentoEntrega equip) {
        List<EquipamentoEntregaEspecificacaoDTO> especificacoesDTO = equip.getEspecificacoes().stream()
            .	map(this::paraEquipamentoEntregaEspecificacaoDTO)
            	.collect(Collectors.toList());

        return new EquipamentoEntregaDTO(
        		equip.getId(),
	            equip.getModelo(),
	            equip.getMarca(),
	            equip.getTipoEquipamento().getNome(),
	            equip.isEntregue(),
	            especificacoesDTO
        );
    }

    public EquipamentoEntregaEspecificacaoDTO paraEquipamentoEntregaEspecificacaoDTO(EquipamentoEntregaEspecificacao espec) {
        return new EquipamentoEntregaEspecificacaoDTO(
	            espec.getDescricao(),
	            espec.getValor()
        );
    }
}
