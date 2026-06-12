package com.luisandro.segurancacultura.dto;

import lombok.Data;
import java.util.List;

@Data
public class PerguntasQuizDTO {
    private Long quizId;
    private String titulo;
    private List<PerguntaDTO> perguntas;
}