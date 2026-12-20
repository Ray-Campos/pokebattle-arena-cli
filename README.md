# PokeBattle Arena (CLI)

Exemplo simples de batalha Pokémon por turnos no terminal em Java puro, para demonstrar Programação Orientada a Objetos (POO) e consumo de API externa ([PokeAPI](https://pokeapi.co/)) sem bibliotecas externas, pois dependecies é um saco.

## Requisitos

* **Java 11 ou superior** 
* Conexão com a internet para buscar os dados dos Pokémons

## Como compilar e executar

Apenas use Intelij IDEA ou Eclipse, ou compile manualmente pelo terminal tal qual um primata. 

A partir da pasta raiz do projeto (onde fica a pasta `src/`):

```bash
javac -d out src/Main.java src/api/*.java src/modelo/*.java src/jogo/*.java src/console/*.java
java -cp out Main
```

## Vai usar o código como referência para seu trabalho?

O arquivo `repomix-output.xml` contém a todo o código combinado e formatado do projeto, no formato ideal para uso em LLMs.
Apenas faça o upload do arquivo na sua LLM e seja feliz, não precisa copiar e colar o código inteiro no prompt.

## Organização dos pacotes

| Pacote / Arquivo | Responsabilidade                                                                                                                            |
| :--- |:--------------------------------------------------------------------------------------------------------------------------------------------|
| `src/Main.java` | É a main, ponto.                                                                                                                            |
| `src/api/ServicoPokeApi.java` | Faz a requisição HTTP na PokeAPI e extrai os campos básicos do JSON utilizando `indexOf`/`substring`, se passar um vento isso aqui quebra   |
| `src/modelo/DadosPokemon.java` | Guarda os dados brutos retornados pela API (sem alterar durante a batalha), poderia ser um record mas isso poderia complicar mais o código. |
| `src/modelo/Pokemon.java` | Representa o Pokémon em combate, controlando `hpAtual`, dano e desmaio                                                                      |
| `src/modelo/Treinador.java` | Gerencia a equipe do jogador, o Pokémon ativo e as trocas válidas                                                                           |
| `src/jogo/EstadoJogo.java` | Enum com os estados do programa (`MENU`, `SELECAO`, `BATALHA`, `SAIR`)                                                                      |
| `src/jogo/GerenciadorBatalha.java` | Controla turnos, cálculo de dano, desmaio automático e vitória                                                                              |
| `src/console/LeitorEntrada.java` | Lê e valida entradas do teclado (texto vazio, opções de menu e nomes)                                                                       |
| `src/console/JogoConsole.java` | Exibe menus, barra de HP e conduz o loop principal no terminal                                                                              |

## Observações sobre nomes na PokeAPI

* Nomes com espaço são convertidos automaticamente para hífen (ex.: `mr mime` vira `mr-mime`).
* Alguns Pokémons com múltiplas formas exigem o sufixo da forma na API (ex.: `giratina-altered` em vez de `giratina`, `deoxys-normal` em vez de `deoxys`), evite usar algum deles já que é uma merda ler JSON com java (php clears).
* Os tipos exibidos (`electric`, `fire`, `water`, etc.) vêm diretamente do inglês, conforme retornados pela API, se você quer ser dev aprenda inglês logo.

## Sugestões de melhorias para o trabalho

* Criar um modo contra o computador (IA simples).
* Adicionar diferentes dificuldades de batalha (fácil, médio, difícil) com base em equipes de Pokémon pré selecionadas, já que o vencedor é definido por stat checking de ataque vs defesa.
* Criar uma classe `Golpe` para que cada Pokémon tenha até 4 movimentos diferentes, já que a API possui essa informações.
* Adicionar tabela de vantagem e desvantagem entre tipos.
* Permitir equipes de 3 ou mais Pokémons, e deixar o jogador escolher quem entra após um desmaio.
* Salvar o histórico da batalha em arquivo `.txt`.
* Substituir apenas o pacote `console/` por uma interface gráfica em Swing ou JavaFX usando os sprites da PokeAPI.
* Adicionar efeitos de status (paralisia, sono, queimadura, etc.) e itens (poção, antidoto, etc.).