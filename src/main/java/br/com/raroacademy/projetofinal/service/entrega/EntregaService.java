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
import br.com.raroacademy.projetofinal.repository.entrega.EquipamentoEntregaRepository;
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
    private EquipamentoEntregaRepository equipamentoEntregaRepository;
    
    @Autowired
    private EquipamentoRepository equipamentoRepository;
    
    public void solicitarEntrega(EntregaRequisicaoDTO dto) {
    	Entrega entrega = new Entrega();
    	entrega.setDataSolicitacao(dto.dataSolicitacao());
    	entrega.setStatus(STATUS_ENTREGA.SOLICITADO);
    	entrega.setDataPrevisaoEntrega(dto.dataSolicitacao().plusDays(7));
    	
    	Set<EquipamentoEntrega> equipamentos = new HashSet<>();
    	
    	for (EquipamentoEntregaDTO equipDTO : dto.equipamentos()) {
    		TipoEquipamento tipoEquipamento = tipoEquipamentoRepository
    				.findByNomeIgnoreCase(equipDTO.tipoEquipamento())
    				.orElseThrow(() -> new TipoEquipamentoNaoEncontradoException(null));
    		
    		EquipamentoEntrega equipamentoEntrega = new EquipamentoEntrega();
            equipamentoEntrega.setEntrega(entrega);
            equipamentoEntrega.setModelo(equipDTO.modelo());
            equipamentoEntrega.setMarca(equipDTO.marca());
            equipamentoEntrega.setTipoEquipamento(tipoEquipamento);
            equipamentoEntrega.setEntregue(false);
            
            Set<EquipamentoEntregaEspecificacao> especificacoes = equipDTO.especificacoes().stream()
            	    .map(especDTO -> {
            	        Especificacao especExistente = especificacaoRepository
            	            .findByDescricaoIgnoreCaseAndValorIgnoreCase(especDTO.descricao(), especDTO.valor())
            	            .orElseThrow(() -> new EspecificacaoNaoEncontradaException("Especificação '" + especDTO.descricao() + ": " + especDTO.valor() + "' não encontrada."));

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
    
    public List<EntregaRespostaDTO> listarTodasEntregas() {
        List<Entrega> entregas = entregaRepository.findAll();

        return entregas.stream().map(entrega -> new EntregaRespostaDTO(
                entrega.getId(),
                entrega.getDataSolicitacao(),
                entrega.getDataPrevisaoEntrega(),
                entrega.getDataEntrega(),
                entrega.getStatus().name(),
                entrega.getEquipamentos().stream().map(equip -> new EquipamentoEntregaDTO(
                        equip.getModelo(),
                        equip.getMarca(),
                        equip.getTipoEquipamento().getNome(),
                        equip.isEntregue(),
                        equip.getEspecificacoes().stream().map(espec -> new EquipamentoEntregaEspecificacaoDTO(
                                espec.getDescricao(),
                                espec.getValor()
                        )).collect(Collectors.toList())
                )).collect(Collectors.toList())
        )).collect(Collectors.toList());
    }

    public Page<EntregaRespostaDTO> listarEntregasPorPeriodo(LocalDate inicio, LocalDate fim, Pageable pageable) {
    	if (ChronoUnit.DAYS.between(inicio, fim) > 90) {
            throw new IllegalArgumentException("O intervalo de datas não pode ser maior que 90 dias.");
        }

        Page<Entrega> pagina = entregaRepository
            .findByDataSolicitacaoBetween(inicio, fim, pageable);
        
        if (pagina.isEmpty()) {
            throw new NenhumaEntregaEncontradaException("Não há entregas no período informado.");
        }

        return pagina.map(entrega -> new EntregaRespostaDTO(
            entrega.getId(),
            entrega.getDataSolicitacao(),
            entrega.getDataPrevisaoEntrega(),
            entrega.getDataEntrega(),
            entrega.getStatus().name(),
            entrega.getEquipamentos().stream().map(equip -> new EquipamentoEntregaDTO(
                equip.getModelo(),
                equip.getMarca(),
                equip.getTipoEquipamento().getNome(),
                equip.isEntregue(),
                equip.getEspecificacoes().stream().map(espec -> new EquipamentoEntregaEspecificacaoDTO(
                    espec.getDescricao(), espec.getValor()
                )).collect(Collectors.toList())
            )).collect(Collectors.toList())
        ));
    }
    /*
    @Transactional
    public void confirmarEntrega(EntregaConfirmarEquipamentoDTO dto) {
        EquipamentoEntrega equipamentoEntrega = equipamentoEntregaRepository.findById(dto.idEquipamentoEntrega())
            .orElseThrow(() -> new EntityNotFoundException("Equipamento não encontrado na entrega"));

        if (equipamentoEntrega.isEntregue()) {
            throw new BusinessException("Este equipamento já foi entregue");
        }

        // Criar novo equipamento com número de série
        Equipamento equipamento = new Equipamento();
        equipamento.setNumeroSerie(dto.numeroSerie());
        equipamento.setMarca(equipamentoEntrega.getMarca());
        equipamento.setModelo(equipamentoEntrega.getModelo());
        equipamento.setTipoEquipamento(equipamentoEntrega.getTipoEquipamento());
        equipamento.setStatus(STATUS_EQUIPAMENTO.DISPONIVEL); // seu enum
        equipamento.setDataAquisicao(LocalDate.now());

        equipamentoRepository.save(equipamento);

        // Salvar as especificações
        for (EquipamentoEntregaEspecificacao especEntrega : equipamentoEntrega.getEspecificacoes()) {
            Especificacao espec = especificacaoRepository
                .findByDescricaoIgnoreCaseAndValorIgnoreCase(
                    especEntrega.getDescricao(),
                    especEntrega.getValor()
                )
                .orElseThrow(() -> new BusinessException("Especificação não encontrada"));

            EquipamentoEspecificacao equipamentoEspec = new EquipamentoEspecificacao();
            equipamentoEspec.setEquipamento(equipamento);
            equipamentoEspec.setEspecificacao(espec);

            equipamentoEspecificacaoRepository.save(equipamentoEspec);
        }

        // Atualiza como entregue
        equipamentoEntrega.setEntregue(true);
        equipamentoEntregaRepository.save(equipamentoEntrega);
    }
	*/
}
