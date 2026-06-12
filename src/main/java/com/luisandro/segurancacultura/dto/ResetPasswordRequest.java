package com.luisandro.segurancacultura.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordRequest {

    @NotBlank(message = "O token de reset é obrigatório")
    private String token;

    @NotBlank(message = "A nova senha é obrigatória")
    private String newPassword;
}
