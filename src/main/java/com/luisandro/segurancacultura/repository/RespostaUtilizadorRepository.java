package com.luisandro.segurancacultura.repository;

import com.luisandro.segurancacultura.entity.Pergunta;
import com.luisandro.segurancacultura.entity.RespostaUtilizador;
import com.luisandro.segurancacultura.entity.ResultadoQuiz;
import com.luisandro.segurancacultura.entity.Utilizador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RespostaUtilizadorRepository extends JpaRepository<RespostaUtilizador, Long> {
    List<RespostaUtilizador> findByUtilizador(Utilizador utilizador);
    List<RespostaUtilizador> findByResultadoQuiz(ResultadoQuiz resultadoQuiz);
    List<RespostaUtilizador> findByPergunta(Pergunta pergunta);

    @Query("SELECT r FROM RespostaUtilizador r WHERE r.resultadoQuiz.id = :resultadoId AND r.opcao.correta = false")
    List<RespostaUtilizador> findRespostasErradasByResultadoId(@Param("resultadoId") Long resultadoId);
}