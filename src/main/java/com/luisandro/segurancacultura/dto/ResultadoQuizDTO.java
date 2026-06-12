package com.luisandro.segurancacultura.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class ResultadoQuizDTO {
    private UUID id;
    private Integer pontuacao;
    private String nivel;
    private Integer probabilidadeHackeado;
    private LocalDateTime dataRealizacao;
    private List<VideoRecomendadoDTO> videosRecomendados;
}