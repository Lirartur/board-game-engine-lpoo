package engine.regras;

import engine.modelo.Jogador;
import engine.modelo.Peca;
import engine.modelo.Posicao;
import engine.modelo.Resultado;
import engine.modelo.Tabuleiro;

import java.util.List;

public class VitoriaPorMaisPares implements CondicaoDeVitoria {

    @Override
    public Resultado verificar(Tabuleiro tabuleiro, List<Jogador> jogadores, Jogador ultimoJogador) {
        if (temCartaEscondida(tabuleiro)) {
            return Resultado.emAndamento();
        }
        int maior = jogadores.stream().mapToInt(Jogador::getPontuacao).max().orElse(0);
        List<Jogador> lideres = jogadores.stream()
                .filter(jogador -> jogador.getPontuacao() == maior)
                .toList();
        return lideres.size() == 1 ? Resultado.vitoria(lideres.get(0)) : Resultado.empate();
    }

    private boolean temCartaEscondida(Tabuleiro tabuleiro) {
        for (int l = 0; l < tabuleiro.getLinhas(); l++) {
            for (int c = 0; c < tabuleiro.getColunas(); c++) {
                Peca peca = tabuleiro.pecaEmOuNulo(new Posicao(l, c));
                if (peca != null && !peca.estaVirada()) {
                    return true;
                }
            }
        }
        return false;
    }
}