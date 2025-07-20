package br.com.raroacademy.projetofinal.mapper.alocacao;

import org.springframework.stereotype.Component;

import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoAtualizarDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.model.alocacao.Alocacao;
import br.com.raroacademy.projetofinal.model.alocacao.EquipamentoAlocado;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;

@Component
public class MapeadorDeAlocacoes {
	
	public static AlocacaoRespostaDTO paraAlocacaoRespostaDTO(Alocacao alocacao) {
		return new AlocacaoRespostaDTO(
				alocacao.getId(),
				alocacao.getEquipamento().getNumeroSerie(),
                alocacao.getColaborador().getId(),
                alocacao.getDataEnvio(),
                alocacao.getDataEntrega(),
                alocacao.getDataEntregaPrevista(),
                alocacao.getDataDevolucao(),
                alocacao.getDataDevolucaoPrevista()
			);
	}
	
	public static EquipamentoAtualizarDTO paraEquipamentoAtualizarDTO(Equipamento equipamento) {
        return new EquipamentoAtualizarDTO(
	            equipamento.getModelo(),
	            equipamento.getMarca(),
	            equipamento.getTipoEquipamento().getId(),
	            STATUS_EQUIPAMENTO.ALOCADO,
	            equipamento.getEspecificacoes().stream().map(Especificacao::getId).toList()
    		);
    }
	
	public static Alocacao paraEntidadeAlocacao(AlocacaoRequisicaoDTO dto, Equipamento equipamento, Colaborador colaborador) {
        return new Alocacao(
	            equipamento,
	            colaborador,
	            dto.dataEnvio(),
	            dto.dataEntrega(),
	            dto.dataEntregaPrevista(),
	            null,
	            dto.dataDevolucaoPrevista()
    		);
    }
	
	public static EquipamentoAlocado paraEntidadeEquipamentoAlocado(AlocacaoRequisicaoDTO dto, Equipamento equipamento, Colaborador colaborador) {
		return new EquipamentoAlocado(
		        equipamento,
		        colaborador,
		        dto.dataEntrega(),
		        dto.dataEntregaPrevista(),
		        dto.dataDevolucaoPrevista(),
		        dto.dataDevolucao(),
		        false,
		        STATUS_EQUIPAMENTO.ENVIADO,
		        "Registro gerado a partir da movimentação"
			);
	}
}
