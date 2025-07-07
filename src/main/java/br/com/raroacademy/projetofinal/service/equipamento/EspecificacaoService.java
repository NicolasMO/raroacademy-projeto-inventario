package br.com.raroacademy.projetofinal.service.equipamento;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import br.com.raroacademy.projetofinal.dto.equipamento.CadastroEspecificacaoDTO;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.repository.equipamento.EspecificacaoRepository;
import jakarta.validation.Valid;

@Service
public class EspecificacaoService {

	@Autowired
	private EspecificacaoRepository especificacaoRepository;
	
	public Especificacao criar(@Valid @RequestBody CadastroEspecificacaoDTO dto) {
		Especificacao espec = new Especificacao(dto.descricao(), dto.valor());
		
		return especificacaoRepository.save(espec);
	}

	public Especificacao buscarPorId(Long id) {
	    return especificacaoRepository.findById(id)
	        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Especificação não encontrada"));
	}

	public Page<Especificacao> listarTodos(Pageable pageable) {
		// TODO Auto-generated method stub
		return null;
	}
}
