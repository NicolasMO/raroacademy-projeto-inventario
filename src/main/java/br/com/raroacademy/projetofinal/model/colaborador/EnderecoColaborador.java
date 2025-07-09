package br.com.raroacademy.projetofinal.model.colaborador;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "endereco_colaborador")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EnderecoColaborador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "colaborador_id", nullable = false)
    private Colaborador colaborador_id;

    private String tipo_endereco;

    private String logradouro;

    private String bairro;

    private String uf;

    private String estado;

    private String cep;

    private String regiao;

}
