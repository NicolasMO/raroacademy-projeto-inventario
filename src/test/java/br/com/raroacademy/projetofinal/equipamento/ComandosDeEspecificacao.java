package br.com.raroacademy.projetofinal.comandos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRespostaDTO;
import br.com.raroacademy.projetofinal.mock.TestMocksEspecificacao;
import br.com.raroacademy.projetofinal.service.equipamento.EspecificacaoService;

@Component
public class ComandosDeEspecificacao {

	@Autowired
	private EspecificacaoService especificacaoService;

	public EspecificacaoRespostaDTO criarEspecificacao() {
		EspecificacaoRequisicaoDTO dto = TestMocksEspecificacao.novaRequisicaoEspecificacao();
		return especificacaoService.criar(dto);
	}

	public EspecificacaoRespostaDTO criarEspecificacao(EspecificacaoRequisicaoDTO dto) {
		return especificacaoService.criar(dto);
	}

	public EspecificacaoRespostaDTO alterarEspecificacao(Long id, EspecificacaoRequisicaoDTO dto) {
		return especificacaoService.atualizar(id, dto);
	}

	public EspecificacaoRespostaDTO buscarEspecificacaoPorId(Long id) {
	    return especificacaoService.buscarPorId(id);
	}
	
	public void deletarEspecificacao(Long id) {
		especificacaoService.deletar(id);
	}
}