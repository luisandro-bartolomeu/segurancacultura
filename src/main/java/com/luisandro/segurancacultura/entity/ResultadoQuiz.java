package com.luisandro.segurancacultura.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "resultado_quiz")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResultadoQuiz {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "id_utilizador", nullable = false)
    private Utilizador utilizador;

    @ManyToOne
    @JoinColumn(name = "id_quiz", nullable = false)
    private Quiz quiz;

    private Integer pontuacao;

    @Column(length = 20)
    private String nivel;

    @Column(name = "probabilidade_hackeado")
    private Integer probabilidadeHackeado;

    @Column(name = "data_realizacao", nullable = false)
    private LocalDateTime dataRealizacao;

    @OneToMany(mappedBy = "resultadoQuiz", cascade = CascadeType.ALL)
    private List<RecomendacaoVideo> recomendacoes;

    @PrePersist
    protected void onCreate() {
        dataRealizacao = LocalDateTime.now();
    }
}