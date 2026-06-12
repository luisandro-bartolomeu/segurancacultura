package com.luisandro.segurancacultura.dto;

import com.luisandro.segurancacultura.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private UUID id;
    private String nome;
    private String email;
    private Role role;
}
