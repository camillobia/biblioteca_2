package biblioteca;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.filter.CharacterEncodingFilter;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class LivroControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(new CharacterEncodingFilter("UTF-8", true))
                .build();
    }

    @Test
    @DisplayName("GET / deve retornar 200 com mensagem de boas-vindas")
    void paginaInicial() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem")
                        .value("Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions"));
    }

 
    @Test
    @DisplayName("GET /livros deve retornar a lista de livros e 200")
    void listarLivros() throws Exception {
        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].titulo").value("Introdução à Programação"))
                .andExpect(jsonPath("$[1].titulo").value("Redes de Computadores"));
    }

  
    @Test
    @DisplayName("POST /livros/cadastrar deve cadastrar um livro e retornar 201")
    void cadastrarLivro() throws Exception {
        mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Banco de Dados para Iniciantes",
                                  "autor": "Maria Souza",
                                  "editora": "EduTech",
                                  "ano": 2023,
                                  "categoria": "Informática",
                                  "status": "Disponível"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.titulo").value("Banco de Dados para Iniciantes"))
                .andExpect(jsonPath("$.status").value("Disponível"));

        mockMvc.perform(get("/livros")).andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    @DisplayName("POST /livros/cadastrar com dados inválidos deve retornar 400")
    void cadastrarLivroInvalido() throws Exception {
        mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"\",\"status\":\"Perdido\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.titulo").exists());
    }


    @Test
    @DisplayName("GET /livros/{id} deve retornar os dados do livro")
    void consultarPorId() throws Exception {
        mockMvc.perform(get("/livros/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.titulo").value("Redes de Computadores"))
                .andExpect(jsonPath("$.autor").value("Carlos Mendes"))
                .andExpect(jsonPath("$.ano").value(2021));
    }

    @Test
    @DisplayName("PUT /livros/alterar/{id} deve atualizar o livro e retornar 200")
    void alterarLivro() throws Exception {
        String json = """
                {
                  "titulo": "Banco de Dados Essencial",
                  "autor": "Maria Souza",
                  "editora": "EduTech",
                  "ano": 2024,
                  "categoria": "Banco de Dados",
                  "status": "Emprestado"
                }
                """;
        mockMvc.perform(put("/livros/alterar/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Banco de Dados Essencial"))
                .andExpect(jsonPath("$.status").value("Emprestado"));

        // Confirma que a alteração foi gravada
        mockMvc.perform(get("/livros/1"))
                .andExpect(jsonPath("$.ano").value(2024));
    }

    @Test
    @DisplayName("PUT /livros/alterar/{id} inexistente deve retornar 404")
    void alterarLivroInexistente() throws Exception {
        mockMvc.perform(put("/livros/alterar/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"X","autor":"Y","editora":"Z","ano":2020,"categoria":"C","status":"Disponível"}
                                """))
                .andExpect(status().isNotFound());
    }


    @Test
    @DisplayName("GET /livros/{id} inexistente deve retornar 404")
    void livroInexistente() throws Exception {
        mockMvc.perform(get("/livros/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").exists());
    }


    @Test
    @DisplayName("GET /documentacao deve listar os endpoints")
    void documentacao() throws Exception {
        mockMvc.perform(get("/documentacao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endpoints", hasItems(
                        "/", "/livros", "/livros/cadastrar", "/livros/alterar/{id}", "/livros/{id}", "/documentacao")));
    }

    @Test
    @DisplayName("DELETE /livros/deletar/{id} deve remover o livro")
    void deletarLivro() throws Exception {
        mockMvc.perform(delete("/livros/deletar/1")).andExpect(status().isNoContent());
        mockMvc.perform(get("/livros/1")).andExpect(status().isNotFound());
    }
}
