package com.luisandro.segurancacultura.service;

import com.luisandro.segurancacultura.entity.ProgressoUtilizador;
import com.luisandro.segurancacultura.entity.ResultadoQuiz;
import com.luisandro.segurancacultura.entity.Utilizador;
import com.luisandro.segurancacultura.exception.ResourceNotFoundException;
import com.luisandro.segurancacultura.repository.ProgressoUtilizadorRepository;
import com.luisandro.segurancacultura.repository.ResultadoQuizRepository;
import com.luisandro.segurancacultura.repository.UtilizadorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProgressService {

    private final ProgressoUtilizadorRepository progressoRepository;
    private final ResultadoQuizRepository resultadoQuizRepository;
    private final UtilizadorRepository utilizadorRepository;

    public Map<String, Object> getMyOverallProgress(UUID utilizadorId) {
        Utilizador utilizador = utilizadorRepository.findById(utilizadorId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));

        List<ProgressoUtilizador> progressos = progressoRepository.findByUtilizadorOrderByDataAtualizacaoDesc(utilizador);
        List<ResultadoQuiz> resultados = resultadoQuizRepository.findByUtilizadorOrderByDataRealizacaoDesc(utilizador);

        long totalQuizzesRealizados = resultados.size();
        int totalVideosWatched = progressos.stream()
                .mapToInt(p -> p.getTotalVideosAssistidos() != null ? p.getTotalVideosAssistidos() : 0)
                .sum();
        Double mediaRisco = resultadoQuizRepository.calcularMediaProbabilidadeRisco(utilizadorId);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalQuizzesCompleted", totalQuizzesRealizados);
        stats.put("totalVideosWatched", totalVideosWatched);
        stats.put("averageRiskPercentage", mediaRisco != null ? Math.round(mediaRisco) : 0);
        stats.put("categoriesProgress", progressos.stream().map(p -> Map.of(
                "category", p.getCategoria(),
                "level", p.getUltimoNivel(),
                "videosWatched", p.getTotalVideosAssistidos() != null ? p.getTotalVideosAssistidos() : 0,
                "lastUpdated", p.getDataAtualizacao()
        )).collect(Collectors.toList()));

        return stats;
    }

    public ProgressoUtilizador getProgressByCategory(UUID utilizadorId, String category) {
        Utilizador utilizador = utilizadorRepository.findById(utilizadorId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));

        return progressoRepository.findByUtilizadorAndCategoria(utilizador, category)
                .orElseThrow(() -> new ResourceNotFoundException("Progresso não encontrado para a categoria: " + category));
    }

    public List<Map<String, Object>> getFullHistory(UUID utilizadorId) {
        Utilizador utilizador = utilizadorRepository.findById(utilizadorId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));

        List<ResultadoQuiz> resultados = resultadoQuizRepository.findByUtilizadorOrderByDataRealizacaoDesc(utilizador);

        return resultados.stream().map(r -> {
            Map<String, Object> entry = new HashMap<>();
            entry.put("resultId", r.getId());
            entry.put("quizTitle", r.getQuiz().getTitulo());
            entry.put("score", r.getPontuacao());
            entry.put("level", r.getNivel());
            entry.put("riskProbability", r.getProbabilidadeHackeado());
            entry.put("date", r.getDataRealizacao());
            return entry;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getLeaderboard() {
        List<ResultadoQuiz> resultados = resultadoQuizRepository.findAll();
        Map<String, Optional<ResultadoQuiz>> userBest = resultados.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getUtilizador().getNome(),
                        Collectors.maxBy(Comparator.comparingInt(ResultadoQuiz::getPontuacao))
                ));

        List<Map<String, Object>> leaderboard = new ArrayList<>();
        userBest.forEach((name, opt) -> {
            if (opt.isPresent()) {
                ResultadoQuiz best = opt.get();
                Map<String, Object> entry = new HashMap<>();
                entry.put("username", name);
                entry.put("bestScore", best.getPontuacao());
                entry.put("level", best.getNivel());
                entry.put("completedAt", best.getDataRealizacao());
                leaderboard.add(entry);
            }
        });

        leaderboard.sort((a, b) -> Integer.compare((Integer) b.get("bestScore"), (Integer) a.get("bestScore")));
        return leaderboard;
    }
}
