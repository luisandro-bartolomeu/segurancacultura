package com.luisandro.segurancacultura.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordRequest {

    @NotBlank(message = "A senha atual é obrigatória")
    private String oldPassword;

    @NotBlank(message = "A nova senha é obrigatória")
    private String newPassword;
}
