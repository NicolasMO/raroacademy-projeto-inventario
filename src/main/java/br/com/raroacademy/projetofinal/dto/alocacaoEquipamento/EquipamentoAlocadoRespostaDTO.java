package br.com.raroacademy.projetofinal.dto.alocacaoEquipamento;

import java.time.LocalDate;

import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO para resposta a requisição de listagem de equipamentos alocados")
public record EquipamentoAlocadoRespostaDTO(
		@Schema(description = "Identificador do cadastro")
		Long id,
		@Schema(description = "Número de série do equipamento alocado")
	    String numeroSerie,
		@Schema(description = "Modelo do equipamento alocado")
	    String modelo,
		@Schema(description = "Marca do equipamento alocado")
	    String marca,
		@Schema(description = "Nome do colaborador que está recebendo o equipamento")
	    String nomeColaborador,
		@Schema(description = "Data de entrega prevista do equipamento alocado")
	    LocalDate dataEntregaPrevista,
		@Schema(description = "Data de entrega do equipamento alocado")
	    LocalDate dataEntrega,
		@Schema(description = "Data de devolução prevista do equipamento alocado")
	    LocalDate dataDevolucaoPrevista,
		@Schema(description = "Data de devolução do equipamento alocado")
	    LocalDate dataDevolucao,
		@Schema(description = "Indica se o equipamento foi devolvido ou não")
	    boolean devolvido,
		@Schema(description = "Status do equipamento alocado")
	    STATUS_EQUIPAMENTO status,
		@Schema(description = "Observação pertinente")
	    String observacao
) {}