package com.luisandro.segurancacultura.util;

import org.springframework.web.util.HtmlUtils;
import java.util.regex.Pattern;

public class XssSanitizer {

    private static final Pattern[] SCRIPTS_PATTERNS = new Pattern[]{
            Pattern.compile("<script>(.*?)</script>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("src[\r\n]*=[\r\n]*\\\'(.*?)\\\'", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("src[\r\n]*=[\r\n]*\\\"(.*?)\\\"", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("</script>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<script(.*?)>", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("eval\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("expression\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onload(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("onerror(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL)
    };

    /**
     * Sanitiza a string de entrada para prevenir Cross-Site Scripting (XSS).
     * Remove padrões de script perigosos e escapa os caracteres HTML.
     */
    public static String sanitize(String value) {
        if (value == null) {
            return null;
        }

        String cleaned = value;
        for (Pattern pattern : SCRIPTS_PATTERNS) {
            cleaned = pattern.matcher(cleaned).replaceAll("");
        }

        // Converte caracteres especiais em entidades HTML para renderização segura
        return HtmlUtils.htmlEscape(cleaned);
    }
}
