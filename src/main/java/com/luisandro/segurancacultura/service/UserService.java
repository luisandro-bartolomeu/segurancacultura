package com.luisandro.segurancacultura.service;

import com.luisandro.segurancacultura.dto.*;
import com.luisandro.segurancacultura.entity.*;
import com.luisandro.segurancacultura.exception.BusinessRuleException;
import com.luisandro.segurancacultura.exception.ResourceNotFoundException;
import com.luisandro.segurancacultura.repository.*;
import com.luisandro.segurancacultura.util.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final AuditLogRepository auditLogRepository;
    private final UtilizadorRepository utilizadorRepository;
    private final EspecialistaRepository especialistaRepository;
    private final JwtUtils jwtUtils;
    private final TokenBlacklistService tokenBlacklistService;
    private final jakarta.persistence.EntityManager entityManager;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${app.jwt.refreshExpirationMs}")
    private Long refreshExpirationMs; // 604800000 (7 dias)

    @Value("${app.jwt.expirationMs}")
    private int jwtExpirationMs; // 900000 (15 min)

    // ==========================================
    // AUTENTICAÇÃO & REGISTO
    // ==========================================

    @Transactional
    public UserDTO registar(RegisterRequest request, String ipAddress) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("Email já registado");
        }

        // Criar Usuário Principal de Segurança
        User user = new User();
        user.setNome(request.getNome());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setEnabled(true);
        user.setFailedLoginAttempts(0);
        user.setAccountNonLocked(true);

        // Configurações específicas para especialista
        if (request.getRole() == Role.ROLE_ESPECIALISTA) {
            user.setCertificacao(request.getCertificacao());
            user.setInstituicao(request.getInstituicao());
            user.setAprovado(false); // Necessita de aprovação
        } else {
            user.setAprovado(true); // Cidadão, Estudante e Profissional não precisam de aprovação
        }

        User salvo = userRepository.save(user);

        // Criar entidade secundária correspondente para manter compatibilidade com tabelas existentes
        if (request.getRole() == Role.ROLE_ESPECIALISTA) {
            Especialista especialista = new Especialista();
            especialista.setId(salvo.getId());
            especialista.setNome(salvo.getNome());
            especialista.setEmail(salvo.getEmail());
            especialista.setPassword(salvo.getPassword());
            especialista.setCertificacao(salvo.getCertificacao());
            especialista.setInstituicao(salvo.getInstituicao());
            entityManager.persist(especialista);
        } else if (request.getRole() == Role.ROLE_CIDADAO || request.getRole() == Role.ROLE_ESTUDANTE || request.getRole() == Role.ROLE_PROFISSIONAL) {
            Utilizador utilizador = new Utilizador();
            utilizador.setId(salvo.getId());
            utilizador.setNome(salvo.getNome());
            utilizador.setEmail(salvo.getEmail());
            utilizador.setPassword(salvo.getPassword());

            // Converter Perfil do Utilizador
            if (request.getRole() == Role.ROLE_CIDADAO) {
                utilizador.setPerfil(Utilizador.Perfil.cidadao);
            } else if (request.getRole() == Role.ROLE_ESTUDANTE) {
                utilizador.setPerfil(Utilizador.Perfil.estudante);
            } else {
                utilizador.setPerfil(Utilizador.Perfil.profissional);
            }
            entityManager.persist(utilizador);
        }

        // Registrar no log de auditoria
        auditLogRepository.save(new AuditLog(salvo.getId(), "USER_REGISTERED_ROLE_" + request.getRole().name(), ipAddress));

        return converterParaDTO(salvo);
    }

    @Transactional
    public JwtResponse login(LoginRequest request, String ipAddress) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessRuleException("Credenciais inválidas (utilizador não encontrado)"));

        // Verificar se conta está bloqueada
        if (!user.isAccountNonLocked()) {
            if (user.getLockTime() != null && user.getLockTime().plusMinutes(30).isBefore(LocalDateTime.now())) {
                // Lock expirado, reativar
                user.setAccountNonLocked(true);
                user.setFailedLoginAttempts(0);
                user.setLockTime(null);
                userRepository.save(user);
            } else {
                long minutosRestantes = java.time.Duration.between(LocalDateTime.now(), user.getLockTime().plusMinutes(30)).toMinutes();
                auditLogRepository.save(new AuditLog(user.getId(), "LOGIN_ATTEMPT_LOCKED_ACCOUNT", ipAddress));
                throw new BusinessRuleException("A sua conta está bloqueada por excesso de tentativas falhas. Tente novamente em " + Math.max(1, minutosRestantes) + " minutos.");
            }
        }

        // Verificar se a conta está ativa
        if (!user.isEnabled()) {
            throw new BusinessRuleException("Esta conta está desativada.");
        }

        // Verificar se é Especialista e se já foi aprovado
        if (user.getRole() == Role.ROLE_ESPECIALISTA && !user.isAprovado()) {
            throw new BusinessRuleException("A sua conta de Especialista ainda aguarda aprovação de um Administrador.");
        }

        // Verificar senha
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            // Incrementar falhas
            user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
            if (user.getFailedLoginAttempts() >= 5) {
                user.setAccountNonLocked(false);
                user.setLockTime(LocalDateTime.now());
                auditLogRepository.save(new AuditLog(user.getId(), "ACCOUNT_LOCKED_BRUTE_FORCE", ipAddress));
                userRepository.save(user);
                throw new BusinessRuleException("Excedeu o número de tentativas de login. A sua conta foi bloqueada por 30 minutos.");
            }
            userRepository.save(user);
            auditLogRepository.save(new AuditLog(user.getId(), "LOGIN_FAILED_WRONG_PASSWORD", ipAddress));
            throw new BusinessRuleException("Credenciais inválidas.");
        }

        // Login Bem-sucedido: Limpar tentativas
        user.setFailedLoginAttempts(0);
        user.setLockTime(null);
        user.setAccountNonLocked(true);
        userRepository.save(user);

        // Gerar Tokens
        String accessToken = jwtUtils.generateAccessToken(user.getEmail(), user.getId(), user.getRole().name(), user.getNome());
        RefreshToken refreshToken = createRefreshToken(user);

        auditLogRepository.save(new AuditLog(user.getId(), "LOGIN_SUCCESS", ipAddress));

        return new JwtResponse(
                accessToken,
                refreshToken.getToken(),
                jwtExpirationMs / 1000,
                converterParaDTO(user)
        );
    }

    @Transactional
    public void logout(String token, String ipAddress) {
        if (token != null) {
            String email = jwtUtils.getEmailFromToken(token);
            User user = userRepository.findByEmail(email).orElse(null);

            UUID userId = user != null ? user.getId() : null;

            // Adicionar token de acesso à blacklist do Redis
            long remainingMs = jwtUtils.getRemainingExpirationMs(token);
            tokenBlacklistService.blacklistToken(token, remainingMs);

            // Apagar Refresh Token do banco
            if (userId != null) {
                refreshTokenRepository.deleteByUser_Id(userId);
                auditLogRepository.save(new AuditLog(userId, "LOGOUT", ipAddress));
            }
        }
    }

    @Transactional
    public TokenRefreshResponse refresh(String requestRefreshToken, String ipAddress) {
        RefreshToken token = refreshTokenRepository.findByToken(requestRefreshToken)
                .orElseThrow(() -> new BusinessRuleException("Refresh token não encontrado no sistema"));

        if (token.isRevoked()) {
            throw new BusinessRuleException("Refresh token foi revogado");
        }

        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new BusinessRuleException("Refresh token expirou. Por favor, faça login novamente.");
        }

        User user = token.getUser();
        if (!user.isEnabled() || !user.isAccountNonLocked()) {
            throw new BusinessRuleException("Acesso negado para esta conta");
        }

        // Rotatividade de Refresh Token (segurança recomendada pela OWASP)
        String newAccessToken = jwtUtils.generateAccessToken(user.getEmail(), user.getId(), user.getRole().name(), user.getNome());
        token.setToken(UUID.randomUUID().toString());
        token.setExpiryDate(Instant.now().plusMillis(refreshExpirationMs));
        RefreshToken rotatedToken = refreshTokenRepository.save(token);

        auditLogRepository.save(new AuditLog(user.getId(), "REFRESH_TOKEN", ipAddress));

        return new TokenRefreshResponse(
                newAccessToken,
                rotatedToken.getToken(),
                jwtExpirationMs / 1000
        );
    }

    // ==========================================
    // GESTÃO DE PALAVRA-PASSE
    // ==========================================

    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest request, String ipAddress) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            auditLogRepository.save(new AuditLog(userId, "PASSWORD_CHANGE_FAILED_WRONG_OLD_PASSWORD", ipAddress));
            throw new BusinessRuleException("A senha atual fornecida está incorreta");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Sincronizar em tabelas secundárias para manter consistência nas tabelas legado
        utilizadorRepository.findById(userId).ifPresent(u -> {
            u.setPassword(user.getPassword());
            utilizadorRepository.save(u);
        });
        especialistaRepository.findById(userId).ifPresent(e -> {
            e.setPassword(user.getPassword());
            especialistaRepository.save(e);
        });

        auditLogRepository.save(new AuditLog(userId, "PASSWORD_CHANGED", ipAddress));
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request, String ipAddress) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // Apagar reset token antigo, se houver
            passwordResetTokenRepository.deleteByUser_Id(user.getId());

            PasswordResetToken resetToken = new PasswordResetToken();
            resetToken.setToken(UUID.randomUUID().toString());
            resetToken.setUser(user);
            resetToken.setExpiryDate(Instant.now().plus(24, ChronoUnit.HOURS)); // Válido por 24 horas
            resetToken.setUsed(false);

            passwordResetTokenRepository.save(resetToken);

            auditLogRepository.save(new AuditLog(user.getId(), "PASSWORD_RESET_REQUESTED", ipAddress));

            // Simular envio de email em log/sistema
            System.out.println("====== EMAIL DE RECUPERAÇÃO DE PALAVRA-PASSE ======");
            System.out.println("Para: " + user.getEmail());
            System.out.println("Token: " + resetToken.getToken());
            System.out.println("=================================================");
        }
        // Retornamos sucesso mesmo se o email não existir para prevenir User Enumeration (OWASP)
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request, String ipAddress) {
        PasswordResetToken token = passwordResetTokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new BusinessRuleException("Token de recuperação de senha inválido"));

        if (token.isUsed()) {
            throw new BusinessRuleException("Este token de recuperação já foi utilizado");
        }

        if (token.getExpiryDate().isBefore(Instant.now())) {
            throw new BusinessRuleException("O token de recuperação expirou");
        }

        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setAccountNonLocked(true);
        user.setFailedLoginAttempts(0);
        user.setLockTime(null);
        userRepository.save(user);

        // Marcar token como usado
        token.setUsed(true);
        passwordResetTokenRepository.save(token);

        // Sincronizar em tabelas secundárias
        utilizadorRepository.findById(user.getId()).ifPresent(u -> {
            u.setPassword(user.getPassword());
            utilizadorRepository.save(u);
        });
        especialistaRepository.findById(user.getId()).ifPresent(e -> {
            e.setPassword(user.getPassword());
            especialistaRepository.save(e);
        });

        auditLogRepository.save(new AuditLog(user.getId(), "PASSWORD_RESET_SUCCESS", ipAddress));
    }

    // ==========================================
    // OPERAÇÕES DO UTILIZADOR
    // ==========================================

    public UserDTO getProfile(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));
        return converterParaDTO(user);
    }

    @Transactional
    public UserDTO updateProfile(UUID id, UserDTO dto, String ipAddress) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));

        user.setNome(dto.getNome());

        // Se alterou o email, verificar se já existe outro cadastrado
        if (!user.getEmail().equalsIgnoreCase(dto.getEmail())) {
            if (userRepository.existsByEmail(dto.getEmail())) {
                throw new BusinessRuleException("O email fornecido já está em uso");
            }
            user.setEmail(dto.getEmail());
        }

        User salvo = userRepository.save(user);

        // Sincronizar tabelas secundárias
        utilizadorRepository.findById(id).ifPresent(u -> {
            u.setNome(salvo.getNome());
            u.setEmail(salvo.getEmail());
            utilizadorRepository.save(u);
        });
        especialistaRepository.findById(id).ifPresent(e -> {
            e.setNome(salvo.getNome());
            e.setEmail(salvo.getEmail());
            especialistaRepository.save(e);
        });

        auditLogRepository.save(new AuditLog(id, "PROFILE_UPDATED", ipAddress));

        return converterParaDTO(salvo);
    }

    public List<UserDTO> listAllUsers() {
        return userRepository.findAll().stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserDTO changeUserRole(UUID userId, Role newRole, String ipAddress) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));

        Role oldRole = user.getRole();
        user.setRole(newRole);

        // Se virou especialista ou deixou de ser, gerir as tabelas secundárias
        if (newRole == Role.ROLE_ESPECIALISTA && oldRole != Role.ROLE_ESPECIALISTA) {
            // Remover de utilizador e adicionar em especialista
            utilizadorRepository.deleteById(userId);
            Especialista especialista = new Especialista();
            especialista.setId(user.getId());
            especialista.setNome(user.getNome());
            especialista.setEmail(user.getEmail());
            especialista.setPassword(user.getPassword());
            entityManager.persist(especialista);
        } else if (newRole != Role.ROLE_ESPECIALISTA && oldRole == Role.ROLE_ESPECIALISTA) {
            // Remover de especialista e adicionar em utilizador
            especialistaRepository.deleteById(userId);
            Utilizador utilizador = new Utilizador();
            utilizador.setId(user.getId());
            utilizador.setNome(user.getNome());
            utilizador.setEmail(user.getEmail());
            utilizador.setPassword(user.getPassword());
            if (newRole == Role.ROLE_CIDADAO) utilizador.setPerfil(Utilizador.Perfil.cidadao);
            else if (newRole == Role.ROLE_ESTUDANTE) utilizador.setPerfil(Utilizador.Perfil.estudante);
            else utilizador.setPerfil(Utilizador.Perfil.profissional);
            entityManager.persist(utilizador);
        } else if (newRole != Role.ROLE_ESPECIALISTA && oldRole != Role.ROLE_ESPECIALISTA) {
            // Apenas atualiza o perfil em utilizador
            utilizadorRepository.findById(userId).ifPresent(u -> {
                if (newRole == Role.ROLE_CIDADAO) u.setPerfil(Utilizador.Perfil.cidadao);
                else if (newRole == Role.ROLE_ESTUDANTE) u.setPerfil(Utilizador.Perfil.estudante);
                else u.setPerfil(Utilizador.Perfil.profissional);
                utilizadorRepository.save(u);
            });
        }

        User salvo = userRepository.save(user);
        auditLogRepository.save(new AuditLog(user.getId(), "ROLE_CHANGED_FROM_" + oldRole + "_TO_" + newRole, ipAddress));
        return converterParaDTO(salvo);
    }

    @Transactional
    public void deleteUser(UUID userId, String ipAddress) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));

        // Apagar referências e depois deletar de todos os lados
        refreshTokenRepository.deleteByUser_Id(userId);
        passwordResetTokenRepository.deleteByUser_Id(userId);
        utilizadorRepository.deleteById(userId);
        especialistaRepository.deleteById(userId);
        userRepository.delete(user);

        auditLogRepository.save(new AuditLog(userId, "USER_DELETED", ipAddress));
    }

    @Transactional
    public void approveSpecialist(UUID specialistId, String ipAddress) {
        User user = userRepository.findById(specialistId)
                .orElseThrow(() -> new ResourceNotFoundException("Especialista não encontrado"));

        if (user.getRole() != Role.ROLE_ESPECIALISTA) {
            throw new BusinessRuleException("Este utilizador não tem a role de Especialista");
        }

        user.setAprovado(true);
        userRepository.save(user);

        auditLogRepository.save(new AuditLog(specialistId, "SPECIALIST_APPROVED", ipAddress));
    }

    // ==========================================
    // AUXILIARES
    // ==========================================

    private RefreshToken createRefreshToken(User user) {
        // Apagar token antigo se houver e efetuar flush para garantir a ordem no Hibernate
        refreshTokenRepository.findByUser_Id(user.getId()).ifPresent(token -> {
            refreshTokenRepository.delete(token);
            refreshTokenRepository.flush();
        });

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshExpirationMs));
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setRevoked(false);

        return refreshTokenRepository.saveAndFlush(refreshToken);
    }

    private UserDTO converterParaDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setNome(user.getNome());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        return dto;
    }
}
