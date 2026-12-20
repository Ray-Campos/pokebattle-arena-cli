package modelo;

// Representa um Pokemon em batalha, com HP mutavel separado de DadosPokemon.
public class Pokemon {

    private final int id;
    private final String nome;
    private final String tipo;
    private final int hpMaximo;
    private int hpAtual;
    private final int ataque;
    private final int defesa;
    private final int velocidade;

    public Pokemon(DadosPokemon dados) {
        this.id = dados.getId();
        this.nome = capitalizar(dados.getNome());
        this.tipo = dados.getTipo();
        this.hpMaximo = Math.max(1, dados.getHp());
        this.hpAtual = this.hpMaximo;
        this.ataque = dados.getAtaque();
        this.defesa = dados.getDefesa();
        this.velocidade = dados.getVelocidade();
    }

    public void receberDano(int dano) {
        if (dano <= 0) {
            return;
        }
        hpAtual = hpAtual - dano;
        if (hpAtual < 0) {
            hpAtual = 0;
        }
    }

    public boolean estaDesmaiado() {
        return hpAtual <= 0;
    }

    public double getProporcaoHp() {
        return (double) hpAtual / hpMaximo;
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

    public int getHpMaximo() {
        return hpMaximo;
    }

    public int getHpAtual() {
        return hpAtual;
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

    private String capitalizar(String texto) {
        if (texto == null || texto.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}