package br.com.raroacademy.projetofinal.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public class ApiErroResposta {

    private int status;
    private String erro;
    private String mensagem;
    private LocalDateTime dataHora;
    private List<String> detalhes;

    public ApiErroResposta(int status, String erro, String mensagem, List<String> detalhes) {
        this.status = status;
        this.erro = erro;
        this.mensagem = mensagem;
        this.dataHora = LocalDateTime.now();
        this.detalhes = detalhes;
    }
}
