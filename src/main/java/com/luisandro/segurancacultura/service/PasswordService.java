package com.luisandro.segurancacultura.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PasswordService {

    private final PasswordEncoder encoder;

    public String encriptar(String password) {
        return encoder.encode(password);
    }

    public boolean verificar(String passwordRaw, String passwordHash) {
        return encoder.matches(passwordRaw, passwordHash);
    }
}