package com.luisandro.segurancacultura.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "video")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(nullable = false, length = 255)
    private String url;

    @Column(name = "duracao_segundos")
    private Integer duracaoSegundos;

    @Column(length = 50)
    private String categoria;

    @Column(name = "data_upload")
    private LocalDateTime dataUpload;

    @ManyToOne
    @JoinColumn(name = "id_especialista", nullable = false)
    private Especialista especialista;

    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ErroVideo> erroVideos;

    @OneToMany(mappedBy = "video")
    private List<RecomendacaoVideo> recomendacoes;

    @PrePersist
    protected void onCreate() {
        dataUpload = LocalDateTime.now();
    }
}