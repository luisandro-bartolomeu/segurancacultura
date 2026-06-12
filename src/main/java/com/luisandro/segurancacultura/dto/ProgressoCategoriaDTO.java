package com.luisandro.segurancacultura.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProgressoCategoriaDTO {
    private String categoria;
    private String nivel;
    private Integer totalVideosAssistidos;
    private LocalDateTime dataAtualizacao;
}