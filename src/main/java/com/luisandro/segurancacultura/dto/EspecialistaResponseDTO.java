package com.luisandro.segurancacultura.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class EspecialistaResponseDTO {
    private UUID id;
    private String nome;
    private String email;
    private String certificacao;
    private String instituicao;
}