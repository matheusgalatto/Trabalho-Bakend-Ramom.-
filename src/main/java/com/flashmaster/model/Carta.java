package com.flashmaster.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "carta")
@Getter @Setter @NoArgsConstructor
public class Carta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_carta")
    private Long idCarta;

    @Column(nullable = false, length = 2000)
    private String pergunta;

    @Column(nullable = false, length = 2000)
    private String resposta;

    @Column(name = "data_criacao_carta", nullable = false, updatable = false)
    private LocalDateTime dataCriacaoCarta;

    /** Data em que a carta deve ser revisada (calculada a partir da dificuldade). */
    @Column(name = "data_revisao", nullable = false)
    private LocalDateTime dataRevisao;

    /** idBaralho:Long<FK> */
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_baralho", nullable = false)
    private Baralho baralho;

    @Column(nullable = false)
    private Dificuldade dificuldade;

    @PrePersist
    void aoCriar() { this.dataCriacaoCarta = LocalDateTime.now(); }
}
