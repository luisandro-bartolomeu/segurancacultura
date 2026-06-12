package com.luisandro.segurancacultura.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Entity
@Table(name = "opcao_resposta")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OpcaoResposta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String texto;

    @Column(nullable = false)
    private Boolean correta;

    @Column(name = "peso_risco")
    private Integer pesoRisco;

    @ManyToOne
    @JoinColumn(name = "id_pergunta", nullable = false)
    private Pergunta pergunta;

    @OneToMany(mappedBy = "opcao")
    private List<RespostaUtilizador> respostas;

    @OneToOne(mappedBy = "opcaoResposta", cascade = CascadeType.ALL)
    private ErroVideo erroVideo;
}