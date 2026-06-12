package com.luisandro.segurancacultura.repository;

import com.luisandro.segurancacultura.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {
    List<Video> findByCategoria(String categoria);
    List<Video> findByCategoriaOrderByDataUploadDesc(String categoria);
    Page<Video> findByCategoria(String categoria, Pageable pageable);
    Page<Video> findByCategoriaOrderByDataUploadDesc(String categoria, Pageable pageable);
}