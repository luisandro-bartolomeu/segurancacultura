package com.luisandro.segurancacultura.config;

import com.luisandro.segurancacultura.entity.*;
import com.luisandro.segurancacultura.repository.*;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EspecialistaRepository especialistaRepository;
    private final QuizRepository quizRepository;
    private final PerguntaRepository perguntaRepository;
    private final OpcaoRespostaRepository opcaoRespostaRepository;
    private final VideoRepository videoRepository;
    private final ErroVideoRepository erroVideoRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("[DataLoader] Verificando estado da base de dados...");
        // Se a base de dados já tem utilizadores, não faz nada (evita duplicados)
        if (userRepository.count() > 1) {
            System.out.println("[DataLoader] Base de dados já populada (encontrados " + userRepository.count() + " utilizadores). Ignorando seed...");
            return;
        }

        System.out.println("[DataLoader] Iniciando seed da base de dados com Quizzes básicos, Vídeos e Utilizadores...");

        // 1. Criar Utilizador Administrador
        User admin = new User();
        admin.setNome("Administrador Principal");
        admin.setEmail("admin@segurancacultura.ao");
        admin.setPassword(passwordEncoder.encode("admin12345"));
        admin.setRole(Role.ROLE_ADMIN);
        admin.setEnabled(true);
        admin.setAprovado(true);
        admin.setAccountNonLocked(true);
        admin.setFailedLoginAttempts(0);
        userRepository.save(admin);
        System.out.println("[DataLoader] Administrador criado: admin@segurancacultura.ao");

        // 2. Criar Utilizador Especialista
        User specUser = new User();
        specUser.setNome("Dr. Antunes Ciber");
        specUser.setEmail("especialista@segurancacultura.ao");
        specUser.setPassword(passwordEncoder.encode("especialista123"));
        specUser.setRole(Role.ROLE_ESPECIALISTA);
        specUser.setEnabled(true);
        specUser.setAprovado(true);
        specUser.setAccountNonLocked(true);
        specUser.setFailedLoginAttempts(0);
        specUser.setCertificacao("CISSP / CISM");
        specUser.setInstituicao("Instituto de Telecomunicações de Luanda");
        User salvoSpec = userRepository.save(specUser);

        // Salvar na tabela secundária legada de Especialista
        Especialista especialista = new Especialista();
        especialista.setId(salvoSpec.getId());
        especialista.setNome(salvoSpec.getNome());
        especialista.setEmail(salvoSpec.getEmail());
        especialista.setPassword(salvoSpec.getPassword());
        especialista.setCertificacao(salvoSpec.getCertificacao());
        especialista.setInstituicao(salvoSpec.getInstituicao());
        entityManager.persist(especialista);
        System.out.println("[DataLoader] Especialista criado: especialista@segurancacultura.ao");

        // 3. Criar Vídeos
        Video videoPhishing = new Video();
        videoPhishing.setTitulo("Ataques de Phishing e SMS Falsas em Angola");
        videoPhishing.setUrl("https://youtu.be/JE36uzCDl0M?si=QJxZdvZEWGuPkKjk");
        videoPhishing.setDuracaoSegundos(235);
        videoPhishing.setCategoria("Phishing");
        videoPhishing.setEspecialista(especialista);
        Video salvoVideoPhishing = videoRepository.save(videoPhishing);

        Video videoSenhas = new Video();
        videoSenhas.setTitulo("Segurança no Multicaixa Express e Senhas de WhatsApp");
        videoSenhas.setUrl("https://youtu.be/BO6wZ-cTPFA?si=zE-ogasoGc0PX_SK");
        videoSenhas.setDuracaoSegundos(312);
        videoSenhas.setCategoria("Senhas");
        videoSenhas.setEspecialista(especialista);
        Video salvoVideoSenhas = videoRepository.save(videoSenhas);
        System.out.println("[DataLoader] Vídeos educativos inseridos com sucesso.");

        // 4. Criar Quiz Básico
        Quiz quiz = new Quiz();
        quiz.setTitulo("Ciber-Higiene Básica em Angola");
        quiz.setDescricao("Aprende a proteger as tuas contas de banco e WhatsApp contra as fraudes digitais mais comuns em Luanda e restantes províncias.");
        quiz.setEspecialista(especialista);
        quiz.setDataCriacao(LocalDate.now());
        Quiz salvoQuiz = quizRepository.save(quiz);
        System.out.println("[DataLoader] Quiz básico criado: " + salvoQuiz.getTitulo());

        // 5. Criar Perguntas e Opções de Resposta
        // --- Pergunta 1: Phishing
        Pergunta p1 = new Pergunta();
        p1.setTexto("Recebes uma mensagem SMS ou WhatsApp informando que a tua conta Unitel Money ou Express foi bloqueada e pedindo para ligar para um número ou clicar num link para recadastrar os teus códigos. O que deves fazer?");
        p1.setCategoria("Phishing");
        p1.setDica("Bancos e empresas de telecomunicações nunca solicitam dados bancários ou PINs de acesso por mensagem.");
        p1.setQuiz(salvoQuiz);
        Pergunta salvaP1 = perguntaRepository.save(p1);

        List<OpcaoResposta> opcoesP1 = new ArrayList<>();
        
        OpcaoResposta o1_correta = new OpcaoResposta();
        o1_correta.setTexto("Ignorar a mensagem e reportar o número, pois trata-se de um golpe de engenharia social.");
        o1_correta.setCorreta(true);
        o1_correta.setPesoRisco(0);
        o1_correta.setPergunta(salvaP1);
        opcoesP1.add(opcaoRespostaRepository.save(o1_correta));

        OpcaoResposta o1_errada1 = new OpcaoResposta();
        o1_errada1.setTexto("Clicar no link imediatamente para reativar as contas o mais rápido possível.");
        o1_errada1.setCorreta(false);
        o1_errada1.setPesoRisco(4);
        o1_errada1.setPergunta(salvaP1);
        OpcaoResposta salvaO1Errada1 = opcaoRespostaRepository.save(o1_errada1);
        opcoesP1.add(salvaO1Errada1);

        OpcaoResposta o1_errada2 = new OpcaoResposta();
        o1_errada2.setTexto("Fornecer os meus dados apenas para testar se o link é real.");
        o1_errada2.setCorreta(false);
        o1_errada2.setPesoRisco(5);
        o1_errada2.setPergunta(salvaP1);
        OpcaoResposta salvaO1Errada2 = opcaoRespostaRepository.save(o1_errada2);
        opcoesP1.add(salvaO1Errada2);

        salvaP1.setOpcoes(opcoesP1);
        perguntaRepository.save(salvaP1);

        // --- Pergunta 2: Senhas / Multicaixa
        Pergunta p2 = new Pergunta();
        p2.setTexto("Qual das seguintes opções descreve a prática mais segura para escolher um código PIN do seu aplicativo Multicaixa Express?");
        p2.setCategoria("Senhas");
        p2.setDica("Evita sequências previsíveis, anos de nascimento conhecidos ou os últimos dígitos do teu número de telefone.");
        p2.setQuiz(salvoQuiz);
        Pergunta salvaP2 = perguntaRepository.save(p2);

        List<OpcaoResposta> opcoesP2 = new ArrayList<>();

        OpcaoResposta o2_correta = new OpcaoResposta();
        o2_correta.setTexto("Utilizar uma combinação de 6 algarismos aleatórios e não sequenciais, alterando periodicamente.");
        o2_correta.setCorreta(true);
        o2_correta.setPesoRisco(0);
        o2_correta.setPergunta(salvaP2);
        opcoesP2.add(opcaoRespostaRepository.save(o2_correta));

        OpcaoResposta o2_errada1 = new OpcaoResposta();
        o2_errada1.setTexto("Utilizar os últimos 6 algarismos do meu bilhete de identidade ou número de telefone.");
        o2_errada1.setCorreta(false);
        o2_errada1.setPesoRisco(4);
        o2_errada1.setPergunta(salvaP2);
        OpcaoResposta salvaO2Errada1 = opcaoRespostaRepository.save(o2_errada1);
        opcoesP2.add(salvaO2Errada1);

        OpcaoResposta o2_errada2 = new OpcaoResposta();
        o2_errada2.setTexto("Partilhar o meu código PIN com familiares próximos para caso eu perca o acesso.");
        o2_errada2.setCorreta(false);
        o2_errada2.setPesoRisco(5);
        o2_errada2.setPergunta(salvaP2);
        OpcaoResposta salvaO2Errada2 = opcaoRespostaRepository.save(o2_errada2);
        opcoesP2.add(salvaO2Errada2);

        salvaP2.setOpcoes(opcoesP2);
        perguntaRepository.save(salvaP2);

        System.out.println("[DataLoader] Perguntas e opções criadas com sucesso.");

        // 6. Mapear Erros aos Vídeos Sugeridos (se errar as opções incorretas de P1 vai para o vídeo de Phishing, se errar as de P2 vai para o vídeo de Senhas)
        // Mapeamento P1 (Phishing)
        ErroVideo ev1 = new ErroVideo();
        ev1.setOpcaoResposta(salvaO1Errada1);
        ev1.setVideo(salvoVideoPhishing);
        erroVideoRepository.save(ev1);

        ErroVideo ev2 = new ErroVideo();
        ev2.setOpcaoResposta(salvaO1Errada2);
        ev2.setVideo(salvoVideoPhishing);
        erroVideoRepository.save(ev2);

        // Mapeamento P2 (Senhas / Multicaixa)
        ErroVideo ev3 = new ErroVideo();
        ev3.setOpcaoResposta(salvaO2Errada1);
        ev3.setVideo(salvoVideoSenhas);
        erroVideoRepository.save(ev3);

        ErroVideo ev4 = new ErroVideo();
        ev4.setOpcaoResposta(salvaO2Errada2);
        ev4.setVideo(salvoVideoSenhas);
        erroVideoRepository.save(ev4);

        System.out.println("[DataLoader] Mapeamentos de opções de erro aos vídeos recomendados concluídos.");
        System.out.println("[DataLoader] Base de dados populada com sucesso!");
    }
}
