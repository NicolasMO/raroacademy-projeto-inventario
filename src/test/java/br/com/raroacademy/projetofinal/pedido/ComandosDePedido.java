package br.com.raroacademy.projetofinal.pedido;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Component;

import br.com.raroacademy.projetofinal.dto.pedido.EquipamentoPedidoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.EquipamentoPedidoEspecificacaoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.PedidoConfirmarEquipamentoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.PedidoRequisicaoDTO;

@Component
public class ComandosDePedido {

	public PedidoRequisicaoDTO criarPedidoComUmEquipamento() {
		var dataSolicitacao = LocalDate.now();

		var especificacaoDto = new EquipamentoPedidoEspecificacaoDTO("Quantidade de Grampos", "500");
		var equipamentoDto = new EquipamentoPedidoDTO(null, "Marca Teste", "Modelo Teste", "Tesoura", false,
				List.of(especificacaoDto));
		return new PedidoRequisicaoDTO(dataSolicitacao, List.of(equipamentoDto));
	}

	public PedidoRequisicaoDTO criarPedidoComDoisEquipamentos() {
		var dataSolicitacao = LocalDate.now();

		var especificacaoDto1 = new EquipamentoPedidoEspecificacaoDTO("Quantidade de Grampos", "500");
		var equipamentoDto1 = new EquipamentoPedidoDTO(null, "Tesoura Grande", "HP", "Tesoura", false,
				List.of(especificacaoDto1));

		var especificacaoDto2 = new EquipamentoPedidoEspecificacaoDTO("Quantidade de Grampos", "500");
		var equipamentoDto2 = new EquipamentoPedidoDTO(null, "Tesoura de unha", "Dell", "Tesoura", false,
				List.of(especificacaoDto2));

		return new PedidoRequisicaoDTO(dataSolicitacao, List.of(equipamentoDto1, equipamentoDto2));
	}

	public PedidoConfirmarEquipamentoDTO confirmarEntregaEquipamento(Long idEquipamento, String numeroSerie, LocalDate dataDevolucao) {
		return new PedidoConfirmarEquipamentoDTO(idEquipamento, numeroSerie, dataDevolucao);
	}

	public PedidoRequisicaoDTO criarPedidoComUmEquipamentoComPrevisao(LocalDate dataSolicitacao) {
	  
	    var especificacaoDto = new EquipamentoPedidoEspecificacaoDTO("Quantidade de Grampos", "500");
	    var equipamentoDto = new EquipamentoPedidoDTO(null, "Marca Teste", "Modelo Teste", "Tesoura", false,
	            List.of(especificacaoDto));
	    return new PedidoRequisicaoDTO(dataSolicitacao, List.of(equipamentoDto));
	}

	

	public String criarDePedidoJson() {
		String json = """
				{
				  "dataSolicitacao": "2025-07-18",
				  "equipamentos": [
				    {
				      "modelo": "Modelo Falso",
				      "marca": "Marca Falsa",
				      "tipoEquipamento": "Tipo Inexistente",
				      "entregue": false,
				      "especificacoes": [
				        {
				          "descricao": "Especificação Inexistente",
				          "valor": "999"
				        }
				      ]
				    }
				  ]
				}
				""";
		return json;
	}

	public String criarPedidoCom2EquipamentosJson() {
		String json = """
				{
				  "dataSolicitacao": "2025-07-18",
				  "equipamentos": [
				    {
				      "modelo": "Tesoura de unha",
				      "marca": "Dell",
				      "tipoEquipamento": "Tesoura",
				      "entregue": false,
				      "especificacoes": [
				        {
				          "descricao": "Corte afiado",
				          "valor": "300"
				        }
				      ]
				    },
				    {
				      "modelo": "Tesoura Grande",
				      "marca": "HP",
				      "tipoEquipamento": "Tesoura",
				      "entregue": false,
				      "especificacoes": [
				        {
				          "descricao": "Corte afiado",
				          "valor": "300"
				        }
				      ]
				    }
				  ]
				}
				""";
		return json;
	}

	public String criarPedidoInvalido() {
		String json = """
				{
				  "dataSolicitacao": "2025-07-18",
				  "equipamentos": [
				    {
				      "modelo": "Modelo Falso",
				      "marca": "Marca Falsa",
				      "tipoEquipamento": "Tipo Inexistente",
				      "entregue": false,
				      "especificacoes": [
				        {
				          "descricao": "Especificação Inexistente",
				          "valor": "999"
				        }
				      ]
				    }
				  ]
				}
				""";
		return json;
	}
}