package com.flashmaster.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "baralho")
@Getter @Setter @NoArgsConstructor
public class Baralho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_baralho")
    private Long idBaralho;

    @Column(nullable = false)
    private String titulo;

    private String descricao;

    private String categoria;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    /** idUser:Long<FK> */
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_user", nullable = false)
    private User user;

    @OneToMany(mappedBy = "baralho", cascade = CascadeType.REMOVE)
    private List<Carta> cartas = new ArrayList<>();

    @PrePersist
    void aoCriar() { this.dataCriacao = LocalDateTime.now(); }
}
