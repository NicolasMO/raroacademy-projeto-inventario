package br.com.raroacademy.projetofinal.pedido;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import br.com.raroacademy.projetofinal.dto.pedido.EquipamentoPedidoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.EquipamentoPedidoEspecificacaoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.PedidoRequisicaoDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_PEDIDO;
import br.com.raroacademy.projetofinal.equipamento.equipamento.ComandosDeEquipamento;
import br.com.raroacademy.projetofinal.equipamento.especificacoes.ComandosDeEspecificacao;
import br.com.raroacademy.projetofinal.equipamento.tipoequipamento.ComandosDeTipoEquipamento;
import br.com.raroacademy.projetofinal.mapper.pedido.MapeadorDePedidos;
import br.com.raroacademy.projetofinal.model.pedido.EquipamentoPedido;
import br.com.raroacademy.projetofinal.model.pedido.Pedido;
import br.com.raroacademy.projetofinal.service.equipamento.EquipamentoService;
import br.com.raroacademy.projetofinal.service.pedido.PedidoService;
import br.com.raroacademy.projetofinal.service.pedido.auxiliar.AuxiliarPedidoService;
import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class PedidoTestsUnit {

	@Autowired
    private PedidoService pedidoService;
	
	@Autowired
	private AuxiliarPedidoService auxiliarPedidoService;

	private ComandosDeEquipamento comandosDeEquipamento;
	
	@Autowired
	private MapeadorDePedidos mapeadorDePedidos; 

	@Test
    void deveCriarPedidoComSucesso() {
        // Arrange
        var dataSolicitacao = LocalDate.now();

        // DTOs de entrada
        var especificacaoDto = new EquipamentoPedidoEspecificacaoDTO("Memória", "8GB");
        var equipamentoDto = new EquipamentoPedidoDTO(
                null,
                "Modelo Teste",
                "Marca Teste",
                "Notebook",
                false,
                List.of(especificacaoDto)
        );
        var pedidoDto = new PedidoRequisicaoDTO(dataSolicitacao, List.of(equipamentoDto));

        var pedido = new Pedido(dataSolicitacao, dataSolicitacao.plusDays(7), STATUS_PEDIDO.SOLICITADO);
        var equipamentoPedido = new EquipamentoPedido();
        equipamentoPedido.setPedido(pedido);
        equipamentoPedido.setModelo("Modelo Teste");
        equipamentoPedido.setMarca("Marca Teste");

        Mockito.when(mapeadorDePedidos.paraEntidadeEquipamentoPedido(equipamentoDto, pedido))
                .thenReturn(equipamentoPedido);

        pedidoService.solicitarPedido(pedidoDto);

        Mockito.verify(auxiliarPedidoService).salvarPedido(Mockito.argThat(p -> {
            return p.getDataSolicitacao().equals(dataSolicitacao)
                    && p.getDataPrevisaoEntrega().equals(dataSolicitacao.plusDays(7))
                    && p.getStatus() == STATUS_PEDIDO.SOLICITADO
                    && p.getEquipamentos().stream().anyMatch(e ->
                        "Modelo Teste".equals(e.getModelo()) && "Marca Teste".equals(e.getMarca())
                    );
        }));
    }
}
