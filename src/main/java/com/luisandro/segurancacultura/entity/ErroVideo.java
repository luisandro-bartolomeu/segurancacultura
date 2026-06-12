package com.luisandro.segurancacultura.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "erro_video")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErroVideo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "id_opcao_resposta", unique = true, nullable = false)
    private OpcaoResposta opcaoResposta;

    @ManyToOne
    @JoinColumn(name = "id_video", nullable = false)
    private Video video;
}