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

## Como o game loop funciona

Diferente de um jogo em tempo real (que roda um `while` a 60 FPS), uma batalha por turnos no terminal não precisa dessa complexidade: ela funciona como uma "máquina" de estados dentro de um loop principal que fica parado esperando o jogador digitar alguma coisa.

O fluxo geral entre os estados (`MENU`, `SELECAO`, `BATALHA`, `SAIR`) segue este caminho:

```text
MENU ──► SELECAO ──► BATALHA ──┬──► SELECAO (nova partida / trocar times)
  │                             ├──► MENU (voltar ao início)
  └─────────────────────────────┴──► SAIR (encerra o loop principal)
```

### Passo a passo de cada fase

1. **Menu (`MENU`)**
   Mostra as opções iniciais e só decide se o estado muda para `SELECAO` ou `SAIR`.

2. **Seleção de equipes (`SELECAO`)**
   Pede os 2 Pokémons de cada jogador. Para cada nome digitado:
    * Busca os dados (aqui via PokeAPI, mas a lógica é idêntica se você usar uma lista fixa ou arquivo local).
    * Se não encontrar ou der erro, avisa e pede de novo.
    * Cria o Pokémon de combate com o HP atual igual ao máximo.

   Com as duas equipes prontas, compara a **velocidade** do primeiro Pokémon de cada lado para definir quem começa atacando (empate fica com o Jogador 1) e muda o estado para `BATALHA`.

3. **Batalha (`BATALHA`)**
   É um loop interno que roda **enquanto nenhum jogador tiver vencido**. Em cada volta (um turno):
    1. Exibe o estado atual da arena (quem está em campo, barra de HP e o que aconteceu no último turno).
    2. Lê a escolha do jogador da vez (**atacar**, **trocar**, voltar para seleção ou menu).
    3. Aplica a regra da ação:
        * **Atacar:** calcula o dano (`ataque do atacante - metade da defesa do defensor`, com mínimo de `5`) e desconta do HP do defensor (sem deixar ficar negativo).
            * Se o HP do defensor chegou a `0` (**desmaiou**):
                * Se o time dele **não tem mais ninguém vivo** → define o jogador atual como vencedor e encerra o loop da batalha.
                * Se ainda **tem outro vivo** → coloca o reserva em campo automaticamente (como são só 2 por time, não precisa nem perguntar quem entra).
        * **Trocar:** muda o Pokémon ativo para o reserva, desde que ele não esteja desmaiado.
    4. Se a batalha não terminou, **passa o turno** para o outro jogador e volta ao passo 1.

4. **Fim de partida**
   Mostra o vencedor e deixa escolher entre montar novos times (`SELECAO`), voltar ao `MENU` ou encerrar (`SAIR`).

> **Por que fazer assim?** O loop principal só controla *em que tela o jogo está*, e cada turno é apenas *ler ação → atualizar estado → verificar se acabou → passar a vez*. Se você seguir essa ideia separando as regras do jogo da parte que imprime no terminal, fica muito fácil trocar a fonte dos dados (API vs. lista fixa) ou mudar a interface depois sem reescrever a batalha (e você ainda ganha uns pontinhos).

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