package br.com.seunome.apilivros;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
@AutoConfigureMockMvc
class LivroControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    private String json(String titulo, String autor, Integer ano, String genero) throws Exception {
        var no = mapper.createObjectNode();
        if (titulo != null) no.put("titulo", titulo);
        if (autor != null) no.put("autor", autor);
        if (ano != null) no.put("ano", ano);
        if (genero != null) no.put("genero", genero);
        return mapper.writeValueAsString(no);
    }

    private long criar(String titulo) throws Exception {
        String resposta = mvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON)
                        .content(json(titulo, "Autor Teste", 2000, "Teste")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(resposta).get("id").asLong();
    }

    @Test
    void getRetornaLivrosIniciais() throws Exception {
        mvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").isNumber())
                .andExpect(jsonPath("$.livros[*].titulo", hasItem("Harry Potter e a Pedra Filosofal")))
                .andExpect(jsonPath("$.livros[*].titulo", hasItem("O Hobbit")))
                .andExpect(jsonPath("$.livros[*].titulo", hasItem("Dom Casmurro")));
    }

    @Test
    void postCadastraERetorna201() throws Exception {
        mvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON)
                        .content(json("A Sociedade do Anel", "J. R. R. Tolkien", 1954, "Fantasia")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("A Sociedade do Anel"));
        mvc.perform(get("/livros"))
                .andExpect(jsonPath("$.livros[*].titulo", hasItem("A Sociedade do Anel")));
    }

    @Test
    void postComCampoAusenteRetorna400() throws Exception {
        mvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Sem autor", null, 2000, "Teste")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("autor")));
    }

    @Test
    void putAtualizaLivro() throws Exception {
        long id = criar("Para atualizar");
        mvc.perform(put("/livros/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Titulo novo", "Autor Teste", 2001, "Teste")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Titulo novo"))
                .andExpect(jsonPath("$.ano").value(2001));
        mvc.perform(get("/livros"))
                .andExpect(jsonPath("$.livros[*].titulo", hasItem("Titulo novo")));
    }

    @Test
    void putComIdInexistenteRetorna404() throws Exception {
        mvc.perform(put("/livros/9999").contentType(MediaType.APPLICATION_JSON)
                        .content(json("X", "Y", 2000, "Z")))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteExcluiLivro() throws Exception {
        long id = criar("Para excluir");
        mvc.perform(delete("/livros/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/livros"))
                .andExpect(jsonPath("$.livros[*].titulo", not(hasItem("Para excluir"))));
    }

    @Test
    void deleteComIdInexistenteRetorna404() throws Exception {
        mvc.perform(delete("/livros/9999")).andExpect(status().isNotFound());
    }
}
