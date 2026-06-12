package com.luisandro.segurancacultura.repository;

import com.luisandro.segurancacultura.entity.RecomendacaoVideo;
import com.luisandro.segurancacultura.entity.ResultadoQuiz;
import com.luisandro.segurancacultura.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface RecomendacaoVideoRepository extends JpaRepository<RecomendacaoVideo, Long> {
    List<RecomendacaoVideo> findByResultadoQuiz(ResultadoQuiz resultadoQuiz);
    List<RecomendacaoVideo> findByResultadoQuizAndVisualizadoFalse(ResultadoQuiz resultadoQuiz);
    long countByResultadoQuiz_Utilizador_IdAndVisualizadoTrue(UUID utilizadorId);
    List<RecomendacaoVideo> findByVideo(Video video);
}