# Board Game Engine

Engine de jogos de tabuleiro em Java, configurada por arquivos JSON.
O código da engine **não conhece nenhum jogo pelo nome**: o tabuleiro, o número de jogadores e as regras vêm do arquivo de configuração. Com isso, o mesmo código roda **Jogo da Velha**, **Connect 4** e **Jogo da Memória**.

## Jogos incluídos

| Jogo | Arquivo | Tabuleiro | Movimento | Vitória |
|---|---|---|---|---|
| Jogo da Velha | `jogos/JogoDaVelha.json` | 3x3 | `POSICIONAMENTO_LIVRE` | `ALINHAMENTO` (3) |
| Connect 4 | `jogos/Connect4.json` | 6x7 | `QUEDA_POR_COLUNA` | `ALINHAMENTO` (4) |
| Jogo da Memória | `jogos/JogoDaMemoria.json` | 4x4 | `VIRAR_CARTA` | `MAIS_PARES` |

## Requisitos

- JDK 17 ou superior
- Maven 3

## Como executar

Na **raiz do projeto** (a pasta `jogos/` é lida a partir dela):

```bash
# Interface gráfica (abre a Memória por padrão)
mvn -q compile exec:java

# Interface gráfica com um jogo específico
mvn -q compile exec:java -Dexec.args="jogos/Connect4.json"
mvn -q compile exec:java -Dexec.args="jogos/JogoDaVelha.json"

# Terminal, com menu para escolher o jogo
mvn -q compile exec:java -Dexec.mainClass=engine.Main

# Terminal, direto em um jogo
mvn -q compile exec:java -Dexec.mainClass=engine.Main -Dexec.args="jogos/JogoDaMemoria.json"
```

No Windows, os arquivos `Iniciar *.bat` abrem cada jogo; ajuste `MAVEN_HOME` dentro deles para a sua pasta do Maven.

No terminal, cada jogada é **um número só**:
- Velha e Memória: o número da casa mostrado no tabuleiro.
- Connect 4: o número da coluna.

Cada jogador escolhe o próprio nome e o próprio símbolo (qualquer caractere do teclado).

## Formato do arquivo de configuração

```json
{
  "nome": "Connect4",
  "tabuleiro": { "linhas": 6, "colunas": 7 },
  "jogadores": { "quantidade": 2, "simbolosSugeridos": ["X", "O"] },
  "regras": {
    "preparacao": "TABULEIRO_VAZIO",
    "movimento": "QUEDA_POR_COLUNA",
    "vitoria": { "tipo": "ALINHAMENTO", "quantidade": 4 }
  }
}
```

| Campo | Descrição |
|---|---|
| `nome` | Nome do jogo (obrigatório). |
| `tabuleiro.linhas`, `tabuleiro.colunas` | Tamanho do tabuleiro (1 a 100). |
| `jogadores.quantidade` | Número de jogadores (2 a 20). |
| `jogadores.simbolosSugeridos` | Símbolos oferecidos como padrão; o jogador pode trocá-los. |
| `regras.preparacao` | Como o tabuleiro começa (opcional; padrão `TABULEIRO_VAZIO`). |
| `regras.movimento` | Como uma jogada é executada. |
| `regras.vitoria.tipo` | Como o jogo termina. |
| `regras.vitoria.quantidade` | Usado por `ALINHAMENTO`: quantas peças seguidas (mínimo 2, cabendo no tabuleiro). |

### Regras disponíveis

| Tipo | Nome | O que faz |
|---|---|---|
| Preparação | `TABULEIRO_VAZIO` | Começa sem peças. |
| Preparação | `PARES_EMBARALHADOS` | Distribui pares de cartas embaralhadas (exige número par de cartas). |
| Movimento | `POSICIONAMENTO_LIVRE` | O jogador coloca a peça na casa escolhida. |
| Movimento | `QUEDA_POR_COLUNA` | O jogador escolhe a coluna e a peça cai até a primeira casa livre. |
| Movimento | `VIRAR_CARTA` | Vira uma carta; duas cartas iguais formam um par e o jogador joga de novo. |
| Vitória | `ALINHAMENTO` | Vence quem alinha N peças (linha, coluna ou diagonal); tabuleiro cheio é empate. |
| Vitória | `MAIS_PARES` | Quando todas as cartas estão abertas, vence quem tem mais pares. |

## Tratamento de erros

Arquivos de configuração inválidos mostram uma mensagem clara, **sem stack trace**. Exemplos em `jogos/invalidos/`:

| Arquivo | Problema |
|---|---|
| `RegraInexistente.json` | Nome de regra que não existe (a mensagem lista as disponíveis). |
| `TabuleiroNegativo.json` | Linhas ou colunas menores ou iguais a zero. |
| `AlinhamentoImpossivel.json` | Alinhamento maior que o tabuleiro. |

Jogadas inválidas (casa ocupada, coluna cheia, carta já virada, posição fora do tabuleiro) são recusadas com uma mensagem, e o jogador tenta de novo.

## Arquitetura

```
src/main/java/engine/
├── Main.java            # ponto de entrada do terminal
├── excecoes/            # PosicaoInvalida, JogadaInvalida, ConfiguracaoInvalida
├── modelo/              # Tabuleiro, Peca, Jogador, Posicao, Resultado, EstadoDoJogo, Jogo
├── regras/              # interfaces de regra e suas implementações
├── configuracao/        # leitura do JSON e montagem do jogo
├── terminal/            # interface de terminal
└── gui/                 # interface gráfica (Swing)
```

- `Jogo` junta um `Tabuleiro`, os `Jogador`es e duas regras, e só conversa com **interfaces**:
  - `RegraDeMovimento` (como jogar),
  - `CondicaoDeVitoria` (como termina),
  - `PreparacaoDoTabuleiro` (como começa).
- `FabricaDeRegras` transforma o nome da regra no JSON na classe correspondente.
- `CarregadorDeJogo` lê o JSON com Gson, valida e monta o `Jogo`.
- As interfaces (terminal e gráfica) usam o mesmo `Jogo`, sem alterar a engine.

Diagrama de classes: [`diagrama-classes.md`](diagrama-classes.md).

## Como criar um jogo ou uma regra nova

1. **Só configuração:** copie um arquivo de `jogos/`, mude tamanho, jogadores ou a quantidade do alinhamento. Nenhum código muda.
2. **Regra nova:**
   - crie uma classe em `engine/regras` que implemente `RegraDeMovimento`, `CondicaoDeVitoria` ou `PreparacaoDoTabuleiro`;
   - registre o nome dela no construtor de `FabricaDeRegras`;
   - use o nome no JSON.

## Limitações

- Cada jogada usa uma única posição; jogos em que se move uma peça de uma casa para outra (como Damas) exigiriam evoluir `RegraDeMovimento`.
- O tabuleiro é limitado a 100x100 e a 20 jogadores, para evitar configurações que esgotem a memória.
