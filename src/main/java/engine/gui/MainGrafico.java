package engine.gui;

import engine.configuracao.CarregadorDeJogo;
import engine.configuracao.ConfiguracaoDoJogo;
import engine.configuracao.FabricaDeRegras;
import engine.modelo.Jogador;
import engine.modelo.Jogo;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class MainGrafico {

    private MainGrafico() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> iniciar(args));
    }

    private static void iniciar(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            Path arquivo = args.length > 0 ? Path.of(args[0]) : Path.of("jogos", "JogoDaMemoria.json");
            CarregadorDeJogo carregador = new CarregadorDeJogo(new FabricaDeRegras());
            ConfiguracaoDoJogo configuracao = carregador.ler(arquivo);
            List<Jogador> jogadores = criarJogadores(configuracao.getJogadores().getQuantidade(),
                    configuracao.getJogadores().getSimbolosSugeridos());
            if (jogadores == null) return;
            Jogo jogo = carregador.montar(configuracao, jogadores);
            if (configuracao.getNome().toLowerCase().contains("mem")) {
                new TelaJogo(jogo, () -> iniciar(args)).setVisible(true);
            } else {
                new TelaTabuleiro(jogo, () -> iniciar(args)).setVisible(true);
            }
        } catch (Exception erro) {
            JOptionPane.showMessageDialog(null, erro.getMessage(), "Erro ao iniciar o jogo",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static List<Jogador> criarJogadores(int quantidade, List<String> sugeridos) {
        List<Jogador> jogadores = new ArrayList<>();
        for (int i = 0; i < quantidade; i++) {
            String sugestao = i < sugeridos.size() ? sugeridos.get(i) : "";
            String nome = JOptionPane.showInputDialog(null, "Nome do jogador " + (i + 1) + ":",
                    "Configurar partida", JOptionPane.QUESTION_MESSAGE);
            if (nome == null) return null;
            nome = nome.isBlank() ? "Jogador " + (i + 1) : nome.trim();
            String simbolo = JOptionPane.showInputDialog(null,
                    "Simbolo de " + nome + " (Enter usa " + sugestao + "):",
                    "Configurar partida", JOptionPane.QUESTION_MESSAGE);
            if (simbolo == null) return null;
            simbolo = simbolo.isBlank() ? sugestao : simbolo.trim();
            String simboloFinal = simbolo;
            if (simboloFinal.isEmpty() || jogadores.stream().anyMatch(j -> j.getSimbolo().equals(simboloFinal))) {
                JOptionPane.showMessageDialog(null,
                        "Simbolos devem ser unicos e nao podem ficar vazios. Tente iniciar novamente.",
                        "Simbolo invalido", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            jogadores.add(new Jogador(nome, simboloFinal));
        }
        return jogadores;
    }
}
