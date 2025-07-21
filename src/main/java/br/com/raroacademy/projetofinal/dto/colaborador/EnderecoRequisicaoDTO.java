package br.com.raroacademy.projetofinal.dto.colaborador;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "DTO para cadastrar os dados do endereço")
public record EnderecoRequisicaoDTO(

        @NotBlank(message = "O CEP é obrigatório.")
        @Pattern(regexp = "\\d{5}-\\d{3}", message = "Formato do CEP inválido. Ex: 70000-000")
        @Schema(description = "CEP do endereço a ser cadastrado")
        String cep,

        @Schema(description = "Tipo do endereço a ser cadastrado")
        String tipo_endereco,

        @Schema(description = "Logradouro do endereço a ser cadastrado")
        String logradouro,

        @Schema(description = "Bairro do endereço a ser cadastrado")
        String bairro,

        @Schema(description = "UF do endereço a ser cadastrado")
        String uf,

        @Schema(description = "Estado do endereço a ser cadastrado")
        String estado,

        @Schema(description = "Região do endereço a ser cadastrado")
        String regiao
) {}