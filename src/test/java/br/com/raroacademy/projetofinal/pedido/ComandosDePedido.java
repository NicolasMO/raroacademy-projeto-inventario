package br.com.raroacademy.projetofinal.pedido;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import br.com.raroacademy.projetofinal.dto.pedido.EquipamentoPedidoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.EquipamentoPedidoEspecificacaoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.PedidoRequisicaoDTO;
import br.com.raroacademy.projetofinal.equipamento.especificacoes.ComandosDeEspecificacao;
import br.com.raroacademy.projetofinal.equipamento.tipoequipamento.ComandosDeTipoEquipamento;
import br.com.raroacademy.projetofinal.equipamento.tipoequipamento.TestMocksTipoEquipamento;
import br.com.raroacademy.projetofinal.service.pedido.PedidoService;

@Component
public class ComandosDePedido {
	
	@Autowired
	private PedidoService pedidoService;

	@Autowired
	private ComandosDeEspecificacao comandosDeEspecificacao;

	@Autowired
	private ComandosDeTipoEquipamento comandosDeTipoEquipamento;

	public String criarPedido() {
		var tipoDto = comandosDeTipoEquipamento.criarTipo(TestMocksTipoEquipamento.novaRequisicaoTipo("Grampeador", 1, 10));
		var especDto = comandosDeEspecificacao.criarEspecificacao();

		var especEquipamentoDto = new EquipamentoPedidoEspecificacaoDTO(
				especDto.descricao(), especDto.valor());

		var equipamentoPedidoDto = new EquipamentoPedidoDTO(
				null,
				"Modelo Padrão",
				"Marca Genérica",
				tipoDto.nome(),
				false,
				List.of(especEquipamentoDto)
		);

		var pedidoDto = new PedidoRequisicaoDTO(LocalDate.now(), List.of(equipamentoPedidoDto));

		pedidoService.solicitarPedido(pedidoDto);
		return "Entrega solicitada com sucesso!";
	}

	
	public String criarPedidoPersonalizado(PedidoRequisicaoDTO dto) {
		pedidoService.solicitarPedido(dto);
		return "Entrega solicitada com sucesso!";
	}

}