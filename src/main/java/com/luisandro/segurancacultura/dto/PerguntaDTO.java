package com.luisandro.segurancacultura.dto;

import lombok.Data;
import java.util.List;

@Data
public class PerguntaDTO {
    private Long id;
    private String texto;
    private String categoria;
    private String dica;
    private List<OpcaoDTO> opcoes;
}