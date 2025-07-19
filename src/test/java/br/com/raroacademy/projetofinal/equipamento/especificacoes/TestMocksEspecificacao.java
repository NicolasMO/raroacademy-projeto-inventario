package br.com.raroacademy.projetofinal.equipamento.especificacoes;

import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;

public class TestMocksEspecificacao {

	public static Especificacao especificacao(String nome, String valor) {
        return new Especificacao(null, nome, valor, null);
    }

    public static Especificacao novaEspecificacao1() {
        return especificacao("Armazenamento", "16 GB");
    }

    public static Especificacao novaEspecificacao2() {
        return especificacao("Memória RAM", "8 GB");
    }

    public static EspecificacaoRequisicaoDTO novaRequisicaoEspecificacao() {
        return new EspecificacaoRequisicaoDTO("Armazenamento", "16 GB");
    }
    
    public static EspecificacaoRequisicaoDTO novaRequisicaoEspecificacao(String nome, String valor) {
        return new EspecificacaoRequisicaoDTO(nome, valor);
    }

}