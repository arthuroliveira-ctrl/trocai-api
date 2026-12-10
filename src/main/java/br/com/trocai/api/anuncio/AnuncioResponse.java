package br.com.trocai.api.anuncio;

import java.time.OffsetDateTime;

/** O que a API devolve. Não expõe a entidade JPA diretamente. */
public record AnuncioResponse(
        Long id,
        String titulo,
        String descricao,
        TipoAnuncio tipo,
        Integer precoCentavos,
        OffsetDateTime criadoEm) {

    static AnuncioResponse de(Anuncio a) {
        return new AnuncioResponse(a.getId(), a.getTitulo(), a.getDescricao(),
                a.getTipo(), a.getPrecoCentavos(), a.getCriadoEm());
    }
}
