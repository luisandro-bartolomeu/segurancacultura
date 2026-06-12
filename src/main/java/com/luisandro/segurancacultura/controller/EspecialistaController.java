package com.luisandro.segurancacultura.controller;

import com.luisandro.segurancacultura.dto.*;
import com.luisandro.segurancacultura.entity.*;
import com.luisandro.segurancacultura.service.EspecialistaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/especialistas")
@RequiredArgsConstructor
@Tag(name = "Especialistas", description = "Endpoints para criação de conteúdo por especialistas de segurança")
public class EspecialistaController {

    private final EspecialistaService especialistaService;

    @PostMapping("/registar")
    @Operation(
        summary = "Registar especialista de segurança", 
        description = "Cadastra um novo especialista. Endpoint protegido por controle de taxa e suporte a idempotência.",
        parameters = {
            @Parameter(
                name = "Idempotency-Key",
                in = ParameterIn.HEADER,
                required = false,
                description = "Chave de idempotência (UUID v4) para evitar cadastros duplicados",
                schema = @Schema(type = "string")
            )
        }
    )
    @ApiResponse(responseCode = "201", description = "Especialista registado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos")
    @ApiResponse(responseCode = "409", description = "Conflito de idempotência")
    @ApiResponse(responseCode = "429", description = "Limite de requisições excedido")
    public ResponseEntity<EspecialistaResponseDTO> registar(
            @RequestBody @Valid RegistoEspecialistaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(especialistaService.registar(dto));
    }

    @PostMapping("/{especialistaId}/quizzes")
    @Operation(
        summary = "Criar novo quiz", 
        description = "Cria um novo quiz associado a um especialista. Suporta chave de idempotência.",
        parameters = {
            @Parameter(name = "Idempotency-Key", in = ParameterIn.HEADER, required = false, schema = @Schema(type = "string"))
        }
    )
    @ApiResponse(responseCode = "201", description = "Quiz criado com sucesso")
    @ApiResponse(responseCode = "404", description = "Especialista não encontrado")
    public ResponseEntity<Quiz> criarQuiz(
            @PathVariable @Parameter(description = "Identificador UUID do especialista") UUID especialistaId,
            @RequestBody @Valid CriarQuizDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(especialistaService.criarQuiz(especialistaId, dto));
    }

    @PostMapping("/quizzes/{quizId}/perguntas")
    @Operation(
        summary = "Adicionar pergunta ao quiz", 
        description = "Adiciona uma nova pergunta a um quiz existente. Suporta chave de idempotência.",
        parameters = {
            @Parameter(name = "Idempotency-Key", in = ParameterIn.HEADER, required = false, schema = @Schema(type = "string"))
        }
    )
    @ApiResponse(responseCode = "201", description = "Pergunta adicionada com sucesso")
    @ApiResponse(responseCode = "404", description = "Quiz não encontrado")
    public ResponseEntity<Pergunta> adicionarPergunta(
            @PathVariable @Parameter(description = "Identificador do quiz") Long quizId,
            @RequestBody @Valid CriarPerguntaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(especialistaService.adicionarPergunta(quizId, dto));
    }

    @PostMapping("/perguntas/{perguntaId}/opcoes")
    @Operation(
        summary = "Adicionar opção de resposta", 
        description = "Adiciona uma opção de resposta a uma pergunta existente. Suporta chave de idempotência.",
        parameters = {
            @Parameter(name = "Idempotency-Key", in = ParameterIn.HEADER, required = false, schema = @Schema(type = "string"))
        }
    )
    @ApiResponse(responseCode = "201", description = "Opção de resposta adicionada com sucesso")
    @ApiResponse(responseCode = "404", description = "Pergunta não encontrada")
    public ResponseEntity<OpcaoResposta> adicionarOpcao(
            @PathVariable @Parameter(description = "Identificador da pergunta") Long perguntaId,
            @RequestBody @Valid CriarOpcaoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(especialistaService.adicionarOpcao(perguntaId, dto));
    }

    @PostMapping("/{especialistaId}/videos")
    @Operation(
        summary = "Criar novo vídeo", 
        description = "Cadastra um novo vídeo educativo no sistema associado a um especialista. Suporta chave de idempotência.",
        parameters = {
            @Parameter(name = "Idempotency-Key", in = ParameterIn.HEADER, required = false, schema = @Schema(type = "string"))
        }
    )
    @ApiResponse(responseCode = "201", description = "Vídeo cadastrado com sucesso")
    @ApiResponse(responseCode = "404", description = "Especialista não encontrado")
    public ResponseEntity<Video> criarVideo(
            @PathVariable @Parameter(description = "Identificador UUID do especialista") UUID especialistaId,
            @RequestBody @Valid CriarVideoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(especialistaService.criarVideo(especialistaId, dto));
    }

    @PostMapping("/opcoes/{opcaoId}/videos/{videoId}")
    @Operation(
        summary = "Associar vídeo explicativo ao erro", 
        description = "Associa um vídeo a uma opção incorreta para ser recomendado se o utilizador falhar. Suporta chave de idempotência.",
        parameters = {
            @Parameter(name = "Idempotency-Key", in = ParameterIn.HEADER, required = false, schema = @Schema(type = "string"))
        }
    )
    @ApiResponse(responseCode = "200", description = "Vídeo associado com sucesso")
    @ApiResponse(responseCode = "400", description = "Erro de validação (e.g. tentar associar vídeo a resposta correta)")
    @ApiResponse(responseCode = "404", description = "Opção ou vídeo não encontrado")
    public ResponseEntity<ErroVideo> associarVideoAoErro(
            @PathVariable @Parameter(description = "Identificador da opção incorreta") Long opcaoId,
            @PathVariable @Parameter(description = "Identificador do vídeo educativo") Long videoId) {
        return ResponseEntity.ok(especialistaService.associarVideoAoErro(opcaoId, videoId));
    }
}
