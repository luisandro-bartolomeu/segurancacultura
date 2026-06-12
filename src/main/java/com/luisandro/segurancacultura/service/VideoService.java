package com.luisandro.segurancacultura.service;

import com.luisandro.segurancacultura.dto.CriarVideoDTO;
import com.luisandro.segurancacultura.dto.VideoRecomendadoDTO;
import com.luisandro.segurancacultura.entity.Especialista;
import com.luisandro.segurancacultura.entity.ErroVideo;
import com.luisandro.segurancacultura.entity.RecomendacaoVideo;
import com.luisandro.segurancacultura.entity.Video;
import com.luisandro.segurancacultura.exception.ResourceNotFoundException;
import com.luisandro.segurancacultura.repository.ErroVideoRepository;
import com.luisandro.segurancacultura.repository.EspecialistaRepository;
import com.luisandro.segurancacultura.repository.RecomendacaoVideoRepository;
import com.luisandro.segurancacultura.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VideoService {

    private final VideoRepository videoRepository;
    private final ErroVideoRepository erroVideoRepository;
    private final RecomendacaoVideoRepository recomendacaoVideoRepository;
    private final EspecialistaRepository especialistaRepository;

    public List<VideoRecomendadoDTO> listarVideosPorCategoria(String categoria) {
        List<Video> videos = videoRepository.findByCategoriaOrderByDataUploadDesc(categoria);
        return videos.stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public Page<VideoRecomendadoDTO> listarVideosPorCategoriaPaginado(String categoria, Pageable pageable) {
        return videoRepository.findByCategoriaOrderByDataUploadDesc(categoria, pageable)
                .map(this::converterParaDTO);
    }

    public List<VideoRecomendadoDTO> listarTodosVideos() {
        return videoRepository.findAll().stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public Page<VideoRecomendadoDTO> listarTodosVideosPaginado(Pageable pageable) {
        return videoRepository.findAll(pageable)
                .map(this::converterParaDTO);
    }

    public VideoRecomendadoDTO obterVideoPorId(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vídeo não encontrado"));
        return converterParaDTO(video);
    }

    @Transactional
    public Video criarVideo(UUID especialistaId, CriarVideoDTO dto) {
        Especialista especialista = especialistaRepository.findById(especialistaId)
                .orElseThrow(() -> new ResourceNotFoundException("Especialista não encontrado"));

        Video video = new Video();
        video.setTitulo(dto.getTitulo());
        video.setUrl(dto.getUrl());
        video.setDuracaoSegundos(dto.getDuracaoSegundos());
        video.setCategoria(dto.getCategoria());
        video.setEspecialista(especialista);

        return videoRepository.save(video);
    }

    @Transactional
    public Video atualizarVideo(Long id, CriarVideoDTO dto) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vídeo não encontrado"));

        video.setTitulo(dto.getTitulo());
        video.setUrl(dto.getUrl());
        video.setDuracaoSegundos(dto.getDuracaoSegundos());
        video.setCategoria(dto.getCategoria());

        return videoRepository.save(video);
    }

    @Transactional
    public void removerVideo(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vídeo não encontrado"));

        // Apagar as referências a este vídeo
        List<ErroVideo> erroVideos = erroVideoRepository.findByVideo(video);
        erroVideoRepository.deleteAll(erroVideos);

        List<RecomendacaoVideo> recs = recomendacaoVideoRepository.findByVideo(video);
        recomendacaoVideoRepository.deleteAll(recs);

        videoRepository.delete(video);
    }

    private VideoRecomendadoDTO converterParaDTO(Video video) {
        VideoRecomendadoDTO dto = new VideoRecomendadoDTO();
        dto.setVideoId(video.getId());
        dto.setTitulo(video.getTitulo());
        dto.setUrl(video.getUrl());
        dto.setDuracaoSegundos(video.getDuracaoSegundos());
        dto.setCategoria(video.getCategoria());
        return dto;
    }
}