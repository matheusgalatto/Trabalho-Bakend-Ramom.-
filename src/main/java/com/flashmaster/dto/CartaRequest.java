package com.flashmaster.dto;

import com.flashmaster.model.Dificuldade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** idBaralho é obrigatório na criação (POST /cartas) e ignorado na edição (PUT). */
public record CartaRequest(Long idBaralho,
                           @NotBlank String pergunta,
                           @NotBlank String resposta,
                           @NotNull Dificuldade dificuldade) {
}
