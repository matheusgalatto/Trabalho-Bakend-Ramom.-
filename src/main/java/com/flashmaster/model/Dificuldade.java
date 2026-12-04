package com.flashmaster.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.time.LocalDateTime;

/**
 * <<enum>> dificuldade. Quanto MAIOR a dificuldade, MENOR o intervalo até a próxima revisão.
 * 1 = muitoFacil (15 dias) ... 5 = muitoDificil (1 dia)
 */
public enum Dificuldade {
    MUITO_FACIL(1, 15),
    FACIL(2, 7),
    MEDIO(3, 4),
    DIFICIL(4, 2),
    MUITO_DIFICIL(5, 1);

    private final int codigo;
    private final int intervaloDias;

    Dificuldade(int codigo, int intervaloDias) {
        this.codigo = codigo;
        this.intervaloDias = intervaloDias;
    }

    @JsonValue
    public int getCodigo() { return codigo; }

    public int getIntervaloDias() { return intervaloDias; }

    /** Data em que a carta deve ser revisada novamente, a partir de {@code base}. */
    public LocalDateTime proximaRevisao(LocalDateTime base) {
        return base.plusDays(intervaloDias);
    }

    @JsonCreator
    public static Dificuldade fromCodigo(int codigo) {
        for (Dificuldade d : values()) {
            if (d.codigo == codigo) return d;
        }
        throw new IllegalArgumentException("dificuldade deve ser de 1 a 5");
    }
}
