package com.literalura.service;

import com.literalura.model.Autor;
import com.literalura.model.Livro;
import com.literalura.repository.AutorRepository;
import com.literalura.repository.LivroRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BancoService {

    private final LivroRepository livroRepository;
    private final AutorRepository autorRepository;

    public BancoService(LivroRepository livroRepository, AutorRepository autorRepository) {
        this.livroRepository = livroRepository;
        this.autorRepository = autorRepository;
    }

    public void listarTodosOsLivros() {
        List<Livro> livros = livroRepository.findAllByOrderByTituloAsc();

        if (livros.isEmpty()) {
            System.out.println("\nNenhum livro cadastrado no banco de dados.");
            return;
        }

        System.out.println("\n========== LIVROS CADASTRADOS ==========");
        for (Livro livro : livros) {
            System.out.println("ID: " + livro.getId());
            System.out.println("Título: " + livro.getTitulo());
            System.out.println("Autor: " + livro.getAutor().getNome());
            System.out.println("Idioma: " + livro.getIdiomaPrincipal());
            System.out.println("Downloads: " + livro.getNumeroDownloads());
            System.out.println("-----------------------------------");
        }
        System.out.println("Total de livros: " + livros.size() + "\n");
    }

    public void listarLivrosPorIdioma(String idioma) {
        List<Livro> livros = livroRepository.findByIdiomaPrincipalOrderByTituloAsc(idioma);

        if (livros.isEmpty()) {
            System.out.println("\nNenhum livro encontrado com o idioma: " + idioma);
            return;
        }

        System.out.println("\n========== LIVROS EM " + idioma.toUpperCase() + " ==========");
        for (Livro livro : livros) {
            System.out.println("Título: " + livro.getTitulo());
            System.out.println("Autor: " + livro.getAutor().getNome());
            System.out.println("Downloads: " + livro.getNumeroDownloads());
            System.out.println("-----------------------------------");
        }
        System.out.println("Total de livros em " + idioma + ": " + livros.size() + "\n");
    }

    public void listarTodosOsAutores() {
        List<Autor> autores = autorRepository.findAllByOrderByNomeAsc();

        if (autores.isEmpty()) {
            System.out.println("\nNenhum autor cadastrado no banco de dados.");
            return;
        }

        System.out.println("\n========== AUTORES CADASTRADOS ==========");
        for (Autor autor : autores) {
            System.out.println("ID: " + autor.getId());
            System.out.println("Nome: " + autor.getNome());
            System.out.println("Nascimento: " + autor.getAnoNascimento());
            System.out.println("Falecimento: " + (autor.getAnoFalecimento() != null ? autor.getAnoFalecimento() : "Ainda vivo"));
            // Não acessar a lista de livros para evitar LazyInitializationException
            System.out.println("-----------------------------------");
        }
        System.out.println("Total de autores: " + autores.size() + "\n");
    }

    public void listarAutoresVivosEmAno(Integer ano) {
        try {
            List<Autor> autores = autorRepository.findAutoresVivosEmAno(ano);

            if (autores.isEmpty()) {
                System.out.println("\nNenhum autor estava vivo em " + ano + ".");
                return;
            }

            System.out.println("\n========== AUTORES VIVOS EM " + ano + " ==========");
            for (Autor autor : autores) {
                System.out.println("Nome: " + autor.getNome());
                System.out.println("Nascimento: " + autor.getAnoNascimento());
                System.out.println("Falecimento: " + (autor.getAnoFalecimento() != null ? autor.getAnoFalecimento() : "Ainda vivo"));
                System.out.println("-----------------------------------");
            }
            System.out.println("Total de autores vivos em " + ano + ": " + autores.size() + "\n");

        } catch (Exception e) {
            System.out.println("Erro ao listar autores vivos: " + e.getMessage());
        }
    }

    public void exibirEstatisticasLivrosPorIdioma(List<String> idiomas) {
        try {
            if (idiomas == null || idiomas.isEmpty()) {
                System.out.println("\nNenhum idioma foi fornecido.");
                return;
            }

            List<Livro> todosOsLivros = livroRepository.findAllByOrderByTituloAsc();

            if (todosOsLivros.isEmpty()) {
                System.out.println("\nNenhum livro cadastrado no banco de dados.");
                return;
            }

            // Contar livros por idioma usando Streams
            Map<String, Long> estatisticas = todosOsLivros.stream()
                    .filter(livro -> livro.getIdiomaPrincipal() != null)
                    .collect(Collectors.groupingBy(
                            Livro::getIdiomaPrincipal,
                            Collectors.counting()
                    ));

            System.out.println("\n========== ESTATÍSTICAS DE LIVROS POR IDIOMA ==========");

            boolean encontrouAlgum = false;
            for (String idioma : idiomas) {
                Long quantidade = estatisticas.getOrDefault(idioma, 0L);
                System.out.println("Quantidade de livros em " + idioma.toUpperCase() + ": " + quantidade);
                encontrouAlgum = true;
            }

            long totalLivros = todosOsLivros.stream()
                    .filter(livro -> livro.getIdiomaPrincipal() != null)
                    .count();

            System.out.println("======================================================");
            System.out.println("Total de livros com idioma definido: " + totalLivros + "\n");

            // Mostrar idiomas disponíveis se nenhum foi encontrado
            if (!encontrouAlgum) {
                System.out.println("Idiomas disponíveis no banco:");
                estatisticas.forEach((idioma, quantidade) ->
                        System.out.println("  - " + idioma + ": " + quantidade)
                );
                System.out.println();
            }

        } catch (Exception e) {
            System.out.println("Erro ao exibir estatísticas: " + e.getMessage());
        }
    }
}

