package com.luisandro.segurancacultura.controller;

import com.luisandro.segurancacultura.dto.*;
import com.luisandro.segurancacultura.entity.Pergunta;
import com.luisandro.segurancacultura.entity.Quiz;
import com.luisandro.segurancacultura.entity.User;
import com.luisandro.segurancacultura.exception.ResourceNotFoundException;
import com.luisandro.segurancacultura.repository.UserRepository;
import com.luisandro.segurancacultura.service.EspecialistaService;
import com.luisandro.segurancacultura.service.QuizService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/quiz")
@RequiredArgsConstructor
@Tag(name = "Quiz", description = "Endpoints para listar, responder e gerir questionários")
public class QuizController {

    private final QuizService quizService;
    private final EspecialistaService especialistaService;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Listar todos os quizzes", description = "Lista todos os quizzes disponíveis na plataforma")
    public ResponseEntity<List<QuizDTO>> listarQuizzes() {
        return ResponseEntity.ok(quizService.listarQuizzesDisponiveis());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter quiz com perguntas", description = "Obtém detalhes do quiz e a sua lista de perguntas (sem respostas corretas)")
    public ResponseEntity<PerguntasQuizDTO> obterQuizComPerguntas(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.obterPerguntasDoQuiz(id));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyAuthority('ROLE_CIDADAO', 'ROLE_ESTUDANTE', 'ROLE_PROFISSIONAL', 'ROLE_ESPECIALISTA', 'ROLE_ADMIN')")
    @Operation(summary = "Submeter respostas", description = "Submete e avalia as respostas do utilizador para o quiz")
    public ResponseEntity<ResultadoQuizDTO> submeterQuiz(
            @PathVariable Long id,
            @RequestBody @Valid SubmissaoQuizDTO submissao) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));

        submissao.setQuizId(id);
        ResultadoQuizDTO resultado = quizService.submeterQuiz(user.getId(), submissao);
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/{id}/results")
    @PreAuthorize("hasAnyAuthority('ROLE_CIDADAO', 'ROLE_ESTUDANTE', 'ROLE_PROFISSIONAL', 'ROLE_ESPECIALISTA', 'ROLE_ADMIN')")
    @Operation(summary = "Ver resultados anteriores", description = "Retorna o histórico de resultados do utilizador autenticado para este quiz")
    public ResponseEntity<List<ResultadoQuizDTO>> obterResultadosAnteriores(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));

        return ResponseEntity.ok(quizService.obterResultadosAnteriores(id, user.getId()));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ESPECIALISTA', 'ROLE_ADMIN')")
    @Operation(summary = "Criar quiz", description = "Permite a especialistas e administradores criarem novos quizzes")
    public ResponseEntity<Quiz> criarQuiz(@RequestBody @Valid CriarQuizDTO dto) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Especialista não encontrado"));

        Quiz quiz = quizService.criarQuiz(user.getId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(quiz);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ESPECIALISTA', 'ROLE_ADMIN')")
    @Operation(summary = "Atualizar quiz", description = "Permite a especialistas e administradores atualizarem os dados de um quiz")
    public ResponseEntity<Quiz> atualizarQuiz(@PathVariable Long id, @RequestBody @Valid CriarQuizDTO dto) {
        Quiz quiz = quizService.atualizarQuiz(id, dto);
        return ResponseEntity.ok(quiz);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Remover quiz", description = "Permite ao administrador remover um quiz e todos os seus resultados")
    public ResponseEntity<?> removerQuiz(@PathVariable Long id) {
        quizService.removerQuiz(id);
        return ResponseEntity.ok().build();
    }

    // PERGUNTAS SUB-ENDPOINTS
    @PostMapping("/{quizId}/questions")
    @PreAuthorize("hasAnyAuthority('ROLE_ESPECIALISTA', 'ROLE_ADMIN')")
    @Operation(summary = "Adicionar pergunta ao quiz", description = "Permite a especialistas e administradores adicionarem perguntas a um quiz")
    public ResponseEntity<Pergunta> adicionarPergunta(
            @PathVariable Long quizId,
            @RequestBody @Valid CriarPerguntaDTO dto) {
        Pergunta pergunta = especialistaService.adicionarPergunta(quizId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(pergunta);
    }
}
