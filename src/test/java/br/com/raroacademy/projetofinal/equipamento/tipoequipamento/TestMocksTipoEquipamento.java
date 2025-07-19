package br.com.raroacademy.projetofinal.equipamento.tipoequipamento;

import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;

public class TestMocksTipoEquipamento {

    public static TipoEquipamento tipo(String nome, int tempoConfiguracao, int estoqueMinimo) {
        return new TipoEquipamento(null, nome, tempoConfiguracao, estoqueMinimo);
    }

    public static TipoEquipamento novoTipo1() {
        return tipo("Celular", 5, 20);
    }

    public static TipoEquipamento novoTipo2() {
        return tipo("Notebook", 10, 50);
    }

    public static TipoEquipamentoRequisicaoDTO novaRequisicaoTipo(String nome, int tempoConfiguracao, int estoqueMinimo) {
        return new TipoEquipamentoRequisicaoDTO(nome, tempoConfiguracao, estoqueMinimo);
    }

}