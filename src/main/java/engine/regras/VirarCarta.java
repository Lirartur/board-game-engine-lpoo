// ia colocar "SoltaCartaTigrinho", mas achei mlr nn
package engine.regras;

import engine.excecoes.Excecoes.JogadaInvalida;
import engine.excecoes.Excecoes.PosicaoInvalida;
import engine.modelo.Jogador;
import engine.modelo.Peca;
import engine.modelo.Posicao;
import engine.modelo.Tabuleiro;

public class VirarCarta implements RegraDeMovimento {

    // primeira carta virada na jogada atual
    private Posicao primeiraCarta;
    // duas cartas viradas que nao formaram par
    private Posicao[] cartasErradas;

    @Override
    public boolean executar(Tabuleiro tabuleiro, Jogador jogador, Posicao posicao)
            throws PosicaoInvalida, JogadaInvalida {
        Peca carta = tabuleiro.obterPeca(posicao);
        if (carta == null) {
            throw new JogadaInvalida("nao ha carta nessa posicao.");
        }
        if (carta.estaVirada() && !ehCartaErrada(posicao)) {
            throw new JogadaInvalida("essa carta ja esta virada.");
        }

        desvirarCartasErradas(tabuleiro);
        carta.setVirada(true);

        if (primeiraCarta == null) {
            primeiraCarta = posicao;
            return true; // o jogador vira a segunda carta
        }

        Posicao anterior = primeiraCarta;
        primeiraCarta = null;
        Peca primeira = tabuleiro.obterPeca(anterior);
        if (primeira.getSimbolo().equals(carta.getSimbolo())) {
            jogador.adicionarPonto();
            return true; // acertou: joga de novo
        }
        cartasErradas = new Posicao[]{anterior, posicao};
        return false; // passa a vez se errar
    }

    // as cartas do erro aparecem abertas mas podem ser escolhidas de novo.
    private boolean ehCartaErrada(Posicao posicao) {
        return cartasErradas != null
                && (posicao.equals(cartasErradas[0]) || posicao.equals(cartasErradas[1]));
    }

    private void desvirarCartasErradas(Tabuleiro tabuleiro) throws PosicaoInvalida {
        if (cartasErradas == null) {
            return;
        }
        for (Posicao posicao : cartasErradas) {
            tabuleiro.obterPeca(posicao).setVirada(false);
        }
        cartasErradas = null;
    }
}