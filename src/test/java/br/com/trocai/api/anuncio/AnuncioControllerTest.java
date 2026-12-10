package br.com.trocai.api.anuncio;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Sobe a aplicação inteira com H2 em memória e testa a API de ponta a ponta. */
@SpringBootTest
@AutoConfigureMockMvc
class AnuncioControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    AnuncioRepository repository;

    @BeforeEach
    void limpar() {
        repository.deleteAll();
    }

    private String criar(String json) throws Exception {
        return mvc.perform(post("/anuncios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    @Test
    void criaEBuscaAnuncio() throws Exception {
        String local = criar("""
                {"titulo":"Livro Cálculo I","descricao":"Stewart, 8ª edição","tipo":"VENDA","precoCentavos":4500}
                """);

        mvc.perform(get(local))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Livro Cálculo I"))
                .andExpect(jsonPath("$.tipo").value("VENDA"))
                .andExpect(jsonPath("$.precoCentavos").value(4500));
    }

    @Test
    void filtraPorTipoEPorBusca() throws Exception {
        criar("""
                {"titulo":"Livro Cálculo I","tipo":"TROCA"}""");
        criar("""
                {"titulo":"Calculadora científica","tipo":"DOACAO"}""");
        criar("""
                {"titulo":"Livro de Java","tipo":"VENDA","precoCentavos":3000}""");

        mvc.perform(get("/anuncios")).andExpect(jsonPath("$", hasSize(3)));
        mvc.perform(get("/anuncios").param("tipo", "DOACAO"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titulo").value("Calculadora científica"));
        mvc.perform(get("/anuncios").param("busca", "livro"))
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void atualizaERemove() throws Exception {
        String local = criar("""
                {"titulo":"Livro de Java","tipo":"TROCA"}""");

        mvc.perform(put(local).contentType(MediaType.APPLICATION_JSON).content("""
                {"titulo":"Livro de Java","tipo":"VENDA","precoCentavos":2000}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precoCentavos").value(2000));

        mvc.perform(delete(local)).andExpect(status().isNoContent());
        mvc.perform(get(local)).andExpect(status().isNotFound());
    }

    @Test
    void recusaDadosInvalidos() throws Exception {
        mvc.perform(post("/anuncios").contentType(MediaType.APPLICATION_JSON).content("""
                {"titulo":"","tipo":"TROCA"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.titulo").exists());

        mvc.perform(post("/anuncios").contentType(MediaType.APPLICATION_JSON).content("""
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
