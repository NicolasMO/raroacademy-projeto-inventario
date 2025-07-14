package br.com.raroacademy.projetofinal.service.builder.entrega;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import br.com.raroacademy.projetofinal.dto.entrega.EntregaRespostaDTO;
import br.com.raroacademy.projetofinal.dto.entrega.EntregaRespostaPaginaDTO;
import br.com.raroacademy.projetofinal.dto.entrega.EquipamentoEntregaDTO;
import br.com.raroacademy.projetofinal.mapper.entrega.EntregaMapper;
import br.com.raroacademy.projetofinal.model.entregas.Entrega;


@Component
public class EntregaRespostaBuilder {

	@Autowired
    private EntregaMapper entregaMapper;

	public EntregaRespostaPaginaDTO montarPagina(long totalSolicitados, long totalEntregues, long totalPendentes,
            List<EntregaRespostaDTO> entregasDTO, int numeroPagina, int totalPaginas, long totalElementos
            ) 
	{
            return new EntregaRespostaPaginaDTO(
            		totalSolicitados, 
            		totalEntregues, 
            		totalPendentes,
            		entregasDTO, 
            		numeroPagina, 
            		totalPaginas,
            		totalElementos
            		);
    }
	
	public EntregaRespostaDTO montarEntregaDTO(Long idEntrega, LocalDate dataSolicitacao, LocalDate dataPrevisaoEntrega,
            LocalDate dataEntrega, String status, List<EquipamentoEntregaDTO> equipamentos) 
	{	
		return new EntregaRespostaDTO(
					idEntrega, 
					dataSolicitacao, 
					dataPrevisaoEntrega,
					dataEntrega, 
					status, 
					equipamentos
					);
	}
	
    public EntregaRespostaDTO montarEntregaDTOComFiltro(Entrega entrega, Predicate<EquipamentoEntregaDTO> filtro) {
    	EntregaRespostaDTO dtoEntrega = entregaMapper.paraEntregaRespostaDTO(entrega);

        List<EquipamentoEntregaDTO> filtrados = dtoEntrega.equipamentos().stream()
                .filter(filtro)
                .collect(Collectors.toList());

        return montarEntregaDTO(
        		dtoEntrega.idEntrega(), 
        		dtoEntrega.dataSolicitacao(), 
        		dtoEntrega.dataPrevisaoEntrega(),
        		dtoEntrega.dataEntrega(), 
        		dtoEntrega.status(), 
        		filtrados
        	);
    }

    public List<EntregaRespostaDTO> montarListaComFiltro(Stream<Entrega> entregas, Predicate<EquipamentoEntregaDTO> filtro) {
        return entregas
                .map(e -> montarEntregaDTOComFiltro(e, filtro))
                .filter(dto -> !dto.equipamentos().isEmpty())
                .collect(Collectors.toList());
    }

    public long contarEquipamentos(List<EntregaRespostaDTO> entregas) {
        return entregas.stream()
                .mapToLong(dto -> dto.equipamentos().size())
                .sum();
    }

    public long contarEquipamentosFiltrados(List<EntregaRespostaDTO> entregas, Predicate<EquipamentoEntregaDTO> filtro) {
        return entregas.stream()
                .flatMap(dto -> dto.equipamentos().stream())
                .filter(filtro)
                .count();
    }
    
}
