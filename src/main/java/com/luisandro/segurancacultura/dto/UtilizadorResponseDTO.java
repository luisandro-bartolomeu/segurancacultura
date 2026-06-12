package com.luisandro.segurancacultura.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class UtilizadorResponseDTO {
    private UUID id;
    private String nome;
    private String email;
    private String perfil;
    private LocalDateTime dataRegisto;
}