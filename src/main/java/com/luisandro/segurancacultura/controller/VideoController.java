package com.luisandro.segurancacultura.controller;

import com.luisandro.segurancacultura.dto.CriarVideoDTO;
import com.luisandro.segurancacultura.dto.VideoRecomendadoDTO;
import com.luisandro.segurancacultura.entity.ErroVideo;
import com.luisandro.segurancacultura.entity.User;
import com.luisandro.segurancacultura.entity.Video;
import com.luisandro.segurancacultura.exception.ResourceNotFoundException;
import com.luisandro.segurancacultura.repository.UserRepository;
import com.luisandro.segurancacultura.service.EspecialistaService;
import com.luisandro.segurancacultura.service.VideoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
@Tag(name = "Vídeos", description = "Endpoints para visualização e gestão de vídeos educativos")
public class VideoController {

    private final VideoService videoService;
    private final EspecialistaService especialistaService;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Listar vídeos", description = "Lista todos os vídeos, opcionalmente filtrados por categoria")
    public ResponseEntity<Page<VideoRecomendadoDTO>> listarVideos(
            @RequestParam(required = false) String categoria,
            @PageableDefault(size = 10) Pageable pageable) {

        if (categoria != null && !categoria.isEmpty()) {
            return ResponseEntity.ok(videoService.listarVideosPorCategoriaPaginado(categoria, pageable));
        }
        return ResponseEntity.ok(videoService.listarTodosVideosPaginado(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter vídeo específico", description = "Retorna os detalhes de um vídeo específico")
    public ResponseEntity<VideoRecomendadoDTO> obterVideoPorId(@PathVariable Long id) {
        return ResponseEntity.ok(videoService.obterVideoPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ESPECIALISTA', 'ROLE_ADMIN')")
    @Operation(summary = "Criar vídeo", description = "Permite a especialistas e administradores publicarem novos vídeos")
    public ResponseEntity<Video> criarVideo(@RequestBody @Valid CriarVideoDTO dto) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Especialista não encontrado"));

        Video video = videoService.criarVideo(user.getId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(video);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ESPECIALISTA', 'ROLE_ADMIN')")
    @Operation(summary = "Atualizar vídeo", description = "Permite a especialistas e administradores editarem metadados de um vídeo")
    public ResponseEntity<Video> atualizarVideo(@PathVariable Long id, @RequestBody @Valid CriarVideoDTO dto) {
        return ResponseEntity.ok(videoService.atualizarVideo(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Remover vídeo", description = "Permite ao administrador deletar um vídeo do sistema")
    public ResponseEntity<?> removerVideo(@PathVariable Long id) {
        videoService.removerVideo(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{videoId}/associate/error/{errorOptionId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ESPECIALISTA', 'ROLE_ADMIN')")
    @Operation(summary = "Associar vídeo explicativo a uma opção incorreta", description = "Recomenda este vídeo caso o utilizador assinale a opção correspondente ao errar uma pergunta")
    public ResponseEntity<ErroVideo> associarVideoAoErro(
            @PathVariable Long videoId,
            @PathVariable Long errorOptionId) {
        ErroVideo erroVideo = especialistaService.associarVideoAoErro(errorOptionId, videoId);
        return ResponseEntity.ok(erroVideo);
    }
}
