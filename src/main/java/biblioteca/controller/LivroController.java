package biblioteca.controller;

import biblioteca.model.Livro;
import biblioteca.service.LivroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Endpoints de gerenciamento dos livros.
 */
@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroService service;

    public LivroController(LivroService service) {
        this.service = service;
    }

    /** GET /livros -> lista os livros cadastrados */
    @GetMapping
    public List<Livro> listar() {
        return service.listar();
    }

    /** GET /livros/{id} -> consulta um livro; 404 se não existir */
    @GetMapping("/{id}")
    public ResponseEntity<Object> buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id)
                .<ResponseEntity<Object>>map(ResponseEntity::ok)
                .orElseGet(() -> naoEncontrado(id));
    }

    /** POST /livros/cadastrar -> cadastra um livro; retorna 201 */
    @PostMapping("/cadastrar")
    public ResponseEntity<Livro> cadastrar(@Valid @RequestBody Livro livro) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrar(livro));
    }

    /** PUT /livros/alterar/{id} -> altera um livro; retorna 200 ou 404 */
    @PutMapping("/alterar/{id}")
    public ResponseEntity<Object> alterar(@PathVariable Long id, @Valid @RequestBody Livro livro) {
        return service.alterar(id, livro)
                .<ResponseEntity<Object>>map(ResponseEntity::ok)
                .orElseGet(() -> naoEncontrado(id));
    }

    /** DELETE /livros/deletar/{id} -> remove um livro; retorna 204 ou 404 (extra) */
    @DeleteMapping("/deletar/{id}")
    public ResponseEntity<Object> deletar(@PathVariable Long id) {
        return service.deletar(id)
                ? ResponseEntity.noContent().build()
                : naoEncontrado(id);
    }

    private ResponseEntity<Object> naoEncontrado(Long id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", "Livro com id " + id + " não encontrado"));
    }
}
