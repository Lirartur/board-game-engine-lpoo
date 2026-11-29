package engine.regras;

import engine.excecoes.Excecoes.ConfiguracaoInvalida;
import engine.excecoes.Excecoes.JogadaInvalida;
import engine.excecoes.Excecoes.PosicaoInvalida;
import engine.modelo.Peca;
import engine.modelo.Posicao;
import engine.modelo.Tabuleiro;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ParesEmbaralhados implements PreparacaoDoTabuleiro {

    private static final String SIMBOLOS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    public ParesEmbaralhados(int linhas, int colunas) throws ConfiguracaoInvalida {
        if ((linhas * colunas) % 2 != 0) {
            throw new ConfiguracaoInvalida("esse jogo precisa de um tamanho par");
        }
    }

    @Override
    public void preparar(Tabuleiro tabuleiro) throws PosicaoInvalida, JogadaInvalida {
        int pares = tabuleiro.getLinhas() * tabuleiro.getColunas() / 2;
        List<String> cartas = new ArrayList<>();
        for (int par = 0; par < pares; par++) {
            String simbolo = String.valueOf(SIMBOLOS.charAt(par % SIMBOLOS.length()));
            cartas.add(simbolo);
            cartas.add(simbolo);
        }
        Collections.shuffle(cartas);

        int indice = 0;
        for (int l = 0; l < tabuleiro.getLinhas(); l++) {
            for (int c = 0; c < tabuleiro.getColunas(); c++) {
                tabuleiro.colocarPeca(new Posicao(l, c), new Peca(cartas.get(indice), false));
                indice++;
            }
        }
    }
}