package com.luisandro.segurancacultura.dto;

import lombok.Data;
import java.util.List;

@Data
public class PerfilUtilizadorDTO {
    private UtilizadorResponseDTO utilizador;
    private List<HistoricoQuizDTO> historicoQuizzes;
    private List<ProgressoCategoriaDTO> progressoCategorias;
    private Double mediaProbabilidadeRisco;
    private Long totalVideosAssistidos;
}