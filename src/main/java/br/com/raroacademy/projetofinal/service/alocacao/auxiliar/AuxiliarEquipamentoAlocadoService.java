package br.com.raroacademy.projetofinal.service.alocacao.auxiliar;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRecebimentoDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRelatorioDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.EquipamentoAlocadoResumoProjection;
import br.com.raroacademy.projetofinal.exception.alocacao.equipamento.EquipamentoAlocadoNaoEncontradoException;
import br.com.raroacademy.projetofinal.exception.equipamento.equipamento.EquipamentoNaoEncontradoException;
import br.com.raroacademy.projetofinal.mapper.alocacao.MapeadorDeEquipamentosAlocados;
import br.com.raroacademy.projetofinal.model.alocacao.EquipamentoAlocado;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.repository.alocacao.AlocacaoRepository;
import br.com.raroacademy.projetofinal.repository.alocacao.EquipamentoAlocadoRepository;
import br.com.raroacademy.projetofinal.service.equipamento.auxiliar.AuxiliarEquipamentoService;
import jakarta.transaction.Transactional;

@Component
public class AuxiliarEquipamentoAlocadoService {

	@Autowired
	private EquipamentoAlocadoRepository equipamentoAlocadoRepository;

	@Autowired
	private AlocacaoRepository alocacaoRepository;

	@Autowired
	AuxiliarEquipamentoService auxiliarEquipamentoService;

	@Transactional
	public void confirmarRecebimento(EquipamentoAlocadoRecebimentoDTO dto) {
		EquipamentoAlocado equipamentoAlocado = validarEquipamentoAlocado(dto);

		Equipamento equipamento = auxiliarEquipamentoService
				.buscarEquipamentoPorNumSerie(equipamentoAlocado.getEquipamento().getNumeroSerie());

		equipamento.setStatus(dto.statusEquipamento());
		auxiliarEquipamentoService.salvarEquipamento(equipamento);

		equipamentoAlocado.atualizarRecebimento(dto.statusEquipamento(), dto.observacao(), dto.dataDevolucao());
		equipamentoAlocadoRepository.save(equipamentoAlocado);
		
		salvarDataDeDevolucaoEmAlocacao(dto, equipamentoAlocado);
	}

	private void salvarDataDeDevolucaoEmAlocacao(EquipamentoAlocadoRecebimentoDTO dto,
			EquipamentoAlocado equipamentoAlocado) {
		alocacaoRepository.findByColaboradorIdAndEquipamentoNumeroSerie(
		        equipamentoAlocado.getColaborador().getId(),
		        equipamentoAlocado.getEquipamento().getNumeroSerie()		
		    ).ifPresent(alocacao -> {
		        alocacao.setDataDevolucao(dto.dataDevolucao());
		        alocacaoRepository.save(alocacao);
		    });
	}

	public Page<EquipamentoAlocadoRespostaDTO> listarTodos(Pageable paginacao) {
		Page<EquipamentoAlocado> equipamentosAlocados = equipamentoAlocadoRepository.findAll(paginacao);
		validarSeEstaVazia(equipamentosAlocados);
		return equipamentosAlocados.map(MapeadorDeEquipamentosAlocados::paraEquipamentoAlocadoRespostaDTO);
	}

	public Page<EquipamentoAlocadoRespostaDTO> buscarPorDataDevolucaoPrevistaEntre(LocalDate inicio, LocalDate fim,
			Pageable paginacao) {
		validarIntervaloDatas(inicio, fim);
		Page<EquipamentoAlocado> pagina = equipamentoAlocadoRepository.findByDataDevolucaoPrevistaBetween(inicio, fim,
				paginacao);
		validarSeEstaVazia(pagina);
		return pagina.map(MapeadorDeEquipamentosAlocados::paraEquipamentoAlocadoRespostaDTO);
	}

	public EquipamentoAlocadoRelatorioDTO gerarRelatorio(LocalDate inicio, LocalDate fim, Pageable paginacao) {
		validarIntervaloDatas(inicio, fim);
		EquipamentoAlocadoResumoProjection resumo = equipamentoAlocadoRepository.buscarResumoGeral(inicio, fim);
		Page<EquipamentoAlocadoRespostaDTO> equipamentos = buscarPorDataDevolucaoPrevistaEntre(inicio, fim, paginacao);
		return MapeadorDeEquipamentosAlocados.paraEquipamentoAlocadoRelatorioDTO(resumo, equipamentos);
	}

	public Page<EquipamentoAlocado> buscarEquipamentosAlocadosPorColaborador(Long colaboradorId, LocalDate inicio,
			LocalDate fim, Pageable paginacao) {
		validarIntervaloDatas(inicio, fim);
		Page<EquipamentoAlocado> pagina = equipamentoAlocadoRepository
				.findByColaboradorIdAndDataDevolucaoPrevistaBetween(colaboradorId, inicio, fim, paginacao);
		validarSeEstaVazia(pagina);
		return pagina;
	}

	public EquipamentoAlocadoResumoProjection buscarResumoPorColaborador(Long colaboradorId, LocalDate inicio,
			LocalDate fim) {
		return equipamentoAlocadoRepository.buscarResumoPorColaborador(colaboradorId, inicio, fim);
	}

	private void validarSeEstaVazia(Page<?> pagina) {
		if (pagina.isEmpty()) {
			throw new EquipamentoNaoEncontradoException("Equipamento alocado não encontrado");
		}
	}

	private EquipamentoAlocado validarEquipamentoAlocado(EquipamentoAlocadoRecebimentoDTO dto) {
		EquipamentoAlocado equipamentoAlocado = equipamentoAlocadoRepository.findById(dto.equipamentoAlocadoId())
				.orElseThrow(() -> new EquipamentoAlocadoNaoEncontradoException("Alocação não encontrada."));

		if (equipamentoAlocado.isDevolvido()) {
			throw new IllegalArgumentException("Equipamento já devolvido.");
		}

		String numeroSerieAlocado = equipamentoAlocado.getEquipamento().getNumeroSerie();

		if (!numeroSerieAlocado.equals(dto.numeroSerie())) {
			throw new IllegalArgumentException("Número de série informado não corresponde ao equipamento alocado.");
		}

		return equipamentoAlocado;
	}

	private void validarIntervaloDatas(LocalDate inicio, LocalDate fim) {
		if ((inicio == null) != (fim == null)) {
			throw new IllegalArgumentException("Para filtrar por data, informe as duas datas: início e fim.");
		}

		if (inicio != null && fim != null) {
			if (fim.isBefore(inicio)) {
				throw new IllegalArgumentException("Data de fim não pode ser anterior à data de início.");
			}
		}
	}
}
