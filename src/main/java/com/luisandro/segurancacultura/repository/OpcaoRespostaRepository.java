package com.luisandro.segurancacultura.repository;

import com.luisandro.segurancacultura.entity.OpcaoResposta;
import com.luisandro.segurancacultura.entity.Pergunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OpcaoRespostaRepository extends JpaRepository<OpcaoResposta, Long> {
    List<OpcaoResposta> findByPergunta(Pergunta pergunta);
    List<OpcaoResposta> findByPerguntaAndCorreta(Pergunta pergunta, boolean correta);
}