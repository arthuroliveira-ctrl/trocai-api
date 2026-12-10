package br.com.trocai.api.anuncio;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.trocai.api.ApiTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class AnuncioControllerTest extends ApiTestSupport {

    private String ana;

    @BeforeEach
    void entrar() throws Exception {
        ana = tokenDe("ana@exemplo.com");
    }

    private String criar(String token, String json) throws Exception {
        return mvc.perform(post("/anuncios").header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    @Test
    void criaEBuscaAnuncioSemPrecisarDeLoginParaVer() throws Exception {
        String local = criar(ana, """
                {"titulo":"Livro Cálculo I","descricao":"Stewart, 8ª edição","tipo":"VENDA","precoCentavos":4500}
                """);

        mvc.perform(get(local))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Livro Cálculo I"))
                .andExpect(jsonPath("$.precoCentavos").value(4500))
                .andExpect(jsonPath("$.donoId").isNumber());
    }

    @Test
    void filtraPorTipoEPorBusca() throws Exception {
        criar(ana, """
                {"titulo":"Livro Cálculo I","tipo":"TROCA"}""");
        criar(ana, """
                {"titulo":"Calculadora científica","tipo":"DOACAO"}""");
        criar(ana, """
                {"titulo":"Livro de Java","tipo":"VENDA","precoCentavos":3000}""");

        mvc.perform(get("/anuncios")).andExpect(jsonPath("$", hasSize(3)));
        mvc.perform(get("/anuncios").param("tipo", "DOACAO"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titulo").value("Calculadora científica"));
        mvc.perform(get("/anuncios").param("busca", "livro"))
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void donoAtualizaERemove() throws Exception {
        String local = criar(ana, """
                {"titulo":"Livro de Java","tipo":"TROCA"}""");

        mvc.perform(put(local).header(HttpHeaders.AUTHORIZATION, ana)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                {"titulo":"Livro de Java","tipo":"VENDA","precoCentavos":2000}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precoCentavos").value(2000));

        mvc.perform(delete(local).header(HttpHeaders.AUTHORIZATION, ana)).andExpect(status().isNoContent());
        mvc.perform(get(local)).andExpect(status().isNotFound());
    }

    @Test
    void outroEstudanteNaoEditaNemRemove() throws Exception {
        String local = criar(ana, """
                {"titulo":"Livro de Java","tipo":"TROCA"}""");
        String bruno = tokenDe("bruno@exemplo.com");

        mvc.perform(put(local).header(HttpHeaders.AUTHORIZATION, bruno)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                {"titulo":"Roubado","tipo":"TROCA"}"""))
                .andExpect(status().isForbidden());
        mvc.perform(delete(local).header(HttpHeaders.AUTHORIZATION, bruno)).andExpect(status().isForbidden());
        mvc.perform(get(local)).andExpect(jsonPath("$.titulo").value("Livro de Java"));
    }

    @Test
    void semTokenOuComTokenInvalidoNaoCria() throws Exception {
        String json = """
                {"titulo":"Livro","tipo":"TROCA"}""";
        mvc.perform(post("/anuncios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/anuncios").header(HttpHeaders.AUTHORIZATION, "Bearer token-falso")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void recusaDadosInvalidos() throws Exception {
        mvc.perform(post("/anuncios").header(HttpHeaders.AUTHORIZATION, ana)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                {"titulo":"","tipo":"TROCA"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.titulo").exists());

        mvc.perform(post("/anuncios").header(HttpHeaders.AUTHORIZATION, ana)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                {"titulo":"Livro","tipo":"VENDA"}"""))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Anúncio de venda precisa de preço"));
    }

    @Test
    void anuncioInexistenteDa404() throws Exception {
        mvc.perform(get("/anuncios/999")).andExpect(status().isNotFound())
                .andExpect(header().string("Content-Type", "application/problem+json"));
    }
}
