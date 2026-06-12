package com.luisandro.segurancacultura.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "resposta_utilizador")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RespostaUtilizador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_utilizador", nullable = false)
    private Utilizador utilizador;

    @ManyToOne
    @JoinColumn(name = "id_pergunta", nullable = false)
    private Pergunta pergunta;

    @ManyToOne
    @JoinColumn(name = "id_opcao", nullable = false)
    private OpcaoResposta opcao;

    @ManyToOne
    @JoinColumn(name = "id_resultado_quiz")
    private ResultadoQuiz resultadoQuiz;

    @Column(name = "data_resposta", nullable = false)
    private LocalDateTime dataResposta;

    @PrePersist
    protected void onCreate() {
        dataResposta = LocalDateTime.now();
    }
}