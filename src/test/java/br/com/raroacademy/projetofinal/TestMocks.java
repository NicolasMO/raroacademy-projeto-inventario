package br.com.raroacademy.projetofinal;

import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoAtualizarDatasDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoConfirmacaoColaboradorDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.alocacaoEquipamento.*;
import br.com.raroacademy.projetofinal.dto.colaborador.*;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.model.alocacao.Alocacao;
import br.com.raroacademy.projetofinal.model.alocacao.EquipamentoAlocado;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.colaborador.EnderecoColaborador;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;

import java.sql.Date;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class TestMocks {

    public static Colaborador novoColaborador() {
        return new Colaborador (
                1L,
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
                2L,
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

    public static ColaboradorRespostaDTO novaRespostaDTO() {
        return new ColaboradorRespostaDTO(
                5L,
                "Maicon",
                "maicon@email.com",
                "123",
                "Dev",
                "6199",
                Date.valueOf("2025-07-15"),
                Date.valueOf("2025-08-15"),
                null
        );
    }

    public static ColaboradorRespostaDTO novaRespostaDTO2() {
        return new ColaboradorRespostaDTO(
                1L,
                "Maicon",
                "maicon@email.com",
                "123",
                "Dev",
                "61",
                Date.valueOf("2025-07-15"),
                null,
                null
        );
    }

    public static ColaboradorRespostaDTO novaRespostaDTO3() {
        return new ColaboradorRespostaDTO(
                2L,
                "Inativo",
                "inativo@email.com",
                "321",
                "Tester",
                "62",
                Date.valueOf("2025-07-15"),
                null,
                null
        );
    }

    public static ColaboradorRespostaDTO novaRespostaDTO4(Date data) {
        return new ColaboradorRespostaDTO(
                3L,
                "Novo",
                "novo@email.com",
                "999",
                "Analista",
                "63",
                data,
                null,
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

    public static EnderecoRequisicaoDTO enderecoRequisicaoDTO() {
        return new EnderecoRequisicaoDTO(
                "70200-001",
                "Residencial",
                "SQN 204 Bloco A",
                "Asa Norte",
                "DF",
                "Distrito Federal",
                "Centro-Oeste"
        );
    }

    public static ColaboradorRequisicaoDTO novaRequisicaoColaborador() {
        return new ColaboradorRequisicaoDTO(
                "Maicon Oliveira",
                "maicon.oliveira@email.com",
                "12345678901",
                "Desenvolvedor Back-End",
                "(61) 99999-1234",
                enderecoRequisicaoDTO(),
                Date.valueOf("2024-07-15"),
                Date.valueOf("2025-07-15")
        );
    }

    public static ColaboradorRequisicaoDTO novaRequisicaoColaboradorAtualizado() {
        return new ColaboradorRequisicaoDTO(
                "João Segundo",
                "joaoteste2@gmail.com",
                "32165498701",
                "Dev Senior",
                "(31) 998881111",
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
                Date.valueOf("2027-08-01")
        );
    }

    public static ColaboradorAtualizacaoParcialDTO novaRequisicaoAtualizaParcial() {
        return new ColaboradorAtualizacaoParcialDTO(
                "Maicon Oliveira",
                "maicon.oliveira@email.com",
                "12345678901",
                "Desenvolvedor Back-End",
                "(61) 99999-1234",
                Date.valueOf("2024-07-15"),
                Date.valueOf("2025-07-15"),
                new EnderecoParcialDTO(
                        "70200-001",
                        "Residencial"
                )
        );
    }

    public static ColaboradorRequisicaoDTO novaRequisicaoColaborador2() {
        return new ColaboradorRequisicaoDTO(
                "Mateus",
                "mateusteste@gmail.com",
                "12345678910",
                "Dev Junior",
                "(31) 999990000",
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

    public static TipoEquipamentoRequisicaoDTO novaRequisicaoTipoEquipamento() {
        return new TipoEquipamentoRequisicaoDTO(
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

    public static EspecificacaoRequisicaoDTO novaRequisicaoEspecificacao() {
        return new EspecificacaoRequisicaoDTO(
                "Armazenamento",
                "16 GB"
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

    public static EquipamentoRequisicaoDTO novaRequisicaoEquipamento() {
        return new EquipamentoRequisicaoDTO(
                "SG001",
                "Galaxy S20",
                "Samsung",
                LocalDate.of(2022, Month.JUNE, 14),
                STATUS_EQUIPAMENTO.ENVIADO,
                1L,
                new ArrayList<>(List.of(1L))
        );
    }

    public static EquipamentoRequisicaoDTO novaRequisicaoEquipamento2() {
        return new EquipamentoRequisicaoDTO(
                "SG002",
                "Galaxy S20",
                "Samsung",
                LocalDate.of(2022, Month.JUNE, 14),
                STATUS_EQUIPAMENTO.ENVIADO,
                1L,
                new ArrayList<>(List.of(1L))
        );
    }

    public static Alocacao novaAlocacao() {
        return new Alocacao(
                1L,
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
                2L,
                null,
                null,
                LocalDate.of(2025, Month.AUGUST, 5),
                LocalDate.of(2025, Month.AUGUST, 8),
                LocalDate.of(2025, Month.AUGUST, 8),
                LocalDate.of(2026, Month.AUGUST, 8),
                LocalDate.of(2026, Month.AUGUST, 8)
        );
    }

    public static AlocacaoRequisicaoDTO novaRequisicaoAlocacao() {
        return new AlocacaoRequisicaoDTO(
                "SG001",
                1L,
                LocalDate.of(2025, Month.AUGUST, 1),
                null,
                LocalDate.of(2025, Month.AUGUST, 8),
                null,
                LocalDate.of(2026, Month.AUGUST, 8)
        );
    }

    public static AlocacaoRequisicaoDTO novaRequisicaoAlocacao2() {
        return new AlocacaoRequisicaoDTO(
                "SG002",
                1L,
                LocalDate.of(2025, Month.AUGUST, 1),
                null,
                LocalDate.of(2025, Month.AUGUST, 8),
                null,
                LocalDate.of(2026, Month.AUGUST, 8)
        );
    }

    public static AlocacaoAtualizarDatasDTO novaData() {
        return new AlocacaoAtualizarDatasDTO(
                LocalDate.of(2025, Month.AUGUST, 9)
        );
    }

    public static AlocacaoRequisicaoDTO novaRequisicaoAlocacaoSemColaborador() {
        return new AlocacaoRequisicaoDTO(
                "SG001",
                null,
                LocalDate.of(2025, Month.AUGUST, 1),
                null,
                LocalDate.of(2025, Month.AUGUST, 8),
                null,
                LocalDate.of(2026, Month.AUGUST, 8)
        );
    }

    public static EquipamentoAlocado novoEquipamentoAlocado() {
        return new EquipamentoAlocado(
                1L,
                new Equipamento(
                        "SG001",
                        "Galaxy S20",
                        "Samsung",
                        LocalDate.of(2022, Month.JUNE, 14),
                        4,
                        STATUS_EQUIPAMENTO.DISPONIVEL,
                        novoTipoEquipamento(),
                        Set.of(novaEspecificacao())
                ),
                new Colaborador(
                        1L,
                        "Mateus",
                        "mateusteste@gmail.com",
                        "12345678910",
                        "Dev Junior",
                        "(31) 988881111",
                        Date.valueOf("2025-08-01"),
                        Date.valueOf("2026-08-01"),
                        true,
                        novoEndereco()
                ),
                LocalDate.of(2025, Month.AUGUST, 8),
                LocalDate.of(2025, Month.AUGUST, 8),
                LocalDate.of(2026, Month.AUGUST, 8),
                LocalDate.of(2026, Month.AUGUST, 8),
                false,
                STATUS_EQUIPAMENTO.DISPONIVEL,
                "Teste"
        );
    }

    public static EquipamentoAlocadoRespostaDTO novaRespostaAlocado() {
        return new EquipamentoAlocadoRespostaDTO(
                1L,
                "SG001",
                "Samsung S20",
                "Samsung",
                "Mateus",
                LocalDate.of(2025, Month.AUGUST, 1),
                null,
                LocalDate.of(2026, Month.AUGUST, 1),
                null,
                false,
                STATUS_EQUIPAMENTO.ALOCADO,
                "Teste"
        );
    }

    public static EquipamentoAlocadoRelatorioDTO novoRelatrioAlocado() {
        return new EquipamentoAlocadoRelatorioDTO(
                1L,
                0L,
                0L,
                0,
                1,
                1,
                10,
                new ArrayList<>(List.of(novaRespostaAlocado()))
        );
    }

    public static EquipamentoAlocadoRecebimentoDTO novoRecebimento() {
        return new EquipamentoAlocadoRecebimentoDTO(
                1L,
                "SG001",
                LocalDate.of(2026, Month.AUGUST, 1),
                STATUS_EQUIPAMENTO.ALOCADO,
                "Teste"
        );
    }

    public static EquipamentoAlocadoResumoProjection novoAlocadoResumo() {
        return new EquipamentoAlocadoResumoProjection(

        ) {
            @Override
            public Long getTotalPrevisto() {
                return 1L;
            }

            @Override
            public Long getTotalEntregue() {
                return 0L;
            }

            @Override
            public Long getTotalPendente() {
                return 0L;
            }
        };
    }

    public static AlocacaoConfirmacaoColaboradorDTO novaConfirmacaoAlocadoColaborador() {
        return new AlocacaoConfirmacaoColaboradorDTO(
                LocalDate.of(2026, Month.AUGUST, 1),
                LocalDate.of(2026, Month.AUGUST, 1)
        );
    }

    public static EquipamentoDevolucaoDTO novaDevolucao() {
        return new EquipamentoDevolucaoDTO(
                "Teste",
                LocalDate.of(2026, Month.AUGUST, 1)
        );
    }
}
