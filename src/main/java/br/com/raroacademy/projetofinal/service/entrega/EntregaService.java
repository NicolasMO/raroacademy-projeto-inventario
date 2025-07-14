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

import br.com.raroacademy.projetofinal.dto.entrega.EntregaConfirmarEquipamentoDTO;
import br.com.raroacademy.projetofinal.dto.entrega.EntregaRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.entrega.EntregaRespostaDTO;
import br.com.raroacademy.projetofinal.dto.entrega.EntregaRespostaPaginaDTO;
import br.com.raroacademy.projetofinal.dto.entrega.EquipamentoEntregaDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_ENTREGA;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.exception.entrega.NenhumaEntregaEncontradaException;
import br.com.raroacademy.projetofinal.exception.equipamento.EquipamentoNaoEncontradoException;
import br.com.raroacademy.projetofinal.exception.equipamento.EspecificacaoNaoEncontradaException;
import br.com.raroacademy.projetofinal.exception.equipamento.TipoEquipamentoNaoEncontradoException;
import br.com.raroacademy.projetofinal.mapper.entrega.EntregaMapper;
import br.com.raroacademy.projetofinal.model.entregas.Entrega;
import br.com.raroacademy.projetofinal.model.entregas.EquipamentoEntrega;
import br.com.raroacademy.projetofinal.model.entregas.EquipamentoEntregaEspecificacao;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;
import br.com.raroacademy.projetofinal.repository.entrega.EntregaRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EspecificacaoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;
import br.com.raroacademy.projetofinal.service.builder.entrega.EntregaRespostaBuilder;
import jakarta.validation.Valid;

@Service
public class EntregaService {

	@Autowired
	private EntregaRepository entregaRepository;

	@Autowired
	private TipoEquipamentoRepository tipoEquipamentoRepository;
	
	@Autowired
	private EquipamentoRepository equipamentoRepository;

	@Autowired
	private EspecificacaoRepository especificacaoRepository;

	@Autowired
	private EntregaRespostaBuilder entregaRespostaBuilder;
	
	@Autowired
	private EntregaMapper entregaMapper;
	
	public EntregaRespostaDTO buscarPorId(Long id) {
	    Entrega entrega = entregaRepository.findById(id)
	        .orElseThrow(() -> new NenhumaEntregaEncontradaException("Entrega com ID " + id + " não encontrada."));

	    return entregaMapper.paraEntregaRespostaDTO(entrega);
	}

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

	public EntregaRespostaPaginaDTO listarEntregasPorPeriodo(LocalDate inicio, LocalDate fim, Pageable pageable) {
		validarIntervaloDatas(inicio, fim);

		Page<Entrega> pagina = entregaRepository.findByDataSolicitacaoBetween(inicio, fim, pageable);

		if (pagina.isEmpty()) {
			throw new NenhumaEntregaEncontradaException("Não há entregas no período informado.");
		}
		
		List<EntregaRespostaDTO> entregasDTO = pagina
	            .map(entregaMapper::paraEntregaRespostaDTO)
	            .getContent();
		
		long totalSolicitados = entregaRepository.contarTotalEquipamentosSolicitados(inicio, fim);
	    long totalEntregues = entregaRepository.contarTotalEquipamentosEntregues(inicio, fim);
	    long totalPendentes = totalSolicitados - totalEntregues;

	    return entregaRespostaBuilder.montarPagina(
	            totalSolicitados,
	            totalEntregues,
	            totalPendentes,
	            entregasDTO,
	            pagina.getNumber(),
	            pagina.getTotalPages(),
	            pagina.getTotalElements()
	    );
	}

	public EntregaRespostaPaginaDTO listarPrevisaoEntregaPendente(LocalDate inicio, LocalDate fim, Pageable paginacao) {
		validarIntervaloDatas(inicio, fim);

	    Page<Entrega> entregas = entregaRepository.findEntregasComEquipamentosPendentes(inicio, fim, paginacao);

	    List<EntregaRespostaDTO> entregasDTO = entregaRespostaBuilder.montarListaComFiltro(
	    	    entregas.stream(),
	    	    equipamento -> !equipamento.entregue()
	    	);

	    if (entregasDTO.isEmpty()) {
	        throw new IllegalArgumentException("Não foram encontradas entregas com equipamentos pendentes no período informado.");
	    }

	    long totalSolicitados = entregaRepository.contarTotalEquipamentosSolicitados(inicio, fim);
	    long totalEntregues = entregaRepository.contarTotalEquipamentosEntregues(inicio, fim);
	    long totalPendentes = totalSolicitados - totalEntregues;

	    return entregaRespostaBuilder.montarPagina(
	            totalSolicitados,
	            totalEntregues,
	            totalPendentes,
	            entregasDTO,
	            entregas.getNumber(),
	            entregas.getTotalPages(),
	            entregas.getTotalElements()
	            );
	}
	
	public EntregaRespostaPaginaDTO listarPrevisaaoEntregaPendentePorTipo(String tipoEquipamento, LocalDate inicio,
			LocalDate fim, Pageable paginacao) {
		validarIntervaloDatas(inicio, fim);

	    TipoEquipamento tipo = tipoEquipamentoRepository
	        .findByNomeIgnoreCase(tipoEquipamento)
	        .orElseThrow(() -> new TipoEquipamentoNaoEncontradoException("Tipo de equipamento '" + tipoEquipamento + "' não encontrado."));

	    Page<Entrega> entregas = entregaRepository.findEntregasPorTipoEquipamento(tipo, inicio, fim, paginacao);

	    List<EntregaRespostaDTO> entregasDTO = entregaRespostaBuilder.montarListaComFiltro(
                entregas.stream(),
                equipamento -> equipamento.tipoEquipamento().equalsIgnoreCase(tipo.getNome())
        );
	    
	    if (entregasDTO.isEmpty()) {
            throw new IllegalArgumentException("Não foram encontradas entregas com equipamentos do tipo informado no período.");
        }

	    long totalSolicitados = entregaRepository.contarTotalEquipamentosSolicitados(inicio, fim);
	    long totalEntregues = entregaRepository.contarTotalEquipamentosEntregues(inicio, fim);
	    long totalPendentes = totalSolicitados - totalEntregues;

	    return entregaRespostaBuilder.montarPagina(
		        totalSolicitados,
		        totalEntregues,
		        totalPendentes,
		        entregasDTO,
		        entregas.getNumber(),
		        entregas.getTotalPages(),
		        entregas.getTotalElements()
		        );
	}
	
	public EntregaRespostaPaginaDTO listarEquipamentosEntregues(LocalDate inicio, LocalDate fim, Pageable paginacao) {
	    validarIntervaloDatas(inicio, fim);

	    Page<Entrega> entregas = entregaRepository.findEntregasComEquipamentosEntregues(inicio, fim, paginacao);

	    List<EntregaRespostaDTO> entregasDTO = entregaRespostaBuilder.montarListaComFiltro(
                entregas.stream(),
                EquipamentoEntregaDTO::entregue
        );

        if (entregasDTO.isEmpty()) {
            throw new IllegalArgumentException("Não foram encontradas entregas com equipamentos entregues no período informado.");
        }

        long totalSolicitados = entregaRepository.contarTotalEquipamentosSolicitados(inicio, fim);
        long totalEntregues = entregaRepository.contarTotalEquipamentosEntregues(inicio, fim);
        long totalPendentes = totalSolicitados - totalEntregues;

	    return entregaRespostaBuilder.montarPagina(
		    		totalSolicitados,
		    		totalEntregues,
		    		totalPendentes,
		    		entregasDTO,
		    		entregas.getNumber(),
		    		entregas.getTotalPages(),
		    		entregas.getTotalElements()
	    			);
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

	public void confirmarEquipamento(@Valid EntregaConfirmarEquipamentoDTO dto) {
		
		EquipamentoEntrega equipamentoEntrega = entregaRepository
										.buscarEquipamentoEntregaPorId(dto.idEquipamento())
										.orElseThrow(() -> new EquipamentoNaoEncontradoException("Equipamento de entrega não encontrado."));
		
		if(equipamentoEntrega.isEntregue()) {
			throw new IllegalStateException("Esse equipamento já foi dado baixa.");
		}
		
		equipamentoEntrega.setEntregue(true);
		
		Equipamento equipamento = new Equipamento();
	    equipamento.setNumeroSerie(dto.numeroSerie());
	    equipamento.setMarca(equipamentoEntrega.getMarca());
	    equipamento.setModelo(equipamentoEntrega.getModelo());
	    equipamento.setTipoEquipamento(equipamentoEntrega.getTipoEquipamento());
	    equipamento.setStatus(STATUS_EQUIPAMENTO.DISPONIVEL);
	    equipamento.setDataAquisicao(LocalDate.now());
	    
	    Set<Especificacao> especificacoes = equipamentoEntrega.getEspecificacoes()
	    							.stream().map(espec -> especificacaoRepository
	    											.findByDescricaoIgnoreCaseAndValorIgnoreCase(espec.getDescricao(), espec.getValor())
	    											.orElseThrow(() -> new EspecificacaoNaoEncontradaException("\"Especificação não encontrada: \" + e.getDescricao()")))
	    							.collect(Collectors.toSet());
	    
	    equipamento.setEspecificacoes(especificacoes);

	    equipamentoRepository.save(equipamento);
	}


}
