package com.flashmaster.dto;

import com.flashmaster.model.Dificuldade;
import jakarta.validation.constraints.NotNull;

/** Como o estudante achou a carta nesta revisão (1 a 5). Define a próxima data de revisão. */
public record RevisaoRequest(@NotNull Dificuldade dificuldade) {
}
