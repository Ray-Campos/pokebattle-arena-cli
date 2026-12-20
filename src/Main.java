import api.ServicoPokeApi;
import console.JogoConsole;
import console.LeitorEntrada;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            ServicoPokeApi servicoApi = new ServicoPokeApi();
            LeitorEntrada leitor = new LeitorEntrada(scanner);
            JogoConsole jogo = new JogoConsole(servicoApi, leitor);
            jogo.iniciar();
        }
    }
}