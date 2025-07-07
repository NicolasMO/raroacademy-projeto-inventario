package br.com.raroacademy.projetofinal.service.equipamento;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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

    public TipoEquipamento buscarPorId(Long id) {
        return tipoEquipamentoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo de equipamento não encontrado"));
    }

    public Page<TipoEquipamento> listarPaginado(Pageable paginacao) {
        return tipoEquipamentoRepository.findAll(paginacao);
    }

    public void deletar(Long id) {
        if (!tipoEquipamentoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo de equipamento não encontrado");
        }
        tipoEquipamentoRepository.deleteById(id);
    }
}