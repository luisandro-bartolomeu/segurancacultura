package com.luisandro.segurancacultura.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "utilizador")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Utilizador {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Perfil perfil;

    @Column(name = "data_registo", nullable = false)
    private LocalDateTime dataRegisto;

    @OneToMany(mappedBy = "utilizador", cascade = CascadeType.ALL)
    private List<RespostaUtilizador> respostas;

    @OneToMany(mappedBy = "utilizador", cascade = CascadeType.ALL)
    private List<ResultadoQuiz> resultados;

    @OneToMany(mappedBy = "utilizador", cascade = CascadeType.ALL)
    private List<ProgressoUtilizador> progressos;

    public enum Perfil {
        estudante, cidadao, profissional
    }

    @PrePersist
    protected void onCreate() {
        dataRegisto = LocalDateTime.now();
    }
}