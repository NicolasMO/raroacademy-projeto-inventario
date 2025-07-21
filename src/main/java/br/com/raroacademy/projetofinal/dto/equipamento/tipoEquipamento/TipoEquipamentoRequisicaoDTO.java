package br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import br.com.raroacademy.projetofinal.config.desserializador.DesserializadorInteiro;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "DTO de requisição para cadastro do tipo do equipamento")
public record TipoEquipamentoRequisicaoDTO(
		@NotNull(message = "O nome é obrigatório")
		@NotBlank(message = "O nome não pode ser vazio")
        @Schema(description = "Nome do tipo do equipamento a ser cadastrado")
        String nome,
        
        @JsonDeserialize(using = DesserializadorInteiro.class)
        @NotNull(message = "O tempo de configuração é obrigatório")
        @Min(value = 0, message = "O tempo de configuração deve ser 0 ou maior.")
        @Schema(description = "Tempo de configuração do tipo do equipamento a ser cadastrado")
        Integer tempoConfiguracao,
        
        @JsonDeserialize(using = DesserializadorInteiro.class)
        @Min(value = 0, message = "O estoque mínimo deve ser 0 ou maior.")
        @Schema(description = "Estoque mínimo do tipo do equipamento a ser cadastrado")
        Integer estoqueMinimo
) {}
