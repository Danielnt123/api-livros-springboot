package br.com.seunome.apilivros.repository;

import br.com.seunome.apilivros.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LivroRepository extends JpaRepository<Livro, Long> {

    boolean existsByTituloAndAutor(String titulo, String autor);
}
