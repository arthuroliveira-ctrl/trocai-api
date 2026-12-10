package br.com.trocai.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.trocai.api.anuncio.AnuncioRepository;
import br.com.trocai.api.estudante.EstudanteRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Base dos testes de ponta a ponta: sobe a aplicação com H2 e ajuda a criar conta e token. */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class ApiTestSupport {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    AnuncioRepository anuncios;

    @Autowired
    EstudanteRepository estudantes;

    @BeforeEach
    void limparBanco() {
        anuncios.deleteAll();
        estudantes.deleteAll();
    }

    protected void cadastrar(String email, String senha) throws Exception {
        mvc.perform(post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"Estudante","email":"%s","senha":"%s"}""".formatted(email, senha)))
                .andExpect(status().isCreated());
    }

    /** Cria a conta, faz login e devolve o cabeçalho "Bearer ...". */
    protected String tokenDe(String email) throws Exception {
        cadastrar(email, "senha-forte-123");
        String corpo = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"%s","senha":"senha-forte-123"}""".formatted(email)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(corpo, "$.token");
    }
}
