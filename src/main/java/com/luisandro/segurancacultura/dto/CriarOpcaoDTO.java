package com.luisandro.segurancacultura.dto;

import lombok.Data;

@Data
public class CriarOpcaoDTO {
    private String texto;
    private Boolean correta;
    private Integer pesoRisco;
}