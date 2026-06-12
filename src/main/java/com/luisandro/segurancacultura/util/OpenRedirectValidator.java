package com.luisandro.segurancacultura.util;

import java.net.URI;
import java.util.List;

public class OpenRedirectValidator {

    private static final List<String> ALLOWED_DOMAINS = List.of(
            "localhost",
            "sua-app-react.com",
            "segurancacultura.com"
    );

    /**
     * Valida se uma URL é segura para redirecionamento.
     * Permite caminhos relativos internos ou hosts contidos na whitelist.
     */
    public static boolean isValidRedirectUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }

        try {
            // Se for caminho relativo interno (e.g. "/quizzes"), é seguro
            if (url.startsWith("/") && !url.startsWith("//")) {
                return true;
            }

            URI uri = new URI(url);
            String host = uri.getHost();

            if (host == null) {
                return false;
            }

            // Remove o prefixo "www." se existir para normalizar o host
            String normalizedHost = host.startsWith("www.") ? host.substring(4) : host;

            return ALLOWED_DOMAINS.stream()
                    .anyMatch(domain -> normalizedHost.equalsIgnoreCase(domain) || normalizedHost.endsWith("." + domain));

        } catch (Exception e) {
            return false;
        }
    }
}
