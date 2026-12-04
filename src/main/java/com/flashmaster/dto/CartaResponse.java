package com.flashmaster.dto;

import com.flashmaster.model.Carta;
import com.flashmaster.model.Dificuldade;

import java.time.LocalDateTime;

public record CartaResponse(Long idCarta, String pergunta, String resposta,
                            LocalDateTime dataCriacaoCarta, LocalDateTime dataRevisao,
                            Long idBaralho, Dificuldade dificuldade) {
    public static CartaResponse from(Carta c) {
        return new CartaResponse(c.getIdCarta(), c.getPergunta(), c.getResposta(),
                c.getDataCriacaoCarta(), c.getDataRevisao(),
                c.getBaralho().getIdBaralho(), c.getDificuldade());
    }
}
