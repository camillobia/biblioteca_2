package biblioteca.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Página inicial, documentação e status da aplicação.
 */
@RestController
public class HomeController {

    /** GET / -> mensagem de boas-vindas */
    @GetMapping("/")
    public Map<String, String> inicio() {
        return Map.of("mensagem", "Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions");
    }

    /** GET /documentacao -> endpoints disponíveis */
    @GetMapping("/documentacao")
    public Map<String, Object> documentacao() {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("endpoints", List.of(
                "/",
                "/livros",
                "/livros/cadastrar",
                "/livros/alterar/{id}",
                "/livros/{id}",
                "/documentacao"));
        resposta.put("detalhes", List.of(
                Map.of("metodo", "GET", "rota", "/", "descricao", "Mensagem de boas-vindas"),
                Map.of("metodo", "GET", "rota", "/livros", "descricao", "Lista os livros cadastrados"),
                Map.of("metodo", "POST", "rota", "/livros/cadastrar", "descricao", "Cadastra um livro (201)"),
                Map.of("metodo", "PUT", "rota", "/livros/alterar/{id}", "descricao", "Altera um livro (200 ou 404)"),
                Map.of("metodo", "GET", "rota", "/livros/{id}", "descricao", "Consulta um livro pelo id (200 ou 404)"),
                Map.of("metodo", "DELETE", "rota", "/livros/deletar/{id}", "descricao", "Remove um livro (204 ou 404)"),
                Map.of("metodo", "GET", "rota", "/status", "descricao", "Status da aplicação"),
                Map.of("metodo", "GET", "rota", "/documentacao", "descricao", "Esta documentação")));
        return resposta;
    }

    /** GET /status -> verifica se a aplicação está online */
    @GetMapping("/status")
    public Map<String, String> status() {
        Map<String, String> resposta = new LinkedHashMap<>();
        resposta.put("status", "online");
        resposta.put("mensagem", "API da Biblioteca em execução");
        return resposta;
    }
}
