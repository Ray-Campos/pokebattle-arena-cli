package console;

import api.ServicoPokeApi;
import jogo.EstadoJogo;
import jogo.GerenciadorBatalha;
import modelo.DadosPokemon;
import modelo.Pokemon;
import modelo.Treinador;

import java.util.ArrayList;
import java.util.List;

public class JogoConsole {

    private static final int TAMANHO_EQUIPE = 2;
    private static final int LARGURA_BARRA_HP = 16;

    private final ServicoPokeApi servicoApi;
    private final LeitorEntrada leitor;
    private EstadoJogo estado = EstadoJogo.MENU;
    private GerenciadorBatalha batalha;

    public JogoConsole(ServicoPokeApi servicoApi, LeitorEntrada leitor) {
        this.servicoApi = servicoApi;
        this.leitor = leitor;
    }

    public void iniciar() {
        while (estado != EstadoJogo.SAIR) {
            switch (estado) {
                case MENU:
                    executarMenu();
                    break;
                case SELECAO:
                    executarSelecao();
                    break;
                case BATALHA:
                    executarBatalha();
                    break;
                case SAIR:
                    break;
            }
        }
        System.out.println("Ate mais!");
    }

    private void executarMenu() {
        System.out.println();
        System.out.println("=== PokeBattle Arena (CLI) ===");
        System.out.println("1) Iniciar Batalha");
        System.out.println("2) Sair");

        String opcao = leitor.lerOpcao("Escolha uma opcao: ", "1", "2");
        if (opcao.equals("1")) {
            estado = EstadoJogo.SELECAO;
        } else {
            estado = EstadoJogo.SAIR;
        }
    }

    private void executarSelecao() {
        System.out.println();
        System.out.println("=== Selecao de Equipes (" + TAMANHO_EQUIPE + " Pokemons por jogador) ===");
        System.out.println("Digite o nome de um Pokemon (ex: pikachu) ou 'voltar' para o menu.");

        List<Pokemon> equipe1 = montarEquipe("Jogador 1");
        if (equipe1 == null) {
            estado = EstadoJogo.MENU;
            return;
        }

        List<Pokemon> equipe2 = montarEquipe("Jogador 2");
        if (equipe2 == null) {
            estado = EstadoJogo.MENU;
            return;
        }

        Treinador jogador1 = new Treinador("Jogador 1", equipe1);
        Treinador jogador2 = new Treinador("Jogador 2", equipe2);

        System.out.println();
        exibirResumoEquipe(jogador1);
        exibirResumoEquipe(jogador2);

        batalha = new GerenciadorBatalha(jogador1, jogador2);
        estado = EstadoJogo.BATALHA;
    }

    private List<Pokemon> montarEquipe(String nomeTreinador) {
        List<Pokemon> equipe = new ArrayList<>();
        System.out.println();
        System.out.println("--- " + nomeTreinador + " ---");

        for (int i = 1; i <= TAMANHO_EQUIPE; i++) {
            Pokemon pokemon = buscarPokemonComNovaTentativa(nomeTreinador + " - Pokemon " + i + ": ");
            if (pokemon == null) {
                return null;
            }
            equipe.add(pokemon);
        }
        return equipe;
    }

    private Pokemon buscarPokemonComNovaTentativa(String mensagem) {
        while (true) {
            String nome = leitor.lerNomePokemon(mensagem);
            if (nome.equals("voltar")) {
                return null;
            }

            System.out.println("Buscando '" + nome + "' na PokeAPI...");
            DadosPokemon dados = servicoApi.buscarPokemon(nome);

            if (dados == null) {
                System.out.println("Nao foi possivel encontrar esse Pokemon. Verifique o nome ou sua internet.");
                continue;
            }

            Pokemon pokemon = new Pokemon(dados);
            System.out.println("Carregado: #" + pokemon.getId() + " " + pokemon.getNome()
                    + " [" + pokemon.getTipo() + "] (HP " + pokemon.getHpMaximo()
                    + ", ATQ " + pokemon.getAtaque()
                    + ", DEF " + pokemon.getDefesa()
                    + ", VEL " + pokemon.getVelocidade() + ")");
            return pokemon;
        }
    }

    private void executarBatalha() {
        if (batalha == null) {
            estado = EstadoJogo.MENU;
            return;
        }

        while (!batalha.terminou()) {
            exibirStatusBatalha();
            System.out.println(">> " + batalha.getUltimaMensagem());

            Treinador atual = batalha.getJogadorAtual();
            int indiceReserva = buscarIndiceReserva(atual);
            String textoTroca = montarTextoTroca(atual, indiceReserva);

            System.out.println();
            System.out.println("Turno de " + atual.getNome() + " (" + atual.getPokemonAtivo().getNome() + ")");
            System.out.println("1) Atacar");
            System.out.println("2) " + textoTroca);
            System.out.println("3) Trocar Equipes");
            System.out.println("4) Menu Principal");

            String opcao = leitor.lerOpcao("Acao: ", "1", "2", "3", "4");
            switch (opcao) {
                case "1":
                    batalha.executarAtaque();
                    break;
                case "2":
                    if (indiceReserva == -1 || !batalha.executarTroca(indiceReserva)) {
                        System.out.println("Nao e possivel trocar agora: nenhum Pokemon vivo na reserva.");
                    }
                    break;
                case "3":
                    estado = EstadoJogo.SELECAO;
                    return;
                case "4":
                    estado = EstadoJogo.MENU;
                    return;
            }
        }

        exibirStatusBatalha();
        System.out.println(">> " + batalha.getUltimaMensagem());
        System.out.println();
        System.out.println("=== Fim de Batalha - Vencedor: " + batalha.getVencedor().getNome() + " ===");
        System.out.println("1) Trocar Equipes");
        System.out.println("2) Menu Principal");
        System.out.println("3) Sair");

        String posOpcao = leitor.lerOpcao("Escolha uma opcao: ", "1", "2", "3");
        switch (posOpcao) {
            case "1":
                estado = EstadoJogo.SELECAO;
                break;
            case "2":
                estado = EstadoJogo.MENU;
                break;
            default:
                estado = EstadoJogo.SAIR;
                break;
        }
    }

    private void exibirStatusBatalha() {
        System.out.println();
        System.out.println("--------------------------------");
        exibirStatusTreinador(batalha.getJogador2());
        exibirStatusTreinador(batalha.getJogador1());
        System.out.println("--------------------------------");
    }

    private void exibirStatusTreinador(Treinador treinador) {
        Pokemon ativo = treinador.getPokemonAtivo();
        String marcadorTurno = (!batalha.terminou() && batalha.getJogadorAtual() == treinador)
                ? " *"
                : "";
        int vivos = contarVivos(treinador.getEquipe());

        System.out.println(treinador.getNome() + marcadorTurno
                + " (Vivos: " + vivos + "/" + treinador.getEquipe().size() + ")");
        System.out.println("  " + ativo.getNome() + " [" + ativo.getTipo() + "] "
                + montarBarraHp(ativo) + " "
                + ativo.getHpAtual() + "/" + ativo.getHpMaximo() + " HP");
    }

    private void exibirResumoEquipe(Treinador treinador) {
        System.out.print("Equipe " + treinador.getNome() + ": ");
        List<Pokemon> equipe = treinador.getEquipe();
        for (int i = 0; i < equipe.size(); i++) {
            Pokemon p = equipe.get(i);
            System.out.print(p.getNome() + " [" + p.getTipo() + "]");
            if (i < equipe.size() - 1) {
                System.out.print(" | ");
            }
        }
        System.out.println();
    }

    private String montarBarraHp(Pokemon pokemon) {
        int preenchido = (int) Math.round(pokemon.getProporcaoHp() * LARGURA_BARRA_HP);
        if (pokemon.getHpAtual() > 0 && preenchido == 0) {
            preenchido = 1;
        }
        return "[" + "#".repeat(preenchido) + "-".repeat(LARGURA_BARRA_HP - preenchido) + "]";
    }

    private String montarTextoTroca(Treinador treinador, int indiceReserva) {
        if (indiceReserva == -1) {
            return "Trocar (Indisponivel)";
        }
        Pokemon reserva = treinador.getEquipe().get(indiceReserva);
        if (reserva.estaDesmaiado()) {
            return "Trocar para " + reserva.getNome() + " (Desmaiado)";
        }
        return "Trocar para " + reserva.getNome();
    }

    private int buscarIndiceReserva(Treinador treinador) {
        List<Pokemon> equipe = treinador.getEquipe();
        for (int i = 0; i < equipe.size(); i++) {
            if (i != treinador.getIndiceAtivo()) {
                return i;
            }
        }
        return -1;
    }

    private int contarVivos(List<Pokemon> equipe) {
        int vivos = 0;
        for (Pokemon pokemon : equipe) {
            if (!pokemon.estaDesmaiado()) {
                vivos++;
            }
        }
        return vivos;
    }
}