package com.luisandro.segurancacultura.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Entity
@Table(name = "pergunta")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pergunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String texto;

    @Column(length = 50)
    private String categoria;

    @Column(length = 255)
    private String dica;

    @ManyToOne
    @JoinColumn(name = "id_quiz", nullable = false)
    private Quiz quiz;

    @OneToMany(mappedBy = "pergunta", cascade = CascadeType.ALL)
    private List<OpcaoResposta> opcoes;

    @OneToMany(mappedBy = "pergunta")
    private List<RespostaUtilizador> respostas;
}