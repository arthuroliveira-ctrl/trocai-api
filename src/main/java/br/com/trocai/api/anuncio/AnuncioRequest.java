package br.com.trocai.api.anuncio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** O que o cliente envia para criar ou editar um anúncio. */
public record AnuncioRequest(
        @NotBlank @Size(max = 120) String titulo,
        @Size(max = 2000) String descricao,
        @NotNull TipoAnuncio tipo,
        @PositiveOrZero Integer precoCentavos) {
}
