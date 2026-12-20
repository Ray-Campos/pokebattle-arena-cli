package console;

import java.util.Scanner;

// Concentra leitura e validacao de entradas do terminal para manter JogoConsole limpo.
public class LeitorEntrada {

    private final Scanner scanner;

    public LeitorEntrada(Scanner scanner) {
        this.scanner = scanner;
    }

    public String lerTextoNaoVazio(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("Entrada vazia. Tente novamente.");
        }
    }

    // Ler opcoes como String evita NumberFormatException e bugs de quebra de linha do nextInt().
    public String lerOpcao(String mensagem, String... opcoesValidas) {
        while (true) {
            System.out.print(mensagem);
            String opcao = scanner.nextLine().trim();

            for (String valida : opcoesValidas) {
                if (opcao.equals(valida)) {
                    return opcao;
                }
            }
            System.out.println("Opcao invalida. Digite: " + String.join(", ", opcoesValidas));
        }
    }

    public String lerNomePokemon(String mensagem) {
        while (true) {
            String entrada = lerTextoNaoVazio(mensagem);
            if (entrada.equalsIgnoreCase("voltar")) {
                return "voltar";
            }

            String nomeFormatado = entrada.toLowerCase().replace(" ", "-");
            if (nomeEhValido(nomeFormatado)) {
                return nomeFormatado;
            }
            System.out.println("Use apenas letras, numeros, espacos ou hifen.");
        }
    }

    private boolean nomeEhValido(String nome) {
        for (int i = 0; i < nome.length(); i++) {
            char c = nome.charAt(i);
            boolean letra = (c >= 'a' && c <= 'z');
            boolean numero = (c >= '0' && c <= '9');
            if (!letra && !numero && c != '-') {
                return false;
            }
        }
        return true;
    }
}