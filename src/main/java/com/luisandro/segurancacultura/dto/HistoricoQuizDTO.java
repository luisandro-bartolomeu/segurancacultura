package com.luisandro.segurancacultura.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HistoricoQuizDTO {
    private Long quizId;
    private String tituloQuiz;
    private Integer pontuacao;
    private String nivel;
    private Integer probabilidadeHackeado;
    private LocalDateTime dataRealizacao;
}