package com.luisandro.segurancacultura.dto;

import lombok.Data;

@Data
public class CriarPerguntaDTO {
    private String texto;
    private String categoria;
    private String dica;
}