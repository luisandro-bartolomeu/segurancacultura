package com.luisandro.segurancacultura.controller;

import com.luisandro.segurancacultura.dto.CriarOpcaoDTO;
import com.luisandro.segurancacultura.dto.CriarPerguntaDTO;
import com.luisandro.segurancacultura.entity.OpcaoResposta;
import com.luisandro.segurancacultura.entity.Pergunta;
import com.luisandro.segurancacultura.service.EspecialistaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/questions")
@PreAuthorize("hasAnyAuthority('ROLE_ESPECIALISTA', 'ROLE_ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Perguntas", description = "Endpoints para gerir perguntas e opções de resposta")
public class QuestionController {

    private final EspecialistaService especialistaService;

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar pergunta", description = "Permite a especialistas e administradores atualizarem o texto, categoria e dica de uma pergunta")
    public ResponseEntity<Pergunta> atualizarPergunta(
            @PathVariable Long id,
            @RequestBody @Valid CriarPerguntaDTO dto) {
        Pergunta pergunta = especialistaService.atualizarPergunta(id, dto);
        return ResponseEntity.ok(pergunta);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover pergunta", description = "Permite a especialistas e administradores removerem uma pergunta e todas as suas opções de resposta")
    public ResponseEntity<?> removerPergunta(@PathVariable Long id) {
        especialistaService.removerPergunta(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/options")
    @Operation(summary = "Adicionar opção de resposta", description = "Permite a especialistas e administradores adicionarem uma opção de resposta a uma pergunta")
    public ResponseEntity<OpcaoResposta> adicionarOpcao(
            @PathVariable Long id,
            @RequestBody @Valid CriarOpcaoDTO dto) {
        OpcaoResposta opcao = especialistaService.adicionarOpcao(id, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(opcao);
    }
}
