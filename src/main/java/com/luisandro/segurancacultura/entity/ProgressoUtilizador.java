package com.luisandro.segurancacultura.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "progresso_utilizador", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id_utilizador", "categoria"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProgressoUtilizador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_utilizador", nullable = false)
    private Utilizador utilizador;

    @Column(length = 50, nullable = false)
    private String categoria;

    @Column(name = "ultimo_nivel", length = 20)
    private String ultimoNivel;

    @Column(name = "total_videos_assistidos")
    private Integer totalVideosAssistidos;

    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        dataAtualizacao = LocalDateTime.now();
        if (totalVideosAssistidos == null) totalVideosAssistidos = 0;
    }
}