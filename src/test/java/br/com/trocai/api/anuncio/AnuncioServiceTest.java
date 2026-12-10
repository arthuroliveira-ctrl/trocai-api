package br.com.trocai.api.anuncio;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.trocai.api.erro.RegraDeNegocioException;
import org.junit.jupiter.api.Test;

class AnuncioServiceTest {

    @Test
    void vendaSemPrecoERecusada() {
        var req = new AnuncioRequest("Cálculo I", null, TipoAnuncio.VENDA, null);
        assertThatThrownBy(() -> AnuncioService.validarPreco(req))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("precisa de preço");
    }

    @Test
    void trocaComPrecoERecusada() {
        var req = new AnuncioRequest("Cálculo I", null, TipoAnuncio.TROCA, 1000);
        assertThatThrownBy(() -> AnuncioService.validarPreco(req))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("Só anúncio de venda");
    }

    @Test
    void vendaComPrecoEDoacaoSemPrecoSaoAceitas() {
        assertThatCode(() -> AnuncioService.validarPreco(
                new AnuncioRequest("Cálculo I", null, TipoAnuncio.VENDA, 2590))).doesNotThrowAnyException();
        assertThatCode(() -> AnuncioService.validarPreco(
                new AnuncioRequest("Calculadora", null, TipoAnuncio.DOACAO, null))).doesNotThrowAnyException();
    }
}
