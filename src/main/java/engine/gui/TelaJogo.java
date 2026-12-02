package engine.gui;

import engine.excecoes.Excecoes.JogadaInvalida;
import engine.excecoes.Excecoes.PosicaoInvalida;
import engine.modelo.EstadoDoJogo;
import engine.modelo.Jogador;
import engine.modelo.Jogo;
import engine.modelo.Peca;
import engine.modelo.Posicao;
import engine.modelo.Resultado;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

public class TelaJogo extends JFrame {

    private static final Color FUNDO = new Color(18, 24, 43);
    private static final Color CARTA = new Color(50, 63, 98);
    private static final Color TEXTO = new Color(237, 241, 255);
    private static final Color DESTAQUE = new Color(117, 167, 255);

    private final Jogo jogo;
    private final Runnable reiniciar;
    private final JButton[][] botoes;
    private final JLabel turno = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel placar = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel mensagem = new JLabel("Encontre os pares de cartas", SwingConstants.CENTER);
    private boolean aguardandoVirada;
    private int cliquesNaTentativa;

    public TelaJogo(Jogo jogo, Runnable reiniciar) {
        super("Jogo da Memoria | " + jogo.getNome());
        this.jogo = jogo;
        this.reiniciar = reiniciar;
        this.botoes = new JButton[jogo.getTabuleiro().getLinhas()][jogo.getTabuleiro().getColunas()];
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(620, 580));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(18, 18));
        getContentPane().setBackground(FUNDO);
        add(criarCabecalho(), BorderLayout.NORTH);
        add(criarTabuleiro(), BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);
        atualizarTela();
    }

    private JPanel criarCabecalho() {
        JPanel painel = new JPanel(new GridLayout(3, 1, 4, 4));
        painel.setBackground(FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(22, 22, 0, 22));
        JLabel titulo = new JLabel("JOGO DA MEMORIA", SwingConstants.CENTER);
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        turno.setForeground(DESTAQUE);
        turno.setFont(new Font("SansSerif", Font.BOLD, 16));
        placar.setForeground(TEXTO);
        placar.setFont(new Font("SansSerif", Font.PLAIN, 14));
        painel.add(titulo);
        painel.add(turno);
        painel.add(placar);
        return painel;
    }

    private JPanel criarTabuleiro() {
        int linhas = jogo.getTabuleiro().getLinhas();
        int colunas = jogo.getTabuleiro().getColunas();
        JPanel grade = new JPanel(new GridLayout(linhas, colunas, 10, 10));
        grade.setBackground(FUNDO);
        grade.setBorder(BorderFactory.createEmptyBorder(4, 34, 4, 34));
        for (int linha = 0; linha < linhas; linha++) {
            for (int coluna = 0; coluna < colunas; coluna++) {
                final int l = linha, c = coluna;
                JButton carta = new JButton("?");
                carta.setFont(new Font("SansSerif", Font.BOLD, 26));
                carta.setForeground(TEXTO);
                carta.setBackground(CARTA);
                carta.setFocusPainted(false);
                carta.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(78, 97, 143), 1, true),
                        BorderFactory.createEmptyBorder(8, 8, 8, 8)));
                carta.addActionListener(evento -> virar(l, c));
                botoes[l][c] = carta;
                grade.add(carta);
            }
        }
        return grade;
    }

    private JPanel criarRodape() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBackground(FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(0, 22, 20, 22));
        mensagem.setForeground(new Color(176, 189, 221));
        JButton novoJogo = new JButton("Novo jogo");
        novoJogo.addActionListener(evento -> {
            dispose();
            reiniciar.run();
        });
        painel.add(mensagem, BorderLayout.CENTER);
        painel.add(novoJogo, BorderLayout.EAST);
        return painel;
    }

    private void virar(int linha, int coluna) {
        if (jogo.terminou() || aguardandoVirada) return;
        boolean eraSegundaCarta = cliquesNaTentativa == 1;
        try {
            Jogador jogadorDaJogada = jogo.getJogadorDaVez();
            int pontosAntes = jogadorDaJogada.getPontuacao();
            jogo.jogar(new Posicao(linha, coluna));
            if (eraSegundaCarta) {
                boolean encontrouPar = jogadorDaJogada.getPontuacao() > pontosAntes;
                cliquesNaTentativa = 0;
                if (jogo.terminou()) {
                    atualizarTela();
                    exibirResultado();
                    return;
                }
                aguardandoVirada = true;
                atualizarTela();
                mensagem.setText(encontrouPar ? "Par encontrado!" : "Memorize as cartas...");
                Timer timer = new Timer(1000, evento -> {
                    aguardandoVirada = false;
                    atualizarTela();
                });
                timer.setRepeats(false);
                timer.start();
            } else cliquesNaTentativa++;
            atualizarTela();
        } catch (PosicaoInvalida | JogadaInvalida erro) {
            if (eraSegundaCarta) cliquesNaTentativa = 1;
            else cliquesNaTentativa = 0;
            mensagem.setText(erro.getMessage());
            atualizarTela();
        }
    }


    private void atualizarTela() {
        for (int l = 0; l < botoes.length; l++) {
            for (int c = 0; c < botoes[l].length; c++) {
                Peca peca = jogo.getTabuleiro().pecaTaShow(new Posicao(l, c));
                JButton botao = botoes[l][c];
                boolean aberta = peca != null && peca.estaVirada();
                botao.setText(aberta ? peca.getSimbolo() : "?");
                botao.setBackground(aberta ? new Color(231, 238, 255) : CARTA);
                botao.setForeground(aberta ? new Color(29, 45, 79) : TEXTO);
                botao.setEnabled(!aberta && !jogo.terminou() && !aguardandoVirada);
            }
        }
        Jogador atual = jogo.getJogadorDaVez();
        turno.setText("Vez de " + atual.getNome());
        StringBuilder pontos = new StringBuilder("Placar: ");
        for (int i = 0; i < jogo.getJogadores().size(); i++) {
            if (i > 0) pontos.append("     ");
            Jogador jogador = jogo.getJogadores().get(i);
            pontos.append(jogador.getNome()).append("  ").append(jogador.getPontuacao()).append(" pares");
        }
        placar.setText(pontos.toString());
    }

    private void exibirResultado() {
        Resultado resultado = jogo.getResultado();
        String texto = resultado.estado() == EstadoDoJogo.VITORIA
                ? "Vencedor: " + resultado.vencedor().getNome() + "!"
                : "Empate!";
        mensagem.setText("Fim de jogo — " + texto);
        atualizarTela();
        JOptionPane.showMessageDialog(this, texto, "Partida encerrada", JOptionPane.INFORMATION_MESSAGE);
    }
}
