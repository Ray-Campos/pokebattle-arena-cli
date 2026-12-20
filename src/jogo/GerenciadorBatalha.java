package jogo;

import modelo.Pokemon;
import modelo.Treinador;

public class GerenciadorBatalha {

    private final Treinador jogador1;
    private final Treinador jogador2;
    private Treinador jogadorAtual;
    private Treinador vencedor;
    private String ultimaMensagem;

    public GerenciadorBatalha(Treinador jogador1, Treinador jogador2) {
        this.jogador1 = jogador1;
        this.jogador2 = jogador2;

        // O Pokemon inicial mais rapido comeca; em caso de empate, Jogador 1 inicia.
        if (jogador2.getPokemonAtivo().getVelocidade() > jogador1.getPokemonAtivo().getVelocidade()) {
            this.jogadorAtual = jogador2;
        } else {
            this.jogadorAtual = jogador1;
        }
        this.ultimaMensagem = jogadorAtual.getNome() + " comeca atacando!";
    }

    public void executarAtaque() {
        if (terminou()) {
            return;
        }

        Treinador oponente = getOponente();
        Pokemon atacante = jogadorAtual.getPokemonAtivo();
        Pokemon defensor = oponente.getPokemonAtivo();

        int dano = Math.max(5, atacante.getAtaque() - defensor.getDefesa() / 2);
        defensor.receberDano(dano);

        String mensagem = atacante.getNome()
                + " causou " + dano + " de dano em "
                + defensor.getNome() + ".";

        if (defensor.estaDesmaiado()) {
            mensagem += " " + defensor.getNome() + " desmaiou!";
            if (!oponente.temPokemonVivo()) {
                vencedor = jogadorAtual;
                mensagem += " " + vencedor.getNome() + " venceu!";
                ultimaMensagem = mensagem;
                return;
            }
            // Com equipes de 2, o Pokemon restante entra automaticamente.
            oponente.trocarPara(oponente.buscarProximoVivo());
            mensagem += " " + oponente.getNome()
                    + " enviou " + oponente.getPokemonAtivo().getNome() + "!";
        }

        ultimaMensagem = mensagem;
        passarTurno();
    }

    public boolean executarTroca(int indiceEquipe) {
        if (terminou()) {
            return false;
        }
        if (!jogadorAtual.trocarPara(indiceEquipe)) {
            return false;
        }

        ultimaMensagem = jogadorAtual.getNome()
                + " trocou para " + jogadorAtual.getPokemonAtivo().getNome() + "!";
        passarTurno();
        return true;
    }

    public Treinador getJogador1() {
        return jogador1;
    }

    public Treinador getJogador2() {
        return jogador2;
    }

    public Treinador getJogadorAtual() {
        return jogadorAtual;
    }

    public Treinador getOponente() {
        return (jogadorAtual == jogador1) ? jogador2 : jogador1;
    }

    public Treinador getVencedor() {
        return vencedor;
    }

    public boolean terminou() {
        return vencedor != null;
    }

    public String getUltimaMensagem() {
        return ultimaMensagem;
    }

    private void passarTurno() {
        jogadorAtual = getOponente();
    }
}