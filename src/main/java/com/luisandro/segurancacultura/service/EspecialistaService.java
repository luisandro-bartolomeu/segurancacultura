package com.luisandro.segurancacultura.service;

import com.luisandro.segurancacultura.dto.*;
import com.luisandro.segurancacultura.entity.*;
import com.luisandro.segurancacultura.repository.*;
import com.luisandro.segurancacultura.exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EspecialistaService {

    private final EspecialistaRepository especialistaRepository;
    private final QuizRepository quizRepository;
    private final PerguntaRepository perguntaRepository;
    private final OpcaoRespostaRepository opcaoRespostaRepository;
    private final VideoRepository videoRepository;
    private final ErroVideoRepository erroVideoRepository;
    private final PasswordService passwordService;
    private final RespostaUtilizadorRepository respostaUtilizadorRepository;

    @Transactional
    public EspecialistaResponseDTO registar(RegistoEspecialistaDTO dto) {
        if (especialistaRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessRuleException("Email já registado");
        }

        Especialista especialista = new Especialista();
        especialista.setNome(dto.getNome());
        especialista.setEmail(dto.getEmail());
        especialista.setPassword(passwordService.encriptar(dto.getPassword()));
        especialista.setCertificacao(dto.getCertificacao());
        especialista.setInstituicao(dto.getInstituicao());

        Especialista salvo = especialistaRepository.save(especialista);
        return converterParaResponseDTO(salvo);
    }

    @Transactional
    public Quiz criarQuiz(UUID especialistaId, CriarQuizDTO dto) {
        Especialista especialista = especialistaRepository.findById(especialistaId)
                .orElseThrow(() -> new ResourceNotFoundException("Especialista não encontrado"));

        Quiz quiz = new Quiz();
        quiz.setTitulo(dto.getTitulo());
        quiz.setDescricao(dto.getDescricao());
        quiz.setEspecialista(especialista);

        return quizRepository.save(quiz);
    }

    @Transactional
    public Pergunta adicionarPergunta(Long quizId, CriarPerguntaDTO dto) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz não encontrado"));

        Pergunta pergunta = new Pergunta();
        pergunta.setTexto(dto.getTexto());
        pergunta.setCategoria(dto.getCategoria());
        pergunta.setDica(dto.getDica());
        pergunta.setQuiz(quiz);

        return perguntaRepository.save(pergunta);
    }

    @Transactional
    public OpcaoResposta adicionarOpcao(Long perguntaId, CriarOpcaoDTO dto) {
        Pergunta pergunta = perguntaRepository.findById(perguntaId)
                .orElseThrow(() -> new ResourceNotFoundException("Pergunta não encontrada"));

        OpcaoResposta opcao = new OpcaoResposta();
        opcao.setTexto(dto.getTexto());
        opcao.setCorreta(dto.getCorreta());
        opcao.setPesoRisco(dto.getPesoRisco());
        opcao.setPergunta(pergunta);

        return opcaoRespostaRepository.save(opcao);
    }

    @Transactional
    public Video criarVideo(UUID especialistaId, CriarVideoDTO dto) {
        Especialista especialista = especialistaRepository.findById(especialistaId)
                .orElseThrow(() -> new ResourceNotFoundException("Especialista não encontrado"));

        Video video = new Video();
        video.setTitulo(dto.getTitulo());
        video.setUrl(dto.getUrl());
        video.setDuracaoSegundos(dto.getDuracaoSegundos());
        video.setCategoria(dto.getCategoria());
        video.setEspecialista(especialista);

        return videoRepository.save(video);
    }

    @Transactional
    public ErroVideo associarVideoAoErro(Long opcaoId, Long videoId) {
        OpcaoResposta opcao = opcaoRespostaRepository.findById(opcaoId)
                .orElseThrow(() -> new ResourceNotFoundException("Opção não encontrada"));

        if (opcao.getCorreta()) {
            throw new BusinessRuleException("Não se pode associar vídeo a uma resposta correta");
        }

        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Vídeo não encontrado"));

        ErroVideo erroVideo = new ErroVideo();
        erroVideo.setOpcaoResposta(opcao);
        erroVideo.setVideo(video);

        return erroVideoRepository.save(erroVideo);
    }

    private EspecialistaResponseDTO converterParaResponseDTO(Especialista especialista) {
        EspecialistaResponseDTO dto = new EspecialistaResponseDTO();
        dto.setId(especialista.getId());
        dto.setNome(especialista.getNome());
        dto.setEmail(especialista.getEmail());
        dto.setCertificacao(especialista.getCertificacao());
        dto.setInstituicao(especialista.getInstituicao());
        return dto;
    }

    @Transactional
    public Pergunta atualizarPergunta(Long id, CriarPerguntaDTO dto) {
        Pergunta pergunta = perguntaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pergunta não encontrada"));
        pergunta.setTexto(dto.getTexto());
        pergunta.setCategoria(dto.getCategoria());
        pergunta.setDica(dto.getDica());
        return perguntaRepository.save(pergunta);
    }

    @Transactional
    public void removerPergunta(Long id) {
        Pergunta pergunta = perguntaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pergunta não encontrada"));

        List<RespostaUtilizador> respostas = respostaUtilizadorRepository.findByPergunta(pergunta);
        respostaUtilizadorRepository.deleteAll(respostas);

        perguntaRepository.delete(pergunta);
    }
}