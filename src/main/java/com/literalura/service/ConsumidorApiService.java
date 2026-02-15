package com.literalura.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.literalura.model.*;
import com.literalura.repository.AutorRepository;
import com.literalura.repository.LivroRepository;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Service
public class ConsumidorApiService {

    private static final String API_BASE_URL = "https://gutendex.com/books/";
    private final ObjectMapper objectMapper;
    private final LivroRepository livroRepository;
    private final AutorRepository autorRepository;

    public ConsumidorApiService(LivroRepository livroRepository, AutorRepository autorRepository) {
        this.objectMapper = new ObjectMapper();
        this.livroRepository = livroRepository;
        this.autorRepository = autorRepository;
    }

    public Livro buscarLivroPorTitulo(String titulo) {
        try {
            String tituloCodedificado = URLEncoder.encode(titulo, StandardCharsets.UTF_8);

            String url = API_BASE_URL + "?search=" + tituloCodedificado;

            HttpClient client = HttpClient.newBuilder()
                    .followRedirects(HttpClient.Redirect.ALWAYS)
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "LiterAlura/1.0")
                    .GET()
                    .build();

            System.out.println("🔍 Buscando em: " + url);

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("📊 Status Code: " + response.statusCode());

            if (response.statusCode() == 200) {
                ResultadoBusca resultadoBusca = objectMapper.readValue(response.body(), ResultadoBusca.class);

                if (resultadoBusca.getResults() != null && !resultadoBusca.getResults().isEmpty()) {
                    LivroDTO livroDTO = resultadoBusca.getResults().get(0);

                    System.out.println("✅ Livro encontrado: " + livroDTO.getTitulo());

                    return salvarLivroComAutor(livroDTO);
                } else {
                    System.out.println("❌ Nenhum livro encontrado para: " + titulo);
                    return null;
                }
            } else {
                System.out.println("❌ Erro na requisição HTTP");
                System.out.println("📊 Código de status: " + response.statusCode());
                System.out.println("📍 URL: " + url);
                return null;
            }
        } catch (Exception e) {
            System.out.println("❌ Erro ao buscar livro na API: " + e.getMessage());
            System.out.println("🔍 Tipo de erro: " + e.getClass().getSimpleName());
            e.printStackTrace();
            return null;
        }
    }

    private Livro salvarLivroComAutor(LivroDTO livroDTO) {
        try {
            AutorDTO autorDTO = livroDTO.getPrimeiroAutor();

            if (autorDTO == null || autorDTO.getNome() == null) {
                System.out.println("❌ Livro sem autor. Não será salvo.");
                return null;
            }

            Optional<Autor> autorExistente = autorRepository.findByNome(autorDTO.getNome());
            Autor autorParaSalvar;

            if (autorExistente.isPresent()) {
                System.out.println("✓ Autor já existe: " + autorDTO.getNome());
                autorParaSalvar = autorExistente.get();
            } else {
                autorParaSalvar = autorDTO.toEntidade();
                autorParaSalvar = autorRepository.save(autorParaSalvar);
                System.out.println("✓ Novo autor salvo: " + autorParaSalvar.getNome());
            }

            Optional<Livro> livroExistente = livroRepository.findByTitulo(livroDTO.getTitulo());

            if (livroExistente.isPresent()) {
                System.out.println("⚠️  Livro já existe no banco de dados: " + livroDTO.getTitulo());
                return livroExistente.get();
            }

            Livro novoLivro = new Livro();
            novoLivro.setTitulo(livroDTO.getTitulo());
            novoLivro.setAutor(autorParaSalvar);
            novoLivro.setIdiomaPrincipal(livroDTO.getPrimeiroIdioma());
            novoLivro.setNumeroDownloads(livroDTO.getNumeroDownloads());

            Livro livroSalvo = livroRepository.save(novoLivro);

            System.out.println("✅ Livro salvo com sucesso no banco de dados!");
            return livroSalvo;

        } catch (Exception e) {
            System.out.println("❌ Erro ao salvar livro no banco de dados: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public void exibirInformacoesLivro(Livro livro) {
        if (livro == null) {
            System.out.println("\n❌ Livro não encontrado.");
            return;
        }

        System.out.println("\n========== INFORMAÇÕES DO LIVRO ==========");
        System.out.println("Título: " + livro.getTitulo());

        if (livro.getAutor() != null) {
            System.out.println("Autor: " + livro.getAutor().getNome());
            System.out.println("  - Ano de Nascimento: " + livro.getAutor().getAnoNascimento());
            System.out.println("  - Ano de Falecimento: " +
                (livro.getAutor().getAnoFalecimento() != null ? livro.getAutor().getAnoFalecimento() : "Ainda vivo"));
        } else {
            System.out.println("Autor: Não disponível");
        }

        System.out.println("Idioma: " + livro.getIdiomaPrincipal());
        System.out.println("Número de Downloads: " + livro.getNumeroDownloads());
        System.out.println("==========================================\n");
    }
}

