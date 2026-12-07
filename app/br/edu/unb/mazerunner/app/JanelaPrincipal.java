package br.edu.unb.mazerunner.app;

import br.edu.unb.mazerunner.edicao.EdicaoMapa;
import br.edu.unb.mazerunner.modelo.Labirinto;
import br.edu.unb.mazerunner.modelo.Posicao;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.EnumMap;
import java.util.function.Supplier;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Janela do Maze Runner. Nesta etapa: grade e ferramentas do editor.
 * A rota, a DFS e a navegação entram nas próximas etapas, ligadas ao Navegador.
 * Usar apenas na thread de eventos do Swing.
 */
public final class JanelaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;
    static final int LINHAS_PADRAO = 13;
    static final int COLUNAS_PADRAO = 21;

    enum Ferramenta {
        PAREDE("Parede"), APAGAR("Apagar"), INICIO("Início"), DESTINO("Destino");
        final String rotulo;
        Ferramenta(String rotulo) { this.rotulo = rotulo; }
    }

    /** Mapa em edição. A grade só recebe cópias para desenhar. */
    private transient Labirinto mapa = new Labirinto(LINHAS_PADRAO, COLUNAS_PADRAO);
    private final PainelLabirinto grade = new PainelLabirinto();
    private final JLabel mensagem = new JLabel(" ");
    private final JLabel resumo = new JLabel(" ");
    private final EnumMap<Ferramenta, JToggleButton> botoesFerramenta = new EnumMap<>(Ferramenta.class);
    private Ferramenta ferramenta = Ferramenta.PAREDE;

    public JanelaPrincipal() {
        super("Maze Runner | Grupo 26 - EDA2 2026.2");
        JPanel conteudo = new JPanel(new BorderLayout(16, 12));
        conteudo.setBackground(Tema.FUNDO);
        conteudo.setBorder(new EmptyBorder(18, 20, 12, 20));
        grade.definirEditor(this::editar);
        conteudo.add(cabecalho(), BorderLayout.NORTH);
        conteudo.add(grade, BorderLayout.CENTER);
        JScrollPane lateral = new JScrollPane(controles(), ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        lateral.setBorder(null);
        lateral.getViewport().setBackground(Tema.FUNDO);
        lateral.setPreferredSize(new Dimension(320, 560));
        lateral.getVerticalScrollBar().setUnitIncrement(18);
        conteudo.add(lateral, BorderLayout.EAST);
        mensagem.setFont(Tema.fonte(Font.PLAIN, 12));
        conteudo.add(mensagem, BorderLayout.SOUTH);
        setContentPane(conteudo);
        atalhos(conteudo);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1160, 800);
        setMinimumSize(new Dimension(960, 680));
        setLocationRelativeTo(null);
        avisar("Escolha uma ferramenta e clique ou arraste na grade.");
        atualizar();
    }

    // ------------------------------------------------------------------ layout

    private JPanel cabecalho() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        JLabel titulo = new JLabel("Maze Runner");
        titulo.setFont(Tema.fonte(Font.BOLD, 28));
        titulo.setForeground(Tema.AZUL_ESCURO);
        JLabel sub = new JLabel("Monte o labirinto: paredes, início e destino.");
        sub.setForeground(Tema.TEXTO_SUAVE);
        textos.add(titulo);
        textos.add(sub);
        p.add(textos, BorderLayout.WEST);
        JLabel selo = new JLabel("GRUPO 26  |  EDA2 2026.2");
        selo.setForeground(Tema.VERDE_AGUA);
        selo.setFont(Tema.fonte(Font.BOLD, 11));
        p.add(selo, BorderLayout.EAST);
        return p;
    }

    private JPanel controles() {
        JPanel p = new PainelLateral();
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 0, 10));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        secao(p, "FERRAMENTAS");
        ButtonGroup grupo = new ButtonGroup();
        JPanel ferramentas = new JPanel(new GridLayout(2, 2, 6, 6));
        ferramentas.setOpaque(false);
        int atalho = 1;
        for (Ferramenta f : Ferramenta.values()) {
            JToggleButton b = new JToggleButton(f.rotulo, f == ferramenta);
            b.setToolTipText("Tecla " + atalho++);
            b.addActionListener(e -> escolherFerramenta(f));
            botoesFerramenta.put(f, b);
            grupo.add(b);
            ferramentas.add(b);
        }
        p.add(linha(ferramentas));
        p.add(linha(texto("Clique ou arraste para desenhar paredes. Botão direito apaga. "
                + "Teclas 1 a 4 trocam a ferramenta. Início e destino não podem virar parede.")));

        secao(p, "GRADE");
        JButton dimensoes = new JButton("Dimensões…");
        dimensoes.addActionListener(e -> dialogoDimensoes());
        JButton vazia = new JButton("Nova grade vazia");
        vazia.addActionListener(e -> trocarMapa(() -> new Labirinto(mapa.linhas(), mapa.colunas()),
                "Grade vazia com as mesmas dimensões."));
        p.add(linha(dupla(dimensoes, vazia)));
        JButton semParedes = new JButton("Limpar paredes");
        semParedes.setToolTipText("Remove as paredes e mantém início e destino.");
        semParedes.addActionListener(e -> trocarMapa(() -> EdicaoMapa.semParedes(mapa), "Paredes removidas; marcadores mantidos."));
        p.add(linha(semParedes));
        resumo.setFont(Tema.fonte(Font.PLAIN, 12));
        resumo.setForeground(Tema.AZUL_ESCURO);
        p.add(linha(resumo));

        secao(p, "PRÓXIMAS ETAPAS");
        p.add(linha(texto("Rota com BFS/DFS, navegação do personagem, flood fill e arquivos.")));
        p.add(Box.createVerticalGlue());
        return p;
    }

    private void secao(JPanel p, String titulo) {
        p.add(Box.createVerticalStrut(p.getComponentCount() == 0 ? 0 : 14));
        JLabel rotulo = new JLabel(titulo);
        rotulo.setFont(Tema.fonte(Font.BOLD, 11));
        rotulo.setForeground(Tema.VERDE_AGUA);
        p.add(linha(rotulo));
    }

    private static JLabel texto(String conteudo) {
        JLabel rotulo = new JLabel("<html><body style='width:235px'>" + conteudo + "</body></html>");
        rotulo.setFont(Tema.fonte(Font.PLAIN, 11));
        rotulo.setForeground(Tema.TEXTO_SUAVE);
        return rotulo;
    }

    private static JPanel dupla(JComponent a, JComponent b) {
        JPanel p = new JPanel(new GridLayout(1, 2, 6, 0));
        p.setOpaque(false);
        p.add(a);
        p.add(b);
        return p;
    }

    /** Linha do painel lateral; a altura acompanha o conteúdo. */
    private static JPanel linha(JComponent componente) {
        JPanel p = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;
            @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, getPreferredSize().height); }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(3, 0, 3, 0));
        p.add(componente);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    private void atalhos(JComponent raiz) {
        InputMap teclas = raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap acoes = raiz.getActionMap();
        Ferramenta[] todas = Ferramenta.values();
        for (int i = 0; i < todas.length; i++) {
            Ferramenta f = todas[i];
            teclas.put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, 0), "ferramenta" + i);
            acoes.put("ferramenta" + i, new AbstractAction() {
                private static final long serialVersionUID = 1L;
                @Override public void actionPerformed(ActionEvent e) { escolherFerramenta(f); }
            });
        }
    }

    // ------------------------------------------------------------------ ações

    private void escolherFerramenta(Ferramenta f) {
        ferramenta = f;
        botoesFerramenta.get(f).setSelected(true); // sincroniza quando a escolha vem do teclado
        avisar("Ferramenta: " + f.rotulo + ". Clique" + (f == Ferramenta.PAREDE || f == Ferramenta.APAGAR ? " ou arraste" : "")
                + " na grade.");
    }

    private void editar(Posicao celula, boolean botaoDireito, boolean arrastando) {
        Ferramenta f = botaoDireito ? Ferramenta.APAGAR : ferramenta;
        if (arrastando && f != Ferramenta.PAREDE && f != Ferramenta.APAGAR) return;
        // Ao arrastar paredes, início e destino são apenas pulados, sem mensagem de erro.
        if (arrastando && f == Ferramenta.PAREDE && (celula.equals(mapa.inicio()) || celula.equals(mapa.destino()))) return;
        try {
            // O Labirinto valida: não bloqueia marcadores nem põe marcador em parede.
            switch (f) {
                case PAREDE -> mapa.definirParede(celula, true);
                case APAGAR -> mapa.definirParede(celula, false);
                case INICIO -> mapa.definirInicio(celula);
                case DESTINO -> mapa.definirDestino(celula);
            }
            avisar(switch (f) {
                case INICIO -> "Início em (" + celula.linha() + ", " + celula.coluna() + ").";
                case DESTINO -> "Destino em (" + celula.linha() + ", " + celula.coluna() + ").";
                default -> "Mapa editado.";
            });
        } catch (IllegalArgumentException e) {
            erro(e.getMessage());
        }
        atualizar();
    }

    private void dialogoDimensoes() {
        JSpinner linhas = new JSpinner(new SpinnerNumberModel(mapa.linhas(), 1, Labirinto.MAX_DIMENSAO, 1));
        JSpinner colunas = new JSpinner(new SpinnerNumberModel(mapa.colunas(), 1, Labirinto.MAX_DIMENSAO, 1));
        JRadioButton manter = new JRadioButton("Manter paredes e marcadores", true);
        JRadioButton vazia = new JRadioButton("Começar com a grade vazia");
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(manter);
        grupo.add(vazia);
        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 6));
        campos.add(new JLabel("Linhas (1–" + Labirinto.MAX_DIMENSAO + "):"));
        campos.add(linhas);
        campos.add(new JLabel("Colunas (1–" + Labirinto.MAX_DIMENSAO + "):"));
        campos.add(colunas);
        JPanel opcoes = new JPanel(new GridLayout(0, 1));
        opcoes.add(manter);
        opcoes.add(vazia);
        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.add(campos, BorderLayout.NORTH);
        painel.add(opcoes, BorderLayout.CENTER);
        painel.add(new JLabel("<html><small>Ao reduzir, o que sair da grade é cortado e os marcadores vêm para a borda."
                + "</small></html>"), BorderLayout.SOUTH);
        if (JOptionPane.showConfirmDialog(this, painel, "Dimensões do labirinto", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        int l = (Integer) linhas.getValue(), c = (Integer) colunas.getValue();
        Labirinto atual = mapa;
        trocarMapa(() -> manter.isSelected() ? EdicaoMapa.redimensionar(atual, l, c) : new Labirinto(l, c),
                "Grade " + l + " × " + c + " pronta.");
    }

    /** Monta o mapa novo por completo antes de substituir o atual; em erro, nada muda. */
    private void trocarMapa(Supplier<Labirinto> fabrica, String sucesso) {
        try {
            mapa = fabrica.get();
            avisar(sucesso);
        } catch (IllegalArgumentException e) {
            erro(e.getMessage());
        }
        atualizar();
    }

    private void avisar(String texto) { mensagem.setText(texto); mensagem.setForeground(Tema.TEXTO_SUAVE); }
    private void erro(String texto) { mensagem.setText(texto); mensagem.setForeground(Tema.ERRO); }

    private void atualizar() {
        int paredes = EdicaoMapa.contarParedes(mapa);
        int total = mapa.linhas() * mapa.colunas();
        resumo.setText("<html><body style='width:235px'>" + mapa.linhas() + " × " + mapa.colunas() + " células · "
                + paredes + " paredes · " + (total - paredes) + " livres<br>Início (" + mapa.inicio().linha() + ", "
                + mapa.inicio().coluna() + ") · Destino (" + mapa.destino().linha() + ", " + mapa.destino().coluna()
                + ")</body></html>");
        grade.mostrar(mapa.copia());
    }

    /** Acompanha a largura da área de rolagem, evitando cortar botões e textos à direita. */
    private static final class PainelLateral extends JPanel implements Scrollable {
        private static final long serialVersionUID = 1L;
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int orientacao, int direcao) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int orientacao, int direcao) { return r.height - 36; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            for (String chave : new String[]{"Button", "ToggleButton", "RadioButton", "Label", "Spinner"}) {
                UIManager.put(chave + ".font", Tema.fonte(Font.PLAIN, 12));
            }
            new JanelaPrincipal().setVisible(true);
        });
    }
}
