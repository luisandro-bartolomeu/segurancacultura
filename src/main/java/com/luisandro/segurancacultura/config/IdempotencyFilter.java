package com.luisandro.segurancacultura.config;

import com.luisandro.segurancacultura.entity.IdempotentRequest;
import com.luisandro.segurancacultura.repository.IdempotentRequestRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class IdempotencyFilter implements Filter {

    private final IdempotentRequestRepository repository;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String method = httpRequest.getMethod();
        String idempotencyKey = httpRequest.getHeader("Idempotency-Key");

        // Apenas aplica idempotência para requisições com a chave informada em métodos POST, PUT, PATCH
        if (idempotencyKey == null || idempotencyKey.trim().isEmpty() || 
            (!method.equalsIgnoreCase("POST") && !method.equalsIgnoreCase("PUT") && !method.equalsIgnoreCase("PATCH"))) {
            chain.doFilter(request, response);
            return;
        }

        // Verifica se a requisição com essa chave já existe no banco
        Optional<IdempotentRequest> existingRequest = repository.findById(idempotencyKey);

        if (existingRequest.isPresent()) {
            IdempotentRequest req = existingRequest.get();
            if (req.getStatus().equals("PENDING")) {
                // Caso a requisição anterior ainda esteja processando
                sendErrorResponse(httpResponse, HttpStatus.CONFLICT, "Esta requisição já está a ser processada.");
                return;
            } else if (req.getStatus().equals("COMPLETED")) {
                // Retorna a resposta que foi armazenada anteriormente
                sendCachedResponse(httpResponse, req);
                return;
            }
        }

        // Cria o registo PENDING no banco para evitar execuções concorrentes com a mesma chave
        IdempotentRequest idempotentRequest = new IdempotentRequest();
        idempotentRequest.setIdempotencyKey(idempotencyKey);
        idempotentRequest.setStatus("PENDING");
        idempotentRequest.setCreatedAt(LocalDateTime.now());
        repository.save(idempotentRequest);

        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(httpResponse);

        try {
            chain.doFilter(request, responseWrapper);

            int status = responseWrapper.getStatus();
            byte[] responseBuffer = responseWrapper.getContentAsByteArray();
            String responseBody = new String(responseBuffer, responseWrapper.getCharacterEncoding());

            // Apenas guarda se a requisição retornou sucesso (status 2xx)
            if (status >= 200 && status < 300) {
                idempotentRequest.setStatus("COMPLETED");
                idempotentRequest.setResponseStatus(status);
                idempotentRequest.setResponseBody(responseBody);
                repository.save(idempotentRequest);
            } else {
                // Se falhou, remove o registo para permitir nova tentativa
                repository.delete(idempotentRequest);
            }

            // Copia o corpo armazenado no wrapper de volta para a resposta real do servlet
            responseWrapper.copyBodyToResponse();

        } catch (Exception e) {
            // Em caso de exceção/erro fatal, limpa o registo do banco
            repository.delete(idempotentRequest);
            throw e;
        }
    }

    private void sendErrorResponse(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
            String.format("{\"status\": %d, \"error\": \"%s\", \"message\": \"%s\"}", 
                status.value(), status.getReasonPhrase(), message)
        );
    }

    private void sendCachedResponse(HttpServletResponse response, IdempotentRequest req) throws IOException {
        response.setStatus(req.getResponseStatus());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(req.getResponseBody());
    }
}
