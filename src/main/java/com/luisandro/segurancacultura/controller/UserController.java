package com.luisandro.segurancacultura.controller;

import com.luisandro.segurancacultura.dto.UserDTO;
import com.luisandro.segurancacultura.entity.Role;
import com.luisandro.segurancacultura.entity.User;
import com.luisandro.segurancacultura.exception.ResourceNotFoundException;
import com.luisandro.segurancacultura.repository.UserRepository;
import com.luisandro.segurancacultura.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Utilizadores", description = "Endpoints para gestão de perfis e utilizadores")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    @GetMapping("/me")
    @Operation(summary = "Ver perfil próprio", description = "Retorna o perfil do utilizador atualmente autenticado")
    public ResponseEntity<UserDTO> getMyProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));
        return ResponseEntity.ok(userService.getProfile(user.getId()));
    }

    @PutMapping("/me")
    @Operation(summary = "Atualizar perfil próprio", description = "Atualiza os dados cadastrais do utilizador autenticado")
    public ResponseEntity<UserDTO> updateMyProfile(@RequestBody @Valid UserDTO dto, HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));
        return ResponseEntity.ok(userService.updateProfile(user.getId(), dto, getClientIp(request)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_ESPECIALISTA')")
    @Operation(summary = "Ver perfil de outro utilizador", description = "Permite a administradores e especialistas visualizarem detalhes de um utilizador")
    public ResponseEntity<UserDTO> getUserProfile(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getProfile(id));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Listar utilizadores", description = "Permite ao administrador listar todos os utilizadores registados")
    public ResponseEntity<List<UserDTO>> listUsers() {
        return ResponseEntity.ok(userService.listAllUsers());
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Alterar role de um utilizador", description = "Permite ao administrador alterar as permissões de um utilizador")
    public ResponseEntity<UserDTO> changeUserRole(
            @PathVariable UUID id,
            @RequestParam Role role,
            HttpServletRequest request) {
        return ResponseEntity.ok(userService.changeUserRole(id, role, getClientIp(request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Remover utilizador", description = "Permite ao administrador remover uma conta da plataforma")
    public ResponseEntity<?> deleteUser(@PathVariable UUID id, HttpServletRequest request) {
        userService.deleteUser(id, getClientIp(request));
        return ResponseEntity.ok().build();
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isEmpty()) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }
}
