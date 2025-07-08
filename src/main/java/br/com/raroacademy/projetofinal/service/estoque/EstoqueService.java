package br.com.raroacademy.projetofinal.service.estoque;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.raroacademy.projetofinal.dto.estoque.EstoqueGeralRespostaDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.repository.estoque.EstoqueRepository;

@Service
public class EstoqueService {

	@Autowired
	private EstoqueRepository estoqueRepository;

    public List<EstoqueGeralRespostaDTO> obterEstoqueGeral(String tipo, List<STATUS_EQUIPAMENTO> status) {
        return estoqueRepository.listarEstoquePorTipoEStatus(tipo, status);
    }

}
