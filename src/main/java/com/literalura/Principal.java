package com.literalura;

import com.literalura.model.Livro;
import com.literalura.service.ConsumidorApiService;
import com.literalura.service.BancoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Component
public class Principal implements CommandLineRunner {

    private final ConsumidorApiService consumidorApiService;
    private final BancoService bancoService;
    private final Scanner scanner;

    public Principal(ConsumidorApiService consumidorApiService, BancoService bancoService) {
        this.consumidorApiService = consumidorApiService;
        this.bancoService = bancoService;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void run(String... args) throws Exception {
        boolean executando = true;

        while (executando) {
            exibirMenu();
            int opcao = obterOpcao();

            switch (opcao) {
                case 1:
                    buscarLivroNaAPI();
                    break;
                case 2:
                    listarTodosOsLivros();
                    break;
                case 3:
                    listarLivrosPorIdioma();
                    break;
                case 4:
                    listarTodosOsAutores();
                    break;
                case 5:
                    listarAutoresVivosEmAno();
                    break;
                case 6:
                    exibirEstatisticas();
                    break;
                case 0:
                    executando = false;
                    System.out.println("Encerrando a aplicação. Até logo!");
                    break;
                default:
                    System.out.println("Opção inválida. Por favor, tente novamente.\n");
            }
        }

        scanner.close();
    }

    private void exibirMenu() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║   BEM-VINDO AO CATÁLOGO LITERALURA   ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("1 - Buscar livro por título");
        System.out.println("2 - Listar livros cadastrados");
        System.out.println("3 - Listar livros por idioma");
        System.out.println("4 - Listar autores cadastrados");
        System.out.println("5 - Listar autores vivos em um ano");
        System.out.println("6 - Estatísticas de livros por idioma");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");
    }

    private int obterOpcao() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Entrada inválida. Por favor, digite um número.\n");
            return -1;
        }
    }

    private void buscarLivroNaAPI() {
        System.out.print("\nDigite o título do livro que deseja buscar: ");
        String titulo = scanner.nextLine().trim();

        if (titulo.isEmpty()) {
            System.out.println("Título não pode estar vazio.\n");
            return;
        }

        System.out.println("Buscando livro na API Gutendex...");
        Livro livro = consumidorApiService.buscarLivroPorTitulo(titulo);
        consumidorApiService.exibirInformacoesLivro(livro);
    }

    private void listarTodosOsLivros() {
        bancoService.listarTodosOsLivros();
    }

    private void listarLivrosPorIdioma() {
        System.out.print("\nDigite o idioma (ex: en, pt, es, fr): ");
        String idioma = scanner.nextLine().trim().toLowerCase();

        if (idioma.isEmpty()) {
            System.out.println("Idioma não pode estar vazio.\n");
            return;
        }

        bancoService.listarLivrosPorIdioma(idioma);
    }

    private void listarTodosOsAutores() {
        bancoService.listarTodosOsAutores();
    }

    private void listarAutoresVivosEmAno() {
        try {
            System.out.print("\nDigite o ano para verificar: ");
            String entrada = scanner.nextLine().trim();

            if (entrada.isEmpty()) {
                System.out.println("Ano não pode estar vazio.\n");
                return;
            }

            int ano = Integer.parseInt(entrada);

            if (ano < 0) {
                System.out.println("Ano deve ser um número positivo.\n");
                return;
            }

            bancoService.listarAutoresVivosEmAno(ano);

        } catch (NumberFormatException e) {
            System.out.println("Entrada inválida. Por favor, digite um ano válido.\n");
        }
    }

    private void exibirEstatisticas() {
        try {
            System.out.println("\n========== ESTATÍSTICAS DE LIVROS ==========");
            System.out.println("Digite os idiomas que deseja consultar (separe com vírgula)");
            System.out.println("Exemplo: en,pt,es");
            System.out.print("Idiomas: ");

            String entrada = scanner.nextLine().trim().toLowerCase();

            if (entrada.isEmpty()) {
                System.out.println("Nenhum idioma foi fornecido.\n");
                return;
            }

            // Processar entrada e converter para lista
            List<String> idiomas = new ArrayList<>();
            String[] partes = entrada.split(",");

            for (String idioma : partes) {
                String idiomaLimpo = idioma.trim();
                if (!idiomaLimpo.isEmpty()) {
                    idiomas.add(idiomaLimpo);
                }
            }

            if (idiomas.isEmpty()) {
                System.out.println("Nenhum idioma válido foi fornecido.\n");
                return;
            }

            // Chamar serviço com a lista de idiomas
            bancoService.exibirEstatisticasLivrosPorIdioma(idiomas);

        } catch (Exception e) {
            System.out.println("Erro ao processar estatísticas: " + e.getMessage() + "\n");
        }
    }
}

