package com.luisandro.segurancacultura.controller;

import com.luisandro.segurancacultura.entity.AuditLog;
import com.luisandro.segurancacultura.repository.AuditLogRepository;
import com.luisandro.segurancacultura.repository.UserRepository;
import com.luisandro.segurancacultura.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Endpoints administrativos reservados ao ROLE_ADMIN")
public class AdminController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;

    @GetMapping("/stats")
    @Operation(summary = "Estatísticas da plataforma", description = "Retorna contagens e métricas agregadas da base de dados")
    public ResponseEntity<?> getStats() {
        long totalUsers = userRepository.count();
        long specialists = userRepository.findAll().stream().filter(u -> u.getRole().name().equals("ROLE_ESPECIALISTA")).count();
        long pendingSpecialists = userRepository.findAll().stream().filter(u -> u.getRole().name().equals("ROLE_ESPECIALISTA") && !u.isAprovado()).count();
        long admins = userRepository.findAll().stream().filter(u -> u.getRole().name().equals("ROLE_ADMIN")).count();

        return ResponseEntity.ok(Map.of(
                "totalUsers", totalUsers,
                "totalSpecialists", specialists,
                "pendingSpecialistsApproval", pendingSpecialists,
                "totalAdmins", admins
        ));
    }

    @GetMapping("/logs")
    @Operation(summary = "Ver logs de auditoria", description = "Retorna todos os logs de auditoria de segurança ordenados por data")
    public ResponseEntity<List<AuditLog>> getLogs() {
        return ResponseEntity.ok(auditLogRepository.findAll());
    }

    @PostMapping("/users/{id}/approve")
    @Operation(summary = "Aprovar especialista", description = "Aprova um utilizador com perfil Especialista para que ele possa autenticar-se e publicar conteúdo")
    public ResponseEntity<?> approveSpecialist(@PathVariable UUID id, HttpServletRequest request) {
        userService.approveSpecialist(id, getClientIp(request));
        return ResponseEntity.ok(Map.of("message", "Especialista aprovado com sucesso"));
    }

    @GetMapping("/reports")
    @Operation(summary = "Relatórios gerais", description = "Retorna resumos gerais da segurança e atividades da plataforma")
    public ResponseEntity<?> getReports() {
        long totalLogs = auditLogRepository.count();
        long loginSuccessLogs = auditLogRepository.findAll().stream().filter(l -> l.getAction().equals("LOGIN_SUCCESS")).count();
        long loginFailedLogs = auditLogRepository.findAll().stream().filter(l -> l.getAction().startsWith("LOGIN_FAILED")).count();

        return ResponseEntity.ok(Map.of(
                "reportName", "Relatório de Atividade e Segurança",
                "totalAuditEntries", totalLogs,
                "totalLoginsSuccess", loginSuccessLogs,
                "totalLoginsFailed", loginFailedLogs,
                "generatedAt", java.time.LocalDateTime.now()
        ));
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isEmpty()) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }
}
