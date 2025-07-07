package br.com.raroacademy.projetofinal.service.equipamento;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import br.com.raroacademy.projetofinal.dto.equipamento.CadastroEquipamentoDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EspecificacaoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;

@Service
public class EquipamentoService {

	@Autowired
    private EquipamentoRepository equipamentoRepository;

    @Autowired
    private TipoEquipamentoRepository tipoEquipamentoRepository;

    @Autowired
    private EspecificacaoRepository especificacaoRepository;


    public Equipamento criar(CadastroEquipamentoDTO dto) {
    	
    	// Verifica se já existe aquele número de série cadastrado
    	if (equipamentoRepository.existsById(dto.numeroSerie())) {
    		throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um equipamento com esse número de série");
        }
    	
    	// buscar o tipo de equipamento
        TipoEquipamento tipo = tipoEquipamentoRepository.findById(dto.tipoEquipamentoId())
            .orElseThrow(() -> new IllegalArgumentException("Tipo de equipamento não encontrado"));

        // buscar as especificacoes
        List<Especificacao> especificacoes = especificacaoRepository.findAllById(dto.especificacoesIds());

        // criar o objeto
        Equipamento novoEquipamento = new Equipamento(
                dto.numeroSerie(),
                dto.modelo(),
                dto.marca(),
                dto.dataAquisicao(),
                0, // tempo de uso sempre zero para produtos novos
                STATUS_EQUIPAMENTO.DISPONIVEL, // status inicial
                tipo,
                especificacoes
        );

        return equipamentoRepository.save(novoEquipamento);
    }
}