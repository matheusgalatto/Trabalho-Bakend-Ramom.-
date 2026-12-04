package com.flashmaster.dto;

import jakarta.validation.constraints.NotBlank;

public record BaralhoRequest(@NotBlank String titulo, String descricao, String categoria) {
}
