package br.com.raroacademy.projetofinal.mapper.alocacao;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRelatorioDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoResumoProjection;
import br.com.raroacademy.projetofinal.model.alocacao.EquipamentoAlocado;

@Component
public class MapeadorDeEquipamentosAlocados {

	public static EquipamentoAlocadoRespostaDTO paraEquipamentoAlocadoRespostaDTO(EquipamentoAlocado equipamentoAlocado) {
		return new EquipamentoAlocadoRespostaDTO(
				equipamentoAlocado.getId(),
				equipamentoAlocado.getEquipamento().getNumeroSerie(),
				equipamentoAlocado.getEquipamento().getModelo(),
				equipamentoAlocado.getEquipamento().getMarca(),
				equipamentoAlocado.getColaborador().getNome(),
				equipamentoAlocado.getDataEntregaPrevista(),
				equipamentoAlocado.getDataEntrega(),
				equipamentoAlocado.getDataDevolucaoPrevista(),
				equipamentoAlocado.getDataDevolucao(),
				equipamentoAlocado.isDevolvido(),
				equipamentoAlocado.getStatusEquipamento(),
				equipamentoAlocado.getObservacao()
			);
	}
	
	public static EquipamentoAlocadoRelatorioDTO paraEquipamentoAlocadoRelatorioDTO(EquipamentoAlocadoResumoProjection resumo, Page<EquipamentoAlocadoRespostaDTO> pagina)
	{
		return new EquipamentoAlocadoRelatorioDTO(
				resumo.getTotalPrevisto(), 
				resumo.getTotalEntregue(), 
				resumo.getTotalPendente(), 
				pagina.getNumber(), 
				pagina.getTotalPages(), 
				pagina.getTotalElements(), 
				pagina.getSize(), 
				pagina.getContent()
			);
	}	

}