package com.luisandro.segurancacultura.controller;

import com.luisandro.segurancacultura.entity.ProgressoUtilizador;
import com.luisandro.segurancacultura.entity.User;
import com.luisandro.segurancacultura.exception.ResourceNotFoundException;
import com.luisandro.segurancacultura.repository.UserRepository;
import com.luisandro.segurancacultura.service.ProgressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/progress")
@PreAuthorize("hasAnyAuthority('ROLE_CIDADAO', 'ROLE_ESTUDANTE', 'ROLE_PROFISSIONAL', 'ROLE_ESPECIALISTA', 'ROLE_ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Progresso", description = "Endpoints para consulta do progresso de aprendizagem e histórico de atividades")
public class ProgressController {

    private final ProgressService progressService;
    private final UserRepository userRepository;

    @GetMapping("/me")
    @Operation(summary = "Meu progresso geral", description = "Retorna estatísticas de quizzes, vídeos assistidos e níveis por categoria")
    public ResponseEntity<Map<String, Object>> getMyProgress() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));

        return ResponseEntity.ok(progressService.getMyOverallProgress(user.getId()));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Progresso por categoria", description = "Retorna o progresso de aprendizagem detalhado para uma determinada categoria")
    public ResponseEntity<ProgressoUtilizador> getProgressByCategory(@PathVariable String category) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));

        return ResponseEntity.ok(progressService.getProgressByCategory(user.getId(), category));
    }

    @GetMapping("/history")
    @Operation(summary = "Histórico completo", description = "Retorna o histórico completo de submissões de quizzes realizados pelo utilizador")
    public ResponseEntity<List<Map<String, Object>>> getMyHistory() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));

        return ResponseEntity.ok(progressService.getFullHistory(user.getId()));
    }

    @GetMapping("/leaderboard")
    @Operation(summary = "Ranking (Leaderboard)", description = "Retorna a classificação geral dos melhores desempenhos na plataforma")
    public ResponseEntity<List<Map<String, Object>>> getLeaderboard() {
        return ResponseEntity.ok(progressService.getLeaderboard());
    }
}
