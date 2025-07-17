package br.com.raroacademy.projetofinal.service.alocacao;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRecebimentoDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRelatorioDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoResumoProjection;
import br.com.raroacademy.projetofinal.mapper.alocacao.MapeadorDeEquipamentosAlocados;
import br.com.raroacademy.projetofinal.model.alocacao.EquipamentoAlocado;
import br.com.raroacademy.projetofinal.service.alocacao.auxiliar.AuxiliarEquipamentoAlocadoService;
import jakarta.transaction.Transactional;

@Service
public class EquipamentoAlocadoService {
	
	@Autowired
	private AuxiliarEquipamentoAlocadoService auxiliarEquipamentoAlocadoService;	

    public Page<EquipamentoAlocadoRespostaDTO> listarTodos(Pageable paginacao) {
    	return auxiliarEquipamentoAlocadoService.listarTodos(paginacao);
    }
    
    public EquipamentoAlocadoRelatorioDTO gerarRelatorioDeEquipamentosAlocados(LocalDate inicio, LocalDate fim, Pageable paginacao) {
    	return auxiliarEquipamentoAlocadoService.gerarRelatorio(inicio, fim, paginacao);
    }
   
    public EquipamentoAlocadoRelatorioDTO buscarEquipamentosPorColaborador(Long colaboradorId, LocalDate inicio, LocalDate fim, Pageable paginacao) {
    	Page<EquipamentoAlocado> pagina = auxiliarEquipamentoAlocadoService.buscarEquipamentosAlocadosPorColaborador(colaboradorId, inicio, fim, paginacao);
    	
    	Page<EquipamentoAlocadoRespostaDTO> paginaDTO = pagina.map(MapeadorDeEquipamentosAlocados::paraEquipamentoAlocadoRespostaDTO);

    	EquipamentoAlocadoResumoProjection resumo = auxiliarEquipamentoAlocadoService.buscarResumoPorColaborador(colaboradorId, inicio, fim);
    	
    	return MapeadorDeEquipamentosAlocados.paraEquipamentoAlocadoRelatorioDTO(resumo, paginaDTO);       	
    }
    
    @Transactional
    public void confirmarRecebimentoEquipamento(EquipamentoAlocadoRecebimentoDTO dto) {
		auxiliarEquipamentoAlocadoService.confirmarRecebimento(dto);
	}
}
