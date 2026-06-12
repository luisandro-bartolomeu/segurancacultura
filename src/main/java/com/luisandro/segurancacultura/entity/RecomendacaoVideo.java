package com.luisandro.segurancacultura.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "recomendacao_video")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecomendacaoVideo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_resultado_quiz", nullable = false)
    private ResultadoQuiz resultadoQuiz;

    @ManyToOne
    @JoinColumn(name = "id_video", nullable = false)
    private Video video;

    private Boolean visualizado;

    @Column(name = "data_recomendacao", nullable = false)
    private LocalDateTime dataRecomendacao;

    @PrePersist
    protected void onCreate() {
        dataRecomendacao = LocalDateTime.now();
        if (visualizado == null) visualizado = false;
    }
}