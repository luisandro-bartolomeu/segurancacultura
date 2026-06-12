package com.luisandro.segurancacultura.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegistoEspecialistaDTO {
    
    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 3, max = 100, message = "Nome deve ter entre 3 e 100 caracteres")
    @Pattern(regexp = "^[a-zA-ZÀ-ÿ\\s]+$", message = "Nome deve conter apenas letras")
    private String nome;
    
    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email deve ser válido")
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "Email inválido")
    private String email;
    
    @NotBlank(message = "Password é obrigatória")
    @Size(min = 8, max = 100, message = "Password deve ter entre 8 e 100 caracteres")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$", 
             message = "Password deve conter pelo menos uma letra maiúscula, uma minúscula, um número e um caractere especial")
    private String password;
    
    @Size(max = 100, message = "Certificação não pode exceder 100 caracteres")
    private String certificacao;
    
    @Size(max = 100, message = "Instituição não pode exceder 100 caracteres")
    private String instituicao;
}