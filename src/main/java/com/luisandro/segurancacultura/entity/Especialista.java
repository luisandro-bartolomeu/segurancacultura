package com.luisandro.segurancacultura.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "especialista")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Especialista {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;  // 👈 ADICIONADO - será armazenada com hash (BCrypt)

    @Column(length = 100)
    private String certificacao;

    @Column(length = 100)
    private String instituicao;

    @OneToMany(mappedBy = "especialista", cascade = CascadeType.ALL)
    private List<Quiz> quizzes;

    @OneToMany(mappedBy = "especialista", cascade = CascadeType.ALL)
    private List<Video> videos;
}