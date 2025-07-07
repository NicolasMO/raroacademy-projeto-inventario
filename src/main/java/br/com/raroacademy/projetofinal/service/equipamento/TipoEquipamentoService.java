package br.com.raroacademy.projetofinal.service.equipamento;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.raroacademy.projetofinal.dto.equipamento.CadastroTipoEquipamentoDTO;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;
import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;

@Service
public class TipoEquipamentoService {

    @Autowired
    private TipoEquipamentoRepository tipoEquipamentoRepository;

    public TipoEquipamento criar(CadastroTipoEquipamentoDTO dto) {
        TipoEquipamento tipo = new TipoEquipamento(dto.nome(), dto.tempoConfiguracao());
        return tipoEquipamentoRepository.save(tipo);
    }
}