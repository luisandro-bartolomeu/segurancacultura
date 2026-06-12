package com.luisandro.segurancacultura.repository;

import com.luisandro.segurancacultura.entity.Pergunta;
import com.luisandro.segurancacultura.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PerguntaRepository extends JpaRepository<Pergunta, Long> {
    List<Pergunta> findByQuiz(Quiz quiz);
    List<Pergunta> findByCategoria(String categoria);

    @Query("SELECT DISTINCT p FROM Pergunta p LEFT JOIN FETCH p.opcoes WHERE p.quiz = :quiz")
    List<Pergunta> findByQuizWithOpcoes(@Param("quiz") Quiz quiz);
}