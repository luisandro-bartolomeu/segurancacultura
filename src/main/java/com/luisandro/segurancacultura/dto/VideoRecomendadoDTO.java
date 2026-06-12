package com.luisandro.segurancacultura.dto;

import lombok.Data;

@Data
public class VideoRecomendadoDTO {
    private Long videoId;
    private String titulo;
    private String url;
    private Integer duracaoSegundos;
    private String categoria;
    private Boolean visualizado;
}