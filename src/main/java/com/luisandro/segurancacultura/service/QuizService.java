package com.luisandro.segurancacultura.service;

import com.luisandro.segurancacultura.dto.*;
import com.luisandro.segurancacultura.entity.*;
import com.luisandro.segurancacultura.repository.*;
import com.luisandro.segurancacultura.exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final PerguntaRepository perguntaRepository;
    private final OpcaoRespostaRepository opcaoRespostaRepository;
    private final RespostaUtilizadorRepository respostaUtilizadorRepository;
    private final ResultadoQuizRepository resultadoQuizRepository;
    private final ErroVideoRepository erroVideoRepository;
    private final RecomendacaoVideoRepository recomendacaoVideoRepository;
    private final ProgressoUtilizadorRepository progressoUtilizadorRepository;
    private final UtilizadorRepository utilizadorRepository;
    private final EspecialistaRepository especialistaRepository;

    @Transactional
    public ResultadoQuizDTO submeterQuiz(UUID utilizadorId, SubmissaoQuizDTO submissao) {
        Utilizador utilizador = utilizadorRepository.findById(utilizadorId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));

        Quiz quiz = quizRepository.findById(submissao.getQuizId())
                .orElseThrow(() -> new ResourceNotFoundException("Quiz não encontrado"));

        int pontuacao = 0;
        int somaPesosRisco = 0;
        int totalPerguntas = submissao.getRespostas().size();
        List<RespostaUtilizador> respostasSalvas = new ArrayList<>();

        // Processar cada resposta
        for (RespostaDTO respostaDTO : submissao.getRespostas()) {
            Pergunta pergunta = perguntaRepository.findById(respostaDTO.getPerguntaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Pergunta não encontrada"));

            OpcaoResposta opcaoEscolhida = opcaoRespostaRepository.findById(respostaDTO.getOpcaoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Opção não encontrada"));

            // Verificar se a opção pertence à pergunta
            if (!opcaoEscolhida.getPergunta().getId().equals(pergunta.getId())) {
                throw new BusinessRuleException("Opção não pertence à pergunta");
            }

            // Calcular pontuação
            if (opcaoEscolhida.getCorreta()) {
                pontuacao++;
            }

            // Acumular peso de risco
            somaPesosRisco += opcaoEscolhida.getPesoRisco() != null ? opcaoEscolhida.getPesoRisco() : 0;

            // Salvar resposta
            RespostaUtilizador resposta = new RespostaUtilizador();
            resposta.setUtilizador(utilizador);
            resposta.setPergunta(pergunta);
            resposta.setOpcao(opcaoEscolhida);
            respostasSalvas.add(respostaUtilizadorRepository.save(resposta));
        }

        // Calcular nível e probabilidade
        double percentualAcertos = (pontuacao * 100.0) / totalPerguntas;
        String nivel = calcularNivel(percentualAcertos);

        // Probabilidade de ser hackeado com base nos pesos de risco
        int probabilidadeHackeado = calcularProbabilidadeHackeado(somaPesosRisco, totalPerguntas);

        // Salvar resultado
        ResultadoQuiz resultado = new ResultadoQuiz();
        resultado.setUtilizador(utilizador);
        resultado.setQuiz(quiz);
        resultado.setPontuacao(pontuacao);
        resultado.setNivel(nivel);
        resultado.setProbabilidadeHackeado(probabilidadeHackeado);
        ResultadoQuiz resultadoSalvo = resultadoQuizRepository.save(resultado);

        // Associar respostas ao resultado
        for (RespostaUtilizador resposta : respostasSalvas) {
            resposta.setResultadoQuiz(resultadoSalvo);
            respostaUtilizadorRepository.save(resposta);
        }

        // Gerar recomendações de vídeos baseadas nos erros
        List<RecomendacaoVideo> recomendacoes = gerarRecomendacoesVideos(resultadoSalvo, submissao.getRespostas());

        // Atualizar progresso do utilizador
        atualizarProgressoUtilizador(utilizador, submissao.getRespostas());

        return converterParaDTO(resultadoSalvo, recomendacoes);
    }

    private String calcularNivel(double percentualAcertos) {
        if (percentualAcertos >= 90) return "Avançado";
        if (percentualAcertos >= 70) return "Intermediário";
        if (percentualAcertos >= 50) return "Básico";
        return "Iniciante";
    }

    private int calcularProbabilidadeHackeado(int somaPesosRisco, int totalPerguntas) {
        // Cada pergunta tem peso máximo 10, mínimo 0
        int pesoMaximoPossivel = totalPerguntas * 10;
        if (pesoMaximoPossivel == 0) return 0;

        // Quanto maior o peso acumulado, maior a probabilidade
        double probabilidade = (somaPesosRisco * 100.0) / pesoMaximoPossivel;
        return (int) Math.round(probabilidade);
    }

    private List<RecomendacaoVideo> gerarRecomendacoesVideos(ResultadoQuiz resultado, List<RespostaDTO> respostas) {
        List<RecomendacaoVideo> recomendacoes = new ArrayList<>();

        for (RespostaDTO respostaDTO : respostas) {
            OpcaoResposta opcao = opcaoRespostaRepository.findById(respostaDTO.getOpcaoId()).orElse(null);

            // Se a resposta foi errada, procurar vídeo associado
            if (opcao != null && !opcao.getCorreta()) {
                Optional<ErroVideo> erroVideoOpt = erroVideoRepository.findByOpcaoResposta(opcao);

                if (erroVideoOpt.isPresent()) {
                    Video video = erroVideoOpt.get().getVideo();

                    RecomendacaoVideo recomendacao = new RecomendacaoVideo();
                    recomendacao.setResultadoQuiz(resultado);
                    recomendacao.setVideo(video);
                    recomendacao.setVisualizado(false);
                    recomendacoes.add(recomendacaoVideoRepository.save(recomendacao));
                }
            }
        }

        return recomendacoes;
    }

    private void atualizarProgressoUtilizador(Utilizador utilizador, List<RespostaDTO> respostas) {
        // Agrupar erros por categoria
        Map<String, Long> errosPorCategoria = new HashMap<>();

        for (RespostaDTO respostaDTO : respostas) {
            OpcaoResposta opcao = opcaoRespostaRepository.findById(respostaDTO.getOpcaoId()).orElse(null);
            if (opcao != null && !opcao.getCorreta()) {
                String categoria = opcao.getPergunta().getCategoria();
                errosPorCategoria.put(categoria, errosPorCategoria.getOrDefault(categoria, 0L) + 1);
            }
        }

        // Atualizar ou criar progresso para cada categoria com erro
        for (Map.Entry<String, Long> entry : errosPorCategoria.entrySet()) {
            String categoria = entry.getKey();
            Optional<ProgressoUtilizador> progressoOpt = progressoUtilizadorRepository.findByUtilizadorAndCategoria(utilizador, categoria);

            ProgressoUtilizador progresso;
            if (progressoOpt.isPresent()) {
                progresso = progressoOpt.get();
                // Se tem muitos erros, rebaixar nível
                if (entry.getValue() > 2 && "Avançado".equals(progresso.getUltimoNivel())) {
                    progresso.setUltimoNivel("Intermediário");
                }
            } else {
                progresso = new ProgressoUtilizador();
                progresso.setUtilizador(utilizador);
                progresso.setCategoria(categoria);
                progresso.setUltimoNivel("Iniciante");
                progresso.setTotalVideosAssistidos(0);
            }

            progressoUtilizadorRepository.save(progresso);
        }
    }

    private ResultadoQuizDTO converterParaDTO(ResultadoQuiz resultado, List<RecomendacaoVideo> recomendacoes) {
        ResultadoQuizDTO dto = new ResultadoQuizDTO();
        dto.setId(resultado.getId());
        dto.setPontuacao(resultado.getPontuacao());
        dto.setNivel(resultado.getNivel());
        dto.setProbabilidadeHackeado(resultado.getProbabilidadeHackeado());
        dto.setDataRealizacao(resultado.getDataRealizacao());

        List<VideoRecomendadoDTO> videosDTO = recomendacoes.stream()
                .map(rec -> {
                    VideoRecomendadoDTO videoDTO = new VideoRecomendadoDTO();
                    videoDTO.setVideoId(rec.getVideo().getId());
                    videoDTO.setTitulo(rec.getVideo().getTitulo());
                    videoDTO.setUrl(rec.getVideo().getUrl());
                    videoDTO.setDuracaoSegundos(rec.getVideo().getDuracaoSegundos());
                    videoDTO.setCategoria(rec.getVideo().getCategoria());
                    videoDTO.setVisualizado(rec.getVisualizado());
                    return videoDTO;
                })
                .collect(Collectors.toList());

        dto.setVideosRecomendados(videosDTO);
        return dto;
    }

    public List<QuizDTO> listarQuizzesDisponiveis() {
        return quizRepository.findAllByOrderByDataCriacaoDesc().stream()
                .map(this::converterQuizParaDTO)
                .collect(Collectors.toList());
    }

    public Page<QuizDTO> listarQuizzesDisponiveisPaginado(Pageable pageable) {
        return quizRepository.findAllByOrderByDataCriacaoDesc(pageable)
                .map(this::converterQuizParaDTO);
    }

    private QuizDTO converterQuizParaDTO(Quiz quiz) {
        QuizDTO dto = new QuizDTO();
        dto.setId(quiz.getId());
        dto.setTitulo(quiz.getTitulo());
        dto.setDescricao(quiz.getDescricao());
        dto.setDataCriacao(quiz.getDataCriacao());
        dto.setTotalPerguntas(quiz.getTotalPerguntas() != null ? quiz.getTotalPerguntas() : 0L);
        return dto;
    }

    public PerguntasQuizDTO obterPerguntasDoQuiz(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz não encontrado"));

        List<Pergunta> perguntas = perguntaRepository.findByQuizWithOpcoes(quiz);

        PerguntasQuizDTO dto = new PerguntasQuizDTO();
        dto.setQuizId(quiz.getId());
        dto.setTitulo(quiz.getTitulo());

        List<PerguntaDTO> perguntasDTO = perguntas.stream()
                .map(this::converterPerguntaParaDTO)
                .collect(Collectors.toList());

        dto.setPerguntas(perguntasDTO);
        return dto;
    }

    private PerguntaDTO converterPerguntaParaDTO(Pergunta pergunta) {
        PerguntaDTO dto = new PerguntaDTO();
        dto.setId(pergunta.getId());
        dto.setTexto(pergunta.getTexto());
        dto.setCategoria(pergunta.getCategoria());
        dto.setDica(pergunta.getDica());

        List<OpcaoDTO> opcoes = (pergunta.getOpcoes() != null ? pergunta.getOpcoes() : new ArrayList<OpcaoResposta>()).stream()
                .map(opcao -> {
                    OpcaoDTO opcaoDTO = new OpcaoDTO();
                    opcaoDTO.setId(opcao.getId());
                    opcaoDTO.setTexto(opcao.getTexto());
                    // Não enviar se é correta ou peso para o cliente (para não dar spoiler)
                    return opcaoDTO;
                })
                .collect(Collectors.toList());

        dto.setOpcoes(opcoes);
        return dto;
    }

    public QuizDTO obterQuiz(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz não encontrado"));
        return converterQuizParaDTO(quiz);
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
    public Quiz atualizarQuiz(Long id, CriarQuizDTO dto) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz não encontrado"));
        quiz.setTitulo(dto.getTitulo());
        quiz.setDescricao(dto.getDescricao());
        return quizRepository.save(quiz);
    }

    @Transactional
    public void removerQuiz(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz não encontrado"));
        List<ResultadoQuiz> resultados = resultadoQuizRepository.findByQuiz(quiz);
        for (ResultadoQuiz res : resultados) {
            List<RespostaUtilizador> respostas = respostaUtilizadorRepository.findByResultadoQuiz(res);
            respostaUtilizadorRepository.deleteAll(respostas);
            resultadoQuizRepository.delete(res);
        }
        quizRepository.delete(quiz);
    }

    public List<ResultadoQuizDTO> obterResultadosAnteriores(Long quizId, UUID utilizadorId) {
        Utilizador utilizador = utilizadorRepository.findById(utilizadorId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));
        List<ResultadoQuiz> resultados = resultadoQuizRepository.findByUtilizadorOrderByDataRealizacaoDesc(utilizador);
        return resultados.stream()
                .filter(r -> r.getQuiz().getId().equals(quizId))
                .map(res -> converterParaDTO(res, res.getRecomendacoes() != null ? res.getRecomendacoes() : new ArrayList<>()))
                .collect(Collectors.toList());
    }
}