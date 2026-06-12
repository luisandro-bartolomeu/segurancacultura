package com.luisandro.segurancacultura.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class QuizDTO {
    private Long id;
    private String titulo;
    private String descricao;
    private LocalDate dataCriacao;
    private Long totalPerguntas;
}