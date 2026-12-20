package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Treinador {

    private final String nome;
    private final List<Pokemon> equipe;
    private int indiceAtivo = 0;

    public Treinador(String nome, List<Pokemon> equipe) {
        this.nome = nome;
        this.equipe = new ArrayList<>(equipe);
    }

    public String getNome() {
        return nome;
    }

    public List<Pokemon> getEquipe() {
        return Collections.unmodifiableList(equipe);
    }

    public int getIndiceAtivo() {
        return indiceAtivo;
    }

    public Pokemon getPokemonAtivo() {
        return equipe.get(indiceAtivo);
    }

    public boolean trocarPara(int indice) {
        if (indice < 0 || indice >= equipe.size() || indice == indiceAtivo) {
            return false;
        }
        if (equipe.get(indice).estaDesmaiado()) {
            return false;
        }
        indiceAtivo = indice;
        return true;
    }

    public boolean temPokemonVivo() {
        return buscarProximoVivo() != -1;
    }

    public int buscarProximoVivo() {
        for (int i = 0; i < equipe.size(); i++) {
            if (!equipe.get(i).estaDesmaiado()) {
                return i;
            }
        }
        return -1;
    }
}