package com.luisandro.segurancacultura.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class RateLimitConfig {
    // Habilita o cache do Spring que pode ser usado para suportar limites distribuídos ou cache local.
}
