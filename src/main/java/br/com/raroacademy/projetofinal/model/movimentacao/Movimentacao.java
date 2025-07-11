package br.com.raroacademy.projetofinal.model.movimentacao;

import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "movimentacao")
@Data
public class Movimentacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToMany
    @JoinColumn(name = "numeroSerie")
    private Equipamento equipamento;

//    @OneToOne
//    @JoinColumn(name = "id")
//    private Colaborador colaborador;

    @Column(name = "data_envio")
    private LocalDate dataEnvio;

    @Column(name = "data_entrega")
    private LocalDate dataEntrega;

    @Column(name = "data_entrega_prevista")
    private LocalDate dataEntregaPrevista;

    @Column(name = "data_devolucao")
    private LocalDate dataDevolucao;

    @Column(name = "data_devolucao_prevista")
    private LocalDate dataDevolucaoPrevista;

    public Movimentacao(
            Equipamento equipamento,
//            Colaborador colaborador,
            LocalDate dataEnvio,
            LocalDate dataEntrega,
            LocalDate dataEntregaPrevista,
            LocalDate dataDevolucao,
            LocalDate dataDevolucaoPrevista
    ) {
        this.equipamento = equipamento;
//        this.colaborador = colaborador;
        this.dataEnvio = dataEnvio;
        this.dataEntrega = dataEntrega;
        this.dataEntregaPrevista = dataEntregaPrevista;
        this.dataDevolucao = dataDevolucao;
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
    }
}
