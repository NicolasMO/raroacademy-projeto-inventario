package br.com.raroacademy.projetofinal.service.alocacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoAtualizarDatasDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRespostaDTO;
import br.com.raroacademy.projetofinal.mapper.alocacao.MapeadorDeAlocacoes;
import br.com.raroacademy.projetofinal.model.alocacao.Alocacao;
import br.com.raroacademy.projetofinal.model.alocacao.EquipamentoAlocado;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.repository.alocacao.EquipamentoAlocadoRepository;
import br.com.raroacademy.projetofinal.service.alocacao.auxiliar.AuxiliarAlocacaoService;

@Service
public class AlocacaoService {

    private final AuxiliarAlocacaoService auxiliarAlocacaoService;

    private final EquipamentoAlocadoRepository equipamentoAlocadoRepository;

    public AlocacaoService(
            AuxiliarAlocacaoService auxiliarAlocacaoService,
            EquipamentoAlocadoRepository equipamentoAlocadoRepository) {
        this.auxiliarAlocacaoService = auxiliarAlocacaoService;
        this.equipamentoAlocadoRepository = equipamentoAlocadoRepository;
    }


    public AlocacaoRespostaDTO cadastrar(AlocacaoRequisicaoDTO dto) {
        Equipamento equipamento = auxiliarAlocacaoService.buscarEquipamentoValido(dto.numeroSerie());
        Colaborador colaborador = auxiliarAlocacaoService.buscarColaborador(dto);
        
        Alocacao alocacao = MapeadorDeAlocacoes.paraEntidadeAlocacao(dto, equipamento, colaborador);
        auxiliarAlocacaoService.processarAlocacaoComAtualizacoes(alocacao, equipamento);
        
        EquipamentoAlocado equipamentoAlocado = MapeadorDeAlocacoes.paraEntidadeEquipamentoAlocado(dto, equipamento, colaborador);
        equipamentoAlocadoRepository.save(equipamentoAlocado);
        
        return MapeadorDeAlocacoes.paraAlocacaoRespostaDTO(alocacao);
    }

    public AlocacaoRespostaDTO atualizaDataEnvio(Long id, AlocacaoAtualizarDatasDTO dto) {
    	Alocacao alocacao = auxiliarAlocacaoService.validarEAtualizarData(id, dto.data(), Alocacao::setDataEnvio);
        auxiliarAlocacaoService.salvarAlocacao(alocacao);      
        return MapeadorDeAlocacoes.paraAlocacaoRespostaDTO(alocacao);
    }

    public AlocacaoRespostaDTO atualizaDataEntrega(Long id, AlocacaoAtualizarDatasDTO dto) {
    	Alocacao alocacao = auxiliarAlocacaoService.validarEAtualizarData(id, dto.data(), Alocacao::setDataEntrega);
    	auxiliarAlocacaoService.salvarAlocacao(alocacao);   	
    	return MapeadorDeAlocacoes.paraAlocacaoRespostaDTO(alocacao);
    }

    public AlocacaoRespostaDTO atualizaDataDevolucao(Long id, AlocacaoAtualizarDatasDTO dto) {
    	Alocacao alocacao = auxiliarAlocacaoService.validarEAtualizarData(id, dto.data(), Alocacao::setDataDevolucao);
        auxiliarAlocacaoService.salvarAlocacao(alocacao);      
        return MapeadorDeAlocacoes.paraAlocacaoRespostaDTO(alocacao);
    }

    public Page<AlocacaoRespostaDTO> listarTodas(Pageable paginacao) {
        return auxiliarAlocacaoService.listarTodos(paginacao);
    }

    public AlocacaoRespostaDTO buscarPorId(Long id) {
        return MapeadorDeAlocacoes.paraAlocacaoRespostaDTO(auxiliarAlocacaoService.buscaAlocacaoPorId(id));
    }

    public void deletar(Long id) {
        auxiliarAlocacaoService.deletarAlocacao(id);
    }

}
