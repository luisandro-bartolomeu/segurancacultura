package com.luisandro.segurancacultura.repository;

import com.luisandro.segurancacultura.entity.Quiz;
import com.luisandro.segurancacultura.entity.ResultadoQuiz;
import com.luisandro.segurancacultura.entity.Utilizador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ResultadoQuizRepository extends JpaRepository<ResultadoQuiz, UUID> {
    List<ResultadoQuiz> findByUtilizadorOrderByDataRealizacaoDesc(Utilizador utilizador);
    Optional<ResultadoQuiz> findTopByUtilizadorOrderByDataRealizacaoDesc(Utilizador utilizador);
    List<ResultadoQuiz> findByQuiz(Quiz quiz);

    @Query("SELECT AVG(r.probabilidadeHackeado) FROM ResultadoQuiz r WHERE r.utilizador.id = :utilizadorId")
    Double calcularMediaProbabilidadeRisco(@Param("utilizadorId") UUID utilizadorId);
}