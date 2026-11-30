package br.com.seunome.apilivros.config;

import br.com.seunome.apilivros.model.Livro;
import br.com.seunome.apilivros.repository.LivroRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DadosIniciais implements CommandLineRunner {

    private final LivroRepository repository;

    public DadosIniciais(LivroRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        List<Livro> iniciais = List.of(
                new Livro("Harry Potter e a Pedra Filosofal", "J. K. Rowling", 1997, "Fantasia"),
                new Livro("O Hobbit", "J. R. R. Tolkien", 1937, "Fantasia"),
                new Livro("Dom Casmurro", "Machado de Assis", 1899, "Romance"));

        for (Livro livro : iniciais) {
            // só insere se ainda não existir: reiniciar a aplicação não duplica os livros
            if (!repository.existsByTituloAndAutor(livro.getTitulo(), livro.getAutor())) {
                repository.save(livro);
            }
        }
    }
}
