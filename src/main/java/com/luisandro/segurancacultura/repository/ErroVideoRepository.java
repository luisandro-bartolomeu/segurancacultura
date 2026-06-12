package com.luisandro.segurancacultura.repository;

import com.luisandro.segurancacultura.entity.ErroVideo;
import com.luisandro.segurancacultura.entity.OpcaoResposta;
import com.luisandro.segurancacultura.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface ErroVideoRepository extends JpaRepository<ErroVideo, Long> {
    Optional<ErroVideo> findByOpcaoResposta(OpcaoResposta opcaoResposta);
    List<ErroVideo> findByVideo(Video video);
}