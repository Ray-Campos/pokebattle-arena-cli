package modelo;

// Fotografia imutavel dos dados brutos retornados pela PokeAPI.
public class DadosPokemon {

    private final int id;
    private final String nome;
    private final String tipo;
    private final int hp;
    private final int ataque;
    private final int defesa;
    private final int velocidade;

    public DadosPokemon(int id, String nome, String tipo, int hp, int ataque, int defesa, int velocidade) {
        this.id = id;
        this.nome = nome;
        this.tipo = tipo;
        this.hp = hp;
        this.ataque = ataque;
        this.defesa = defesa;
        this.velocidade = velocidade;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getTipo() {
        return tipo;
    }

    public int getHp() {
        return hp;
    }

    public int getAtaque() {
        return ataque;
    }

    public int getDefesa() {
        return defesa;
    }

    public int getVelocidade() {
        return velocidade;
    }
}