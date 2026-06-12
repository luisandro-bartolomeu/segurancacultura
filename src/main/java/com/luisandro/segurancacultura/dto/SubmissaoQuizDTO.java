package com.luisandro.segurancacultura.dto;

import lombok.Data;
import java.util.List;

@Data
public class SubmissaoQuizDTO {
    private Long quizId;
    private List<RespostaDTO> respostas;
}