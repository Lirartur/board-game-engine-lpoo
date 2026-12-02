# Diagrama de classes — Jogo da Memória

O diagrama mostra as classes que participam da partida de memória: inicialização e tela gráfica, carregamento do JSON, modelo do jogo e regras concretas usadas por `jogos/JogoDaMemoria.json`.

```mermaid
classDiagram
    direction LR

    class MainGrafico {
      +main(args)
      -iniciar(args)
      -criarJogadores(quantidade, simbolos)
    }
    class TelaJogo {
      -Jogo jogo
      -virar(linha, coluna)
      -atualizarTela()
      -exibirResultado()
    }
    class CarregadorDeJogo {
      +ler(arquivo) ConfiguracaoDoJogo
      +montar(configuracao, jogadores) Jogo
    }
    class ConfiguracaoDoJogo {
      -String nome
      -ConfigTabuleiro tabuleiro
      -ConfigJogadores jogadores
      -ConfigRegras regras
    }
    class FabricaDeRegras {
      +criarPreparacao(nome, linhas, colunas)
      +criarMovimento(nome)
      +criarVitoria(config, linhas, colunas)
    }

    class Jogo {
      -String nome
      -Tabuleiro tabuleiro
      -List~Jogador~ jogadores
      -RegraDeMovimento regraDeMovimento
      -CondicaoDeVitoria condicaoDeVitoria
      +jogar(posicao)
      +getJogadorDaVez() Jogador
      +getResultado() Resultado
      +terminou() boolean
    }
    class Tabuleiro {
      -int linhas
      -int colunas
      -Peca[][] grade
      +obterPeca(posicao) Peca
      +colocarPeca(posicao, peca)
    }
    class Peca {
      -String simbolo
      -boolean virada
      +estaVirada() boolean
      +setVirada(virada)
    }
    class Posicao {
      <<record>>
      +int linha
      +int coluna
    }
    class Jogador {
      -String nome
      -String simbolo
      -int pontuacao
      +adicionarPonto()
    }
    class Resultado {
      <<record>>
      +EstadoDoJogo estado
      +Jogador vencedor
    }
    class EstadoDoJogo {
      <<enumeration>>
      EM_ANDAMENTO
      VITORIA
      EMPATE
    }

    class PreparacaoDoTabuleiro {
      <<interface>>
      +preparar(tabuleiro)
    }
    class ParesEmbaralhados {
      +preparar(tabuleiro)
    }
    class RegraDeMovimento {
      <<interface>>
      +executar(tabuleiro, jogador, posicao) boolean
    }
    class VirarCarta {
      -Posicao primeiraCarta
      -Posicao[] cartasErradas
      +executar(tabuleiro, jogador, posicao) boolean
    }
    class CondicaoDeVitoria {
      <<interface>>
      +verificar(tabuleiro, jogadores, ultimoJogador) Resultado
    }
    class VitoriaPorMaisPares {
      +verificar(tabuleiro, jogadores, ultimoJogador) Resultado
    }
    class Excecoes {
      <<container>>
    }

    MainGrafico ..> CarregadorDeJogo : inicializa
    MainGrafico ..> ConfiguracaoDoJogo : lê configuração
    MainGrafico ..> Jogador : cadastra jogadores
    MainGrafico ..> TelaJogo : abre
    CarregadorDeJogo ..> FabricaDeRegras : cria regras
    CarregadorDeJogo ..> ConfiguracaoDoJogo : lê JSON
    CarregadorDeJogo ..> Jogo : monta partida
    TelaJogo --> Jogo : apresenta e recebe jogadas
    TelaJogo ..> Posicao : cria ao clicar

    Jogo *-- Tabuleiro : contém
    Jogo o-- "2..*" Jogador : partida
    Jogo --> RegraDeMovimento : usa
    Jogo --> CondicaoDeVitoria : verifica fim
    Jogo --> Resultado : mantém
    Tabuleiro *-- "0..*" Peca : casas
    Tabuleiro ..> Posicao : localiza casas
    Peca ..> Posicao : posição consultada pelo tabuleiro
    Resultado --> EstadoDoJogo
    Resultado o-- Jogador : vencedor pode ser nulo

    PreparacaoDoTabuleiro <|.. ParesEmbaralhados
    RegraDeMovimento <|.. VirarCarta
    CondicaoDeVitoria <|.. VitoriaPorMaisPares
    ParesEmbaralhados ..> Tabuleiro : distribui pares
    VirarCarta ..> Tabuleiro : vira cartas
    VirarCarta ..> Jogador : pontua par
    VirarCarta ..> Posicao : controla seleção
    VitoriaPorMaisPares ..> Tabuleiro : verifica cartas restantes
    VitoriaPorMaisPares ..> Jogador : compara pontuação
    Jogo ..> Excecoes : pode lançar jogada/posição inválida
```

## Relação com o JSON

Em `jogos/JogoDaMemoria.json`, os valores `PARES_EMBARALHADOS`, `VIRAR_CARTA` e `MAIS_PARES` selecionam, respectivamente, as implementações `ParesEmbaralhados`, `VirarCarta` e `VitoriaPorMaisPares`. As interfaces mostram os contratos gerais das regras; as classes concretas aplicam as regras específicas da memória.
