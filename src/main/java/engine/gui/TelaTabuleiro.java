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
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class TelaTabuleiro extends JFrame {

    private static final Color FUNDO = new Color(18, 24, 43);
    private static final Color PAINEL = new Color(37, 52, 87);
    private static final Color TEXTO = new Color(237, 241, 255);
    private static final Color DESTAQUE = new Color(117, 167, 255);
    private static final Color[] CORES_JOGADORES = {new Color(255, 105, 97), new Color(255, 211, 75)};

    private final Jogo jogo;
    private final Runnable reiniciar;
    private final JButton[][] casas;
    private final JLabel turno = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel mensagem = new JLabel(" ", SwingConstants.CENTER);
    private final boolean connect4;

    public TelaTabuleiro(Jogo jogo, Runnable reiniciar) {
        super(jogo.getNome());
        this.jogo = jogo;
        this.reiniciar = reiniciar;
        this.connect4 = jogo.usaNumeroDaColuna();
        this.casas = new JButton[jogo.getTabuleiro().getLinhas()][jogo.getTabuleiro().getColunas()];
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(connect4 ? new Dimension(760, 680) : new Dimension(500, 570));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(14, 14));
        getContentPane().setBackground(FUNDO);
        add(criarCabecalho(), BorderLayout.NORTH);
        add(criarTabuleiro(), BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);
        atualizarTela();
    }

    private JPanel criarCabecalho() {
        JPanel painel = new JPanel(new GridLayout(2, 1, 4, 4));
        painel.setBackground(FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(22, 22, 0, 22));
        JLabel titulo = new JLabel(jogo.getNome().toUpperCase(), SwingConstants.CENTER);
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        turno.setForeground(DESTAQUE);
        turno.setFont(new Font("SansSerif", Font.BOLD, 16));
        painel.add(titulo);
        painel.add(turno);
        return painel;
    }

    private JPanel criarTabuleiro() {
        int linhas = casas.length, colunas = casas[0].length;
        JPanel grade = new JPanel(new GridLayout(linhas, colunas, connect4 ? 9 : 12, connect4 ? 9 : 12));
        grade.setBackground(connect4 ? new Color(28, 91, 177) : FUNDO);
        grade.setBorder(BorderFactory.createEmptyBorder(14, 26, 14, 26));
        for (int l = 0; l < linhas; l++) {
            for (int c = 0; c < colunas; c++) {
                final int linha = l, coluna = c;
                JButton casa = new JButton("");
                casa.setFont(new Font("SansSerif", Font.BOLD, connect4 ? 26 : 54));
                casa.setFocusPainted(false);
                casa.setOpaque(true);
                casa.setBorderPainted(!connect4);
                casa.setBorder(connect4
                        ? BorderFactory.createLineBorder(new Color(28, 91, 177), 5)
                        : BorderFactory.createLineBorder(new Color(78, 97, 143), 2, true));
                casa.addActionListener(e -> jogar(linha, coluna));
                casas[l][c] = casa;
                grade.add(casa);
            }
        }
        return grade;
    }

    private JPanel criarRodape() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBackground(FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(0, 22, 20, 22));
        mensagem.setForeground(new Color(176, 189, 221));
        mensagem.setText(connect4 ? "Clique em uma coluna para soltar sua peça." : "Clique em uma casa para jogar.");
        JButton novoJogo = new JButton("Novo jogo");
        novoJogo.addActionListener(e -> { dispose(); reiniciar.run(); });
        painel.add(mensagem, BorderLayout.CENTER);
        painel.add(novoJogo, BorderLayout.EAST);
        return painel;
    }

    private void jogar(int linha, int coluna) {
        if (jogo.terminou()) return;
        try {
            jogo.jogar(new Posicao(connect4 ? 0 : linha, coluna));
            atualizarTela();
            if (jogo.terminou()) exibirResultado();
        } catch (PosicaoInvalida | JogadaInvalida erro) {
            mensagem.setText(erro.getMessage());
        }
    }

    private void atualizarTela() {
        List<Jogador> jogadores = jogo.getJogadores();
        for (int l = 0; l < casas.length; l++) {
            for (int c = 0; c < casas[l].length; c++) {
                Peca peca = jogo.getTabuleiro().pecaTaShow(new Posicao(l, c));
                JButton casa = casas[l][c];
                casa.setText(peca == null ? "" : peca.getSimbolo());
                casa.setBackground(peca == null
                        ? (connect4 ? new Color(241, 245, 255) : PAINEL)
                        : corDoJogador(jogadores, peca.getSimbolo()));
                casa.setForeground(peca == null ? TEXTO : new Color(32, 40, 59));
                casa.setEnabled(!jogo.terminou() && (!connect4 || colunaDisponivel(c))
                        && (connect4 || peca == null));
            }
        }
        turno.setText(jogo.terminou() ? "Partida encerrada" : "Vez de " + jogo.getJogadorDaVez().getNome());
    }

    private boolean colunaDisponivel(int coluna) {
        return jogo.getTabuleiro().pecaTaShow(new Posicao(0, coluna)) == null;
    }

    private Color corDoJogador(List<Jogador> jogadores, String simbolo) {
        for (int i = 0; i < jogadores.size(); i++) {
            if (jogadores.get(i).getSimbolo().equals(simbolo)) return CORES_JOGADORES[i % CORES_JOGADORES.length];
        }
        return DESTAQUE;
    }

    private void exibirResultado() {
        Resultado resultado = jogo.getResultado();
        String texto = resultado.estado() == EstadoDoJogo.VITORIA
                ? "Vencedor: " + resultado.vencedor().getNome() + "!" : "Empate!";
        mensagem.setText("Fim de jogo — " + texto);
        JOptionPane.showMessageDialog(this, texto, "Partida encerrada", JOptionPane.INFORMATION_MESSAGE);
    }
}
