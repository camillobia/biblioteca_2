package biblioteca.service;

import biblioteca.model.Livro;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Regras de negócio e armazenamento em memória do acervo.
 */
@Service
public class LivroService {

    private final Map<Long, Livro> livros = new ConcurrentHashMap<>();
    private final AtomicLong sequencia = new AtomicLong();

    public LivroService() {
        // Acervo inicial (mesmos exemplos do enunciado)
        cadastrar(new Livro(null, "Introdução à Programação", "João Silva", "Tech Books", 2022, "Tecnologia", "Disponível"));
        cadastrar(new Livro(null, "Redes de Computadores", "Carlos Mendes", "Net Books", 2021, "Redes", "Disponível"));
    }

    public List<Livro> listar() {
        return new ArrayList<>(new TreeMap<>(livros).values());
    }

    public Optional<Livro> buscarPorId(Long id) {
        return Optional.ofNullable(livros.get(id));
    }

    public Livro cadastrar(Livro livro) {
        livro.setId(sequencia.incrementAndGet());
        livros.put(livro.getId(), livro);
        return livro;
    }

    public Optional<Livro> alterar(Long id, Livro dados) {
        if (!livros.containsKey(id)) {
            return Optional.empty();
        }
        dados.setId(id);
        livros.put(id, dados);
        return Optional.of(dados);
    }

    public boolean deletar(Long id) {
        return livros.remove(id) != null;
    }
}
