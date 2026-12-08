# Diagrama de classes

Visão resumida das partes principais da engine configurável e das interfaces dos jogos.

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
    class TelaTabuleiro {
      -Jogo jogo
      -jogar(linha, coluna)
      -atualizarTela()
      -exibirResultado()
    }
    class CarregadorDeJogo {
      +ler(arquivo) ConfiguracaoDoJogo
      +montar(configuracao, jogadores) Jogo
    }
    class ConfiguracaoDoJogo {
      -nome
      -tabuleiro
      -jogadores
      -regras
    }
    class FabricaDeRegras {
      +criarPreparacao(nome, linhas, colunas)
      +criarMovimento(nome)
      +criarVitoria(config, linhas, colunas)
    }
    class Jogo {
      -Tabuleiro tabuleiro
      -List~Jogador~ jogadores
      -RegraDeMovimento movimento
      -CondicaoDeVitoria vitoria
      +jogar(posicao)
      +terminou() boolean
    }
    class Tabuleiro {
      -Peca[][] grade
      +obterPeca(posicao) Peca
      +colocarPeca(posicao, peca)
      +estaCheio() boolean
    }
    class Jogador {
      -nome
      -simbolo
      -pontuacao
      +adicionarPonto()
    }
    class Peca {
      -simbolo
      -virada
    }
    class Posicao {
      <<record>>
      +linha
      +coluna
    }
    class Resultado {
      <<record>>
      +estado
      +vencedor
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
    class TabuleiroVazio
    class ParesEmbaralhados
    class RegraDeMovimento {
      <<interface>>
      +executar(tabuleiro, jogador, posicao) boolean
    }
    class PosicionamentoLivre
    class QuedaPorColuna
    class VirarCarta
    class CondicaoDeVitoria {
      <<interface>>
      +verificar(tabuleiro, jogadores, ultimoJogador) Resultado
