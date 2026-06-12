package com.luisandro.segurancacultura.repository;

import com.luisandro.segurancacultura.entity.Quiz;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findAllByOrderByDataCriacaoDesc();
    Page<Quiz> findAllByOrderByDataCriacaoDesc(Pageable pageable);
}