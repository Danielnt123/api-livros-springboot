package br.com.seunome.apilivros.dto;

import br.com.seunome.apilivros.model.Livro;
import java.util.List;

public record ListaLivrosResponse(int quantidade, List<Livro> livros) {
}
