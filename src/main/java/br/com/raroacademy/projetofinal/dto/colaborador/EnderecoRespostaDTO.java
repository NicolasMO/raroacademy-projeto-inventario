package br.com.raroacademy.projetofinal.dto.colaborador;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO para resposta ao cadastro dos dados do endereço")
public record EnderecoRespostaDTO(
        @Schema(description = "Logradouro do endereço cadastrado")
        String logradouro,
        @Schema(description = "Bairro do endereço cadastrado")
        String bairro,
        @Schema(description = "UF do endereço cadastrado")
        String uf,
        @Schema(description = "Estado do endereço cadastrado")
        String estado,
        @Schema(description = "CEP do endereço cadastrado")
        String cep,
        @Schema(description = "Região do endereço cadastrado")
        String regiao

) {
}
