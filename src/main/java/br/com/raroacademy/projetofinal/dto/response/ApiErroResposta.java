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

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getErro() { return erro; }
    public void setErro(String erro) { this.erro = erro; }

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public List<String> getDetalhes() { return detalhes; }
    public void setDetalhes(List<String> detalhes) { this.detalhes = detalhes; }
}
