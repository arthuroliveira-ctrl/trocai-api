package br.com.trocai.api.seguranca;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.trocai.api.ApiTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class AuthControllerTest extends ApiTestSupport {

    @Test
    void cadastroNaoDevolveSenha() throws Exception {
        mvc.perform(post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"Ana","email":"Ana@Exemplo.com","senha":"senha-forte-123"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ana@exemplo.com"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void emailRepetidoDa409() throws Exception {
        cadastrar("ana@exemplo.com", "senha-forte-123");
        mvc.perform(post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"Ana","email":"ana@exemplo.com","senha":"outra-senha-123"}"""))
                .andExpect(status().isConflict());
    }

    @Test
    void senhaCurtaDa400() throws Exception {
        mvc.perform(post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"Ana","email":"ana@exemplo.com","senha":"123"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.senha").exists());
    }

    @Test
    void loginDevolveToken() throws Exception {
        cadastrar("ana@exemplo.com", "senha-forte-123");
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"ana@exemplo.com","senha":"senha-forte-123"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"));
    }

    @Test
    void senhaErradaEEmailInexistenteDao401ComAMesmaMensagem() throws Exception {
        cadastrar("ana@exemplo.com", "senha-forte-123");
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"ana@exemplo.com","senha":"senha-errada"}"""))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("E-mail ou senha inválidos"));
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"ninguem@exemplo.com","senha":"senha-forte-123"}"""))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("E-mail ou senha inválidos"));
    }
}
