package com.luisandro.segurancacultura.controller;

import com.luisandro.segurancacultura.dto.*;
import com.luisandro.segurancacultura.entity.User;
import com.luisandro.segurancacultura.exception.ResourceNotFoundException;
import com.luisandro.segurancacultura.repository.UserRepository;
import com.luisandro.segurancacultura.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Endpoints para registo, login, logout e gestão de credenciais")
public class AuthController {

    private final UserService userService;
    private final UserRepository userRepository;

    @org.springframework.beans.factory.annotation.Value("${app.cookie.secure:false}")
    private boolean cookieSecure;

    @PostMapping("/register")
    @Operation(summary = "Registar um novo utilizador", description = "Regista cidadãos comuns, estudantes, profissionais ou especialistas")
    public ResponseEntity<UserDTO> register(@RequestBody @Valid RegisterRequest request, HttpServletRequest httpRequest) {
        UserDTO userDTO = userService.registar(request, getClientIp(httpRequest));
        return ResponseEntity.status(HttpStatus.CREATED).body(userDTO);
    }

    @PostMapping("/login")
    @Operation(summary = "Realizar login na plataforma", description = "Verifica credenciais e retorna JWT no payload e via cookies HTTP-Only")
    public ResponseEntity<JwtResponse> login(
            @RequestBody @Valid LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        JwtResponse jwtResponse = userService.login(request, getClientIp(httpRequest));

        // Armazenar os tokens em Cookies HTTP-Only para maior segurança contra XSS
        Cookie accessCookie = new Cookie("accessToken", jwtResponse.getAccessToken());
        accessCookie.setHttpOnly(true);
        accessCookie.setSecure(cookieSecure); // Exige HTTPS em produção (parametrizado)
        accessCookie.setPath("/");
        accessCookie.setMaxAge(900); // 15 minutos
        httpResponse.addCookie(accessCookie);

        Cookie refreshCookie = new Cookie("refreshToken", jwtResponse.getRefreshToken());
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(cookieSecure);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(7 * 24 * 60 * 60); // 7 dias
        httpResponse.addCookie(refreshCookie);

        return ResponseEntity.ok(jwtResponse);
    }

    @PostMapping("/logout")
    @Operation(summary = "Realizar logout", description = "Invalida o token JWT e limpa os cookies de sessão")
    public ResponseEntity<?> logout(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        String token = parseJwt(httpRequest);
        userService.logout(token, getClientIp(httpRequest));

        // Limpar cookies HTTP-Only no cliente
        Cookie accessCookie = new Cookie("accessToken", null);
        accessCookie.setHttpOnly(true);
        accessCookie.setSecure(cookieSecure);
        accessCookie.setPath("/");
        accessCookie.setMaxAge(0);
        httpResponse.addCookie(accessCookie);

        Cookie refreshCookie = new Cookie("refreshToken", null);
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(cookieSecure);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(0);
        httpResponse.addCookie(refreshCookie);

        return ResponseEntity.ok(Map.of("message", "Logout efetuado com sucesso (token invalidado)"));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Atualizar token de acesso", description = "Gera um novo token de acesso usando o refresh token")
    public ResponseEntity<TokenRefreshResponse> refresh(
            @RequestBody(required = false) @Valid TokenRefreshRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        String rToken = null;
        if (request != null && request.getRefreshToken() != null) {
            rToken = request.getRefreshToken();
        } else {
            // Tentar ler do cookie HTTP-Only
            if (httpRequest.getCookies() != null) {
                for (Cookie cookie : httpRequest.getCookies()) {
                    if ("refreshToken".equals(cookie.getName())) {
                        rToken = cookie.getValue();
                    }
                }
            }
        }

        if (rToken == null || rToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

        TokenRefreshResponse refreshResponse = userService.refresh(rToken, getClientIp(httpRequest));

        // Atualizar cookies
        Cookie accessCookie = new Cookie("accessToken", refreshResponse.getAccessToken());
        accessCookie.setHttpOnly(true);
        accessCookie.setSecure(cookieSecure);
        accessCookie.setPath("/");
        accessCookie.setMaxAge(900);
        httpResponse.addCookie(accessCookie);

        Cookie refreshCookie = new Cookie("refreshToken", refreshResponse.getRefreshToken());
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(cookieSecure);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(7 * 24 * 60 * 60);
        httpResponse.addCookie(refreshCookie);

        return ResponseEntity.ok(refreshResponse);
    }

    @PostMapping("/change-password")
    @Operation(summary = "Alterar palavra-passe", description = "Altera a senha do utilizador atualmente autenticado")
    public ResponseEntity<?> changePassword(
            @RequestBody @Valid ChangePasswordRequest request,
            HttpServletRequest httpRequest) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Não autenticado"));
        }

        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));

        userService.changePassword(user.getId(), request, getClientIp(httpRequest));
        return ResponseEntity.ok(Map.of("message", "Palavra-passe atualizada com sucesso"));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Recuperar senha", description = "Gera um token para recuperação de senha")
    public ResponseEntity<?> forgotPassword(
            @RequestBody @Valid ForgotPasswordRequest request,
            HttpServletRequest httpRequest) {

        userService.forgotPassword(request, getClientIp(httpRequest));
        return ResponseEntity.ok(Map.of("message", "Se o email existir no nosso sistema, receberá instruções para resetar a palavra-passe."));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Resetar senha", description = "Submete a nova senha usando o token de recuperação")
    public ResponseEntity<?> resetPassword(
            @RequestBody @Valid ResetPasswordRequest request,
            HttpServletRequest httpRequest) {

        userService.resetPassword(request, getClientIp(httpRequest));
        return ResponseEntity.ok(Map.of("message", "Palavra-passe redefinida com sucesso"));
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isEmpty()) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }

    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");
        if (headerAuth != null && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("accessToken".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}
