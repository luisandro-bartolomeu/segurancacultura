package com.luisandro.segurancacultura.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "quiz")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Quiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "data_criacao")
    private LocalDate dataCriacao;

    @org.hibernate.annotations.Formula("(SELECT COUNT(*) FROM pergunta p WHERE p.id_quiz = id)")
    private Long totalPerguntas;

    @ManyToOne
    @JoinColumn(name = "id_especialista", nullable = false)
    private Especialista especialista;

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL)
    private List<Pergunta> perguntas;

    @OneToMany(mappedBy = "quiz")
    private List<ResultadoQuiz> resultados;

    @PrePersist
    protected void onCreate() {
        dataCriacao = LocalDate.now();
    }
}