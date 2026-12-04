package com.flashmaster.dto;

import com.flashmaster.model.Baralho;

import java.time.LocalDateTime;

public record BaralhoResponse(Long idBaralho, String titulo, String descricao, String categoria,
                              LocalDateTime dataCriacao, Long idUser) {
    public static BaralhoResponse from(Baralho b) {
        return new BaralhoResponse(b.getIdBaralho(), b.getTitulo(), b.getDescricao(), b.getCategoria(),
                b.getDataCriacao(), b.getUser().getIdUser());
    }
}
