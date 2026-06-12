package com.luisandro.segurancacultura.dto;

import lombok.Data;

@Data
public class CriarVideoDTO {
    private String titulo;
    private String url;
    private Integer duracaoSegundos;
    private String categoria;
}