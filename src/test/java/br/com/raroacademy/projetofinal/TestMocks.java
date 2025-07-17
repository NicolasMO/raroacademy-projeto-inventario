package br.com.raroacademy.projetofinal;

import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.AlocacaoEquipamentoRecebimentoDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRespostaDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.EnderecoRequisicaoDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.model.alocacao.Alocacao;
import br.com.raroacademy.projetofinal.model.alocacao.AlocacaoEquipamento;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.colaborador.EnderecoColaborador;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;

import java.sql.Date;
import java.time.LocalDate;
import java.time.Month;

public class TestMocks {

    public static Colaborador novoColaborador() {
        return new Colaborador (
                null,
                "Mateus",
                "mateusteste@gmail.com",
                "12345678910",
                "Dev Junior",
                "(31) 988881111",
                Date.valueOf("2025-08-01"),
                Date.valueOf("2026-08-01"),
                true,
                null
        );
    }

    public static Colaborador novoColaborador2() {
        return new Colaborador (
                null,
                "João",
                "joaoteste@gmail.com",
                "32165498701",
                "Dev Junior",
                "(31) 988881111",
                Date.valueOf("2025-08-01"),
                Date.valueOf("2026-08-01"),
                true,
                null
        );
    }

    public static EnderecoColaborador novoEndereco() {
        return new EnderecoColaborador(
                null,
                "Residência",
                "Rua Exemplo",
                "Bairro Central",
                "MG",
                "Minas Gerais",
                "30330-000",
                "Belo Horizonte",
                null
        );
    }

    public static EnderecoColaborador novoEndereco2() {
        return new EnderecoColaborador(
                null,
                "Residência",
                "Rua Dois",
                "Bairro Central",
                "MG",
                "Minas Gerais",
                "31313-111",
                "Belo Horizonte",
                null
        );
    }

    public static ColaboradorRequisicaoDTO novaRequisicaoColaborador() {
        return new ColaboradorRequisicaoDTO(
                "João",
                "joaoteste@gmail.com",
                "32165498701",
                "Dev Junior",
                "(31) 988881111",
                new EnderecoRequisicaoDTO(
                        "32809-232",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                ),
                Date.valueOf("2025-08-01"),
                Date.valueOf("2026-08-01")
        );
    }

    public static TipoEquipamento novoTipoEquipamento() {
        return new TipoEquipamento(
                null,
                "Celular",
                5,
                20
        );
    }

    public static Especificacao novaEspecificacao() {
        return new Especificacao(
                null,
                "Armazenamento",
                "16 GB",
                null
        );
    }

    public static Equipamento novoEquipamento() {
        return new Equipamento(
                "SG001",
                "Galaxy S20",
                "Samsung",
                LocalDate.of(2022, Month.JUNE, 14),
                4,
                STATUS_EQUIPAMENTO.DISPONIVEL,
                null,
                null
        );
    }

    public static Alocacao novaAlocacao() {
        return new Alocacao(
                null,
                null,
                null,
                LocalDate.of(2025, Month.AUGUST, 1),
                LocalDate.of(2025, Month.AUGUST, 8),
                LocalDate.of(2025, Month.AUGUST, 8),
                LocalDate.of(2026, Month.AUGUST, 8),
                LocalDate.of(2026, Month.AUGUST, 8)
        );
    }

    public static Alocacao novaAlocacao2() {
        return new Alocacao(
                null,
                null,
                null,
                LocalDate.of(2025, Month.AUGUST, 5),
                LocalDate.of(2025, Month.AUGUST, 8),
                LocalDate.of(2025, Month.AUGUST, 8),
                LocalDate.of(2026, Month.AUGUST, 8),
                LocalDate.of(2026, Month.AUGUST, 8)
        );
    }

    public static AlocacaoRequisicaoDTO novaRequisicaoAlocacao(Alocacao alocacao) {
        return new AlocacaoRequisicaoDTO(
                alocacao.getEquipamento().getNumeroSerie(),
                alocacao.getColaborador().getId(),
                alocacao.getDataEnvio(),
                null,
                alocacao.getDataEntregaPrevista(),
                null,
                alocacao.getDataDevolucaoPrevista()
        );
    }

    public static AlocacaoRequisicaoDTO novaRequisicaoAlocacaoSemColaborador(Alocacao alocacao) {
        return new AlocacaoRequisicaoDTO(
                alocacao.getEquipamento().getNumeroSerie(),
                null,
                alocacao.getDataEnvio(),
                null,
                alocacao.getDataEntregaPrevista(),
                null,
                alocacao.getDataDevolucaoPrevista()
        );
    }

    public static AlocacaoEquipamento novaAlocacaoEquipamento() {
        return new AlocacaoEquipamento(
                null,
                null,
                null,
                LocalDate.of(2025, Month.AUGUST, 8),
                LocalDate.of(2025, Month.AUGUST, 8),
                LocalDate.of(2026, Month.AUGUST, 8),
                LocalDate.of(2026, Month.AUGUST, 8),
                false,
                STATUS_EQUIPAMENTO.DISPONIVEL,
                "Teste"
        );
    }

    public static AlocacaoEquipamento novoEquipamentoAlocado() {
        return new AlocacaoEquipamento(
                null,
                null,
                null,
                LocalDate.of(2025, Month.AUGUST, 8),
                LocalDate.of(2025, Month.AUGUST, 8),
                LocalDate.of(2026, Month.AUGUST, 8),
                LocalDate.of(2026, Month.AUGUST, 8),
                false,
                STATUS_EQUIPAMENTO.ALOCADO,
                "Teste"
        );
    }

    public static AlocacaoEquipamentoRecebimentoDTO novoRecebimento(AlocacaoEquipamento alocacaoEquipamento, Equipamento equipamento) {
        return new AlocacaoEquipamentoRecebimentoDTO(
                alocacaoEquipamento.getId(),
                equipamento.getNumeroSerie(),
                STATUS_EQUIPAMENTO.ALOCADO,
                "Teste"
        );
    }
}
