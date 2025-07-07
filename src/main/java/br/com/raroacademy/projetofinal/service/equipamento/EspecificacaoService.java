package br.com.raroacademy.projetofinal.service.equipamento;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import br.com.raroacademy.projetofinal.dto.equipamento.CadastroEspecificacaoDTO;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.repository.equipamento.EspecificacaoRepository;
import jakarta.validation.Valid;

@Service
public class EspecificacaoService {

	@Autowired
	private EspecificacaoRepository especificacaoReposity;
	
	public Especificacao criar(@Valid @RequestBody CadastroEspecificacaoDTO dto) {
		Especificacao espec = new Especificacao(dto.descricao(), dto.valor());
		
		return especificacaoReposity.save(espec);
	}
}
