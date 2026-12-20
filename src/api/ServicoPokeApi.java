package api;

import modelo.DadosPokemon;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ServicoPokeApi {

    private static final String URL_BASE = "https://pokeapi.co/api/v2/pokemon/";
    private final HttpClient cliente = HttpClient.newHttpClient();

    // Retorna null em caso de nome inexistente, erro de rede ou resposta inesperada.
    public DadosPokemon buscarPokemon(String nome) {
        if (nome == null) {
            return null;
        }
        String nomeLimpo = nome.trim().toLowerCase().replace(" ", "-");
        if (nomeLimpo.isEmpty()) {
            return null;
        }

        try {
            HttpRequest requisicao = HttpRequest.newBuilder()
                    .uri(URI.create(URL_BASE + nomeLimpo))
                    .GET()
                    .build();

            HttpResponse<String> resposta = cliente.send(requisicao, HttpResponse.BodyHandlers.ofString());

            if (resposta.statusCode() != 200) {
                return null;
            }

            String json = resposta.body();

            return new DadosPokemon(
                    extrairId(json),
                    nomeLimpo,
                    extrairTipo(json),
                    extrairAtributo(json, "hp"),
                    extrairAtributo(json, "attack"),
                    extrairAtributo(json, "defense"),
                    extrairAtributo(json, "speed")
            );
        } catch (Exception e) {
            return null;
        }
    }

    private int extrairId(String json) {
        String chave = "\"id\":";
        int pos = json.indexOf(chave);
        if (pos == -1) {
            return -1;
        }
        int inicio = pos + chave.length();
        int fim = json.indexOf(',', inicio);
        return Integer.parseInt(json.substring(inicio, fim).trim());
    }

    // O JSON compacto da PokeAPI traz "base_stat" antes de "stat":{"name":...}.
    private int extrairAtributo(String json, String nomeAtributo) {
        int posStats = json.indexOf("\"stats\":[");
        int posNome = json.indexOf("\"name\":\"" + nomeAtributo + "\"", posStats);
        if (posStats == -1 || posNome == -1) {
            return 0;
        }
        String chave = "\"base_stat\":";
        int inicio = json.lastIndexOf(chave, posNome) + chave.length();
        int fim = json.indexOf(',', inicio);
        return Integer.parseInt(json.substring(inicio, fim).trim());
    }

    private String extrairTipo(String json) {
        int posTypes = json.indexOf("\"types\":[");
        int posSlotUm = json.indexOf("\"slot\":1", posTypes);
        if (posTypes == -1 || posSlotUm == -1) {
            return "desconhecido";
        }
        String chave = "\"name\":\"";
        int inicio = json.indexOf(chave, posSlotUm) + chave.length();
        int fim = json.indexOf('"', inicio);
        return json.substring(inicio, fim);
    }
}