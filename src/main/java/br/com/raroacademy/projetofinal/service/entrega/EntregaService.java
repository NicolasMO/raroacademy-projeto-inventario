package br.com.raroacademy.projetofinal.service.entrega;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import br.com.raroacademy.projetofinal.dto.entrega.EntregaRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.entrega.EntregaRespostaDTO;
import br.com.raroacademy.projetofinal.dto.entrega.EntregaRespostaPaginaDTO;
import br.com.raroacademy.projetofinal.dto.entrega.EquipamentoEntregaDTO;
import br.com.raroacademy.projetofinal.dto.entrega.EquipamentoEntregaEspecificacaoDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_ENTREGA;
import br.com.raroacademy.projetofinal.exception.entrega.NenhumaEntregaEncontradaException;
import br.com.raroacademy.projetofinal.exception.equipamento.EspecificacaoNaoEncontradaException;
import br.com.raroacademy.projetofinal.exception.equipamento.TipoEquipamentoNaoEncontradoException;
import br.com.raroacademy.projetofinal.model.entregas.Entrega;
import br.com.raroacademy.projetofinal.model.entregas.EquipamentoEntrega;
import br.com.raroacademy.projetofinal.model.entregas.EquipamentoEntregaEspecificacao;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;
import br.com.raroacademy.projetofinal.repository.entrega.EntregaRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EspecificacaoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;

@Service
public class EntregaService {

	@Autowired
	private EntregaRepository entregaRepository;

	@Autowired
	private TipoEquipamentoRepository tipoEquipamentoRepository;

	@Autowired
	private EspecificacaoRepository especificacaoRepository;

	@Autowired
	private EquipamentoRepository equipamentoRepository;

	public void solicitarEntrega(EntregaRequisicaoDTO dto) {
		Entrega entrega = new Entrega();
		entrega.setDataSolicitacao(dto.dataSolicitacao());
		entrega.setStatus(STATUS_ENTREGA.SOLICITADO);
		entrega.setDataPrevisaoEntrega(dto.dataSolicitacao().plusDays(7));

		Set<EquipamentoEntrega> equipamentos = new HashSet<>();

		for (EquipamentoEntregaDTO equipDTO : dto.equipamentos()) {
			TipoEquipamento tipoEquipamento = tipoEquipamentoRepository.findByNomeIgnoreCase(equipDTO.tipoEquipamento())
					.orElseThrow(() -> new TipoEquipamentoNaoEncontradoException(null));

			EquipamentoEntrega equipamentoEntrega = new EquipamentoEntrega();
			equipamentoEntrega.setEntrega(entrega);
			equipamentoEntrega.setModelo(equipDTO.modelo());
			equipamentoEntrega.setMarca(equipDTO.marca());
			equipamentoEntrega.setTipoEquipamento(tipoEquipamento);
			equipamentoEntrega.setEntregue(false);

			Set<EquipamentoEntregaEspecificacao> especificacoes = equipDTO.especificacoes().stream().map(especDTO -> {
				Especificacao especExistente = especificacaoRepository
						.findByDescricaoIgnoreCaseAndValorIgnoreCase(especDTO.descricao(), especDTO.valor())
						.orElseThrow(() -> new EspecificacaoNaoEncontradaException("Especificação '"
								+ especDTO.descricao() 
								+ ": " 
								+ especDTO.valor() 
								+ "' não encontrada."));

				EquipamentoEntregaEspecificacao espec = new EquipamentoEntregaEspecificacao();
				espec.setDescricao(especExistente.getDescricao());
				espec.setValor(especExistente.getValor());
				espec.setEquipamentoEntrega(equipamentoEntrega);
				return espec;
			}).collect(Collectors.toSet());

			equipamentoEntrega.setEspecificacoes(especificacoes);

			equipamentos.add(equipamentoEntrega);
		}

		entrega.setEquipamentos(equipamentos);

		entregaRepository.save(entrega);
	}

	public Page<EntregaRespostaDTO> listarEntregasPorPeriodo(LocalDate inicio, LocalDate fim, Pageable pageable) {
		if (ChronoUnit.DAYS.between(inicio, fim) > 90) {
			throw new IllegalArgumentException("O intervalo de datas não pode ser maior que 90 dias.");
		}

		Page<Entrega> pagina = entregaRepository.findByDataSolicitacaoBetween(inicio, fim, pageable);

		if (pagina.isEmpty()) {
			throw new NenhumaEntregaEncontradaException("Não há entregas no período informado.");
		}

		return pagina
				.map(entrega -> new EntregaRespostaDTO(entrega.getId(), entrega.getDataSolicitacao(),
						entrega.getDataPrevisaoEntrega(), entrega.getDataEntrega(), entrega.getStatus().name(),
						entrega.getEquipamentos().stream().map(
								equip -> new EquipamentoEntregaDTO(
										equip.getModelo(),
										equip.getMarca(), 
										equip.getTipoEquipamento().getNome(), 
										equip.isEntregue(),
										equip.getEspecificacoes().stream()
											.map(espec -> new EquipamentoEntregaEspecificacaoDTO(espec.getDescricao(),
													espec.getValor()))
											.collect(Collectors.toList())))
									.collect(Collectors.toList())));
	}

	public EntregaRespostaPaginaDTO listarPrevisaoEntrega(LocalDate inicio, LocalDate fim, Pageable paginacao) {
		validarIntervaloDatas(inicio, fim);

	    Page<Entrega> entregas = entregaRepository.findEntregasComEquipamentosPendentes(inicio, fim, paginacao);

	    List<EntregaRespostaDTO> entregasDTO = entregas.stream()
	            .map(this::converterParaEntregaRespostaDTO)
	            .filter(entregaDTO -> !entregaDTO.equipamentos().isEmpty())
	            .collect(Collectors.toList());

	    if (entregasDTO.isEmpty()) {
	        throw new IllegalArgumentException("Não foram encontradas entregas com equipamentos pendentes no período informado.");
	    }

	    long totalSolicitados = entregaRepository.contarTotalEquipamentosSolicitados(inicio, fim);
	    long totalEntregues = entregaRepository.contarTotalEquipamentosEntregues(inicio, fim);
	    long totalPendentes = totalSolicitados - totalEntregues;

	    return new EntregaRespostaPaginaDTO(
	        totalSolicitados,
	        totalEntregues,
	        totalPendentes,
	        entregasDTO,
	        entregas.getNumber(),
	        entregas.getTotalPages(),
	        entregas.getTotalElements()
	    );
	}
	
	public EntregaRespostaPaginaDTO listarPrevisaoEntregaPorTipo(String tipoEquipamento, LocalDate inicio,
			LocalDate fim, Pageable paginacao) {
		validarIntervaloDatas(inicio, fim);

	    TipoEquipamento tipo = tipoEquipamentoRepository
	        .findByNomeIgnoreCase(tipoEquipamento)
	        .orElseThrow(() -> new TipoEquipamentoNaoEncontradoException("Tipo de equipamento '" + tipoEquipamento + "' não encontrado."));

	    Page<Entrega> entregas = entregaRepository.findEntregasPorTipoEquipamento(tipo, inicio, fim, paginacao);

	    List<EntregaRespostaDTO> entregasDTO = entregas.stream()
	        .map(this::converterParaEntregaRespostaDTO)
	        .map(dto -> {
	            List<EquipamentoEntregaDTO> filtrados = dto.equipamentos().stream()
	                .filter(e -> e.tipoEquipamento().equalsIgnoreCase(tipo.getNome()))
	                .collect(Collectors.toList());
	            return new EntregaRespostaDTO(
	                dto.id(), dto.dataSolicitacao(), dto.dataPrevisaoEntrega(),
	                dto.dataEntrega(), dto.status(), filtrados);
	        })
	        .filter(dto -> !dto.equipamentos().isEmpty())
	        .collect(Collectors.toList());

	    long totalSolicitados = entregaRepository.contarTotalPorTipo(tipo, inicio, fim);
	    long totalEntregues = entregaRepository.contarEntreguesPorTipo(tipo, inicio, fim);
	    long totalPendentes = totalSolicitados - totalEntregues;

	    return new EntregaRespostaPaginaDTO(
	        totalSolicitados,
	        totalEntregues,
	        totalPendentes,
	        entregasDTO,
	        entregas.getNumber(),
	        entregas.getTotalPages(),
	        entregas.getTotalElements()
	    );
	}

	private EntregaRespostaDTO converterParaEntregaRespostaDTO(Entrega entrega) {
		List<EquipamentoEntregaDTO> equipamentosPendentes = entrega.getEquipamentos().stream()
				.map(this::converterParaEquipamentoEntregaDTO)
				.collect(Collectors.toList());

		return new EntregaRespostaDTO(
				entrega.getId(), 
				entrega.getDataSolicitacao(), 
				entrega.getDataPrevisaoEntrega(),
				entrega.getDataEntrega(), 
				entrega.getStatus().name(), 
				equipamentosPendentes);
	}

	private EquipamentoEntregaDTO converterParaEquipamentoEntregaDTO(EquipamentoEntrega equip) {
		List<EquipamentoEntregaEspecificacaoDTO> especificacoesDTO = equip.getEspecificacoes().stream()
				.map(this::converterParaEquipamentoEntregaEspecificacaoDTO).collect(Collectors.toList());

		return new EquipamentoEntregaDTO(
				equip.getModelo(), 
				equip.getMarca(), 
				equip.getTipoEquipamento().getNome(),
				equip.isEntregue(), 
				especificacoesDTO);
	}

	private EquipamentoEntregaEspecificacaoDTO converterParaEquipamentoEntregaEspecificacaoDTO(
			EquipamentoEntregaEspecificacao espec) {
		return new EquipamentoEntregaEspecificacaoDTO(espec.getDescricao(), espec.getValor());
	}
	
	private void validarIntervaloDatas(LocalDate inicio, LocalDate fim) {
	    if (inicio == null || fim == null) {
	        throw new IllegalArgumentException("Datas de início e fim devem ser informadas.");
	    }
	    if (fim.isBefore(inicio)) {
	        throw new IllegalArgumentException("Data de fim não pode ser anterior à data de início.");
	    }
	    long dias = ChronoUnit.DAYS.between(inicio, fim);
	    if (dias > 90) {
	        throw new IllegalArgumentException("O intervalo máximo permitido é de 90 dias.");
	    }
	}

}
