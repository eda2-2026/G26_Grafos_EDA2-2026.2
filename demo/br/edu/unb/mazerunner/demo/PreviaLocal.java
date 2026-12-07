package br.edu.unb.mazerunner.demo;

import br.edu.unb.mazerunner.modelo.Labirinto;
import br.edu.unb.mazerunner.modelo.Posicao;
import br.edu.unb.mazerunner.navegacao.EstadoNavegacao;
import br.edu.unb.mazerunner.navegacao.MetricasNavegacao;
import br.edu.unb.mazerunner.navegacao.Navegador;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Bancada visual para testar o núcleo de Gabriel; não substitui a interface da dupla. */
public final class PreviaLocal extends JPanel {
    private static final Color NAVY = new Color(23, 43, 65);
    private static final Color TEAL = new Color(0, 125, 128);
    private static final Color BACK = new Color(242, 246, 249);
    private static final Color MUTED = new Color(88, 106, 125);
    private final Navegador navegador = new Navegador(exemplo());
    private final Grade grade = new Grade();
    private final JLabel mensagem = new JLabel("Calcule uma rota ou edite o mapa.");
    private final JLabel estado = new JLabel();
    private final JLabel planejados = new JLabel();
    private final JLabel explorados = new JLabel();
    private final JLabel percorridos = new JLabel();
    private final JLabel restantes = new JLabel();
    private final Timer relogio;
    private final JButton continuar = new JButton("Iniciar / continuar");
    private final JButton pausar = new JButton("Pausar");
    private final JButton passo = new JButton("Um passo");
    private String ferramenta = "Parede";
    private boolean mostrarExploracao = true;

    public PreviaLocal() {
        super(new BorderLayout(18, 18));
        setBackground(BACK);
        setBorder(new EmptyBorder(22, 24, 16, 24));
        relogio = new Timer(320, e -> executar(() -> navegador.avancar(), null));
        add(cabecalho(), BorderLayout.NORTH);
        add(grade, BorderLayout.CENTER);
        JScrollPane lateral = new JScrollPane(controles(), JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        lateral.setBorder(null);
        lateral.getViewport().setBackground(BACK);
        lateral.setPreferredSize(new Dimension(285, 540));
        lateral.getVerticalScrollBar().setUnitIncrement(18);
        add(lateral, BorderLayout.EAST);
        mensagem.setForeground(MUTED);
        mensagem.setBorder(new EmptyBorder(5, 0, 0, 0));
        add(mensagem, BorderLayout.SOUTH);
        atualizar();
    }

    private JPanel cabecalho() {
        JPanel p = new JPanel(new BorderLayout()); p.setOpaque(false);
        JLabel titulo = new JLabel("Maze Runner");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 29)); titulo.setForeground(NAVY);
        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 4)); textos.setOpaque(false);
        textos.add(titulo);
        JLabel sub = new JLabel("Encontre uma rota. Altere o mapa. Recalcule."); sub.setForeground(MUTED);
        textos.add(sub); p.add(textos, BorderLayout.WEST);
        JLabel selo = new JLabel("PRÉVIA LOCAL  |  GRUPO 26");
        selo.setForeground(TEAL); selo.setFont(new Font("Segoe UI", Font.BOLD, 11));
        p.add(selo, BorderLayout.EAST); return p;
    }

    private JPanel controles() {
        JPanel p = new JPanel(); p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setMinimumSize(new Dimension(265, 0));
        JLabel algoritmo = new JLabel("BFS  /  menor caminho"); algoritmo.setForeground(TEAL);
        algoritmo.setFont(new Font("Segoe UI", Font.BOLD, 16)); p.add(algoritmo);
        estado.setBorder(new EmptyBorder(8, 0, 12, 0)); p.add(estado);
        p.add(botao("Calcular rota", () -> navegador.calcularRota(), "Rota calculada a partir da posição atual."));
        continuar.addActionListener(e -> executar(navegador::continuar, "Navegação iniciada.")); p.add(linha(continuar));
        pausar.addActionListener(e -> executar(navegador::pausar, "Navegação pausada."));
        passo.addActionListener(e -> executar(() -> navegador.passoManual(), "Passo manual executado."));
        JPanel dupla = new JPanel(new GridLayout(1, 2, 7, 0)); dupla.setOpaque(false); dupla.add(pausar); dupla.add(passo);
        p.add(linha(dupla));
        p.add(botao("Reiniciar na origem", navegador::reiniciar, "Personagem de volta à origem."));
        p.add(Box.createVerticalStrut(10));
        JLabel rotulo = new JLabel("VELOCIDADE"); rotulo.setForeground(MUTED); p.add(rotulo);
        JSlider velocidade = new JSlider(1, 10, 6); velocidade.setOpaque(false);
        velocidade.setToolTipText("Da esquerda (lento) para a direita (rápido).");
        velocidade.addChangeListener(e -> relogio.setDelay(680 - 60 * velocidade.getValue()));
        p.add(linha(velocidade));
        p.add(Box.createVerticalStrut(8));
        JLabel editar = new JLabel("EDITAR MAPA"); editar.setForeground(MUTED); p.add(editar);
        JComboBox<String> ferramentas = new JComboBox<>(new String[]{"Parede", "Apagar", "Início", "Destino"});
        ferramentas.addActionListener(e -> {
            ferramenta = (String) ferramentas.getSelectedItem();
            mensagem.setText("Ferramenta: " + ferramenta + ". Clique em uma célula do mapa.");
        }); p.add(linha(ferramentas));
        JLabel dica = new JLabel("<html>Clique ou arraste para editar.<br>A edição pausa e invalida a rota.</html>");
        dica.setForeground(MUTED); dica.setFont(new Font("Segoe UI", Font.PLAIN, 11)); p.add(dica);
        JCheckBox exploracao = new JCheckBox("Mostrar células exploradas", true); exploracao.setOpaque(false);
        exploracao.addActionListener(e -> {mostrarExploracao = exploracao.isSelected(); grade.repaint();});
        p.add(linha(exploracao));
        p.add(botao("Limpar resultados", navegador::limparResultado, "Resultado limpo; posição preservada."));
        JPanel mapas = new JPanel(new GridLayout(1, 2, 7, 0)); mapas.setOpaque(false);
        JButton vazio = new JButton("Mapa vazio"); JButton exemplo = new JButton("Exemplo");
        vazio.addActionListener(e -> executar(() -> navegador.substituirLabirinto(new Labirinto(13, 21)), "Novo mapa vazio."));
        exemplo.addActionListener(e -> executar(() -> navegador.substituirLabirinto(exemplo()), "Mapa de exemplo restaurado."));
        mapas.add(vazio); mapas.add(exemplo); p.add(linha(mapas));
        p.add(Box.createVerticalStrut(6));
        JPanel metricas = new JPanel(new GridLayout(2, 2, 8, 8)); metricas.setOpaque(false);
        metricas.add(metrica("PASSOS DA ROTA", planejados)); metricas.add(metrica("EXPLORADOS", explorados));
        metricas.add(metrica("PERCORRIDOS", percorridos)); metricas.add(metrica("RESTANTES", restantes));
        p.add(linha(metricas));
        p.add(Box.createVerticalGlue()); return p;
    }

    private JPanel metrica(String titulo, JLabel valor) {
        JPanel p = new JPanel(new BorderLayout(0, 2)); p.setBackground(Color.WHITE); p.setBorder(new EmptyBorder(8, 10, 8, 10));
        JLabel label = new JLabel(titulo); label.setFont(new Font("Segoe UI", Font.BOLD, 9)); label.setForeground(MUTED);
        valor.setFont(new Font("Segoe UI", Font.BOLD, 22)); valor.setForeground(NAVY);
        p.add(label, BorderLayout.NORTH); p.add(valor, BorderLayout.CENTER); return p;
    }

    private JPanel linha(JComponent componente) {
        JPanel p = new JPanel(new BorderLayout()); p.setOpaque(false); p.setBorder(new EmptyBorder(3, 0, 3, 0));
        p.add(componente); p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, componente.getPreferredSize().height + 6)); return p;
    }

    private JPanel botao(String texto, Runnable acao, String sucesso) {
        JButton b = new JButton(texto); b.addActionListener(e -> executar(acao, sucesso)); return linha(b);
    }

    private void executar(Runnable acao, String sucesso) {
        try {
            acao.run();
            if (navegador.estado() == EstadoNavegacao.SEM_ROTA) {
                mensagem.setText("Destino inacessível. Abra uma passagem ou mova o destino.");
            } else if (navegador.estado() == EstadoNavegacao.CONCLUIDO) {
                mensagem.setText("Destino alcançado! Você pode editar o mapa e tentar outra rota.");
            } else if (sucesso != null) mensagem.setText(sucesso);
            mensagem.setForeground(MUTED);
        } catch (IllegalArgumentException | IllegalStateException e) {
            relogio.stop(); navegador.pausar(); mensagem.setText(e.getMessage()); mensagem.setForeground(new Color(175, 45, 45));
        }
        atualizar();
    }

    private void atualizar() {
        EstadoNavegacao s = navegador.estado();
        if (s == EstadoNavegacao.EM_MOVIMENTO) relogio.start(); else relogio.stop();
        estado.setText(switch (s) {
            case PRONTO -> "Pronto para calcular";
            case ROTA_CALCULADA -> "Rota pronta";
            case EM_MOVIMENTO -> "Em movimento";
            case PAUSADO -> "Pausado";
            case ROTA_INVALIDADA -> "Mapa alterado: recalcule";
            case SEM_ROTA -> "Sem rota disponível";
            case CONCLUIDO -> "Destino alcançado";
        });
        estado.setForeground(s == EstadoNavegacao.SEM_ROTA ? new Color(175,45,45) : MUTED);
        MetricasNavegacao m = navegador.metricas();
        planejados.setText(m.passosPlanejados() < 0 ? "-" : String.valueOf(m.passosPlanejados()));
        restantes.setText(m.passosRestantes() < 0 ? "-" : String.valueOf(m.passosRestantes()));
        explorados.setText(String.valueOf(m.verticesExplorados())); percorridos.setText(String.valueOf(m.passosPercorridos()));
        pausar.setEnabled(s == EstadoNavegacao.EM_MOVIMENTO);
        continuar.setEnabled(s != EstadoNavegacao.EM_MOVIMENTO && s != EstadoNavegacao.CONCLUIDO);
        passo.setEnabled(s != EstadoNavegacao.EM_MOVIMENTO && s != EstadoNavegacao.CONCLUIDO);
        grade.repaint();
    }

    private void editar(Posicao posicao) {
        executar(() -> {
            navegador.pausar();
            switch (ferramenta) {
                case "Parede" -> navegador.definirParede(posicao, true);
                case "Apagar" -> navegador.definirParede(posicao, false);
                case "Início" -> navegador.definirInicio(posicao);
                case "Destino" -> navegador.definirDestino(posicao);
                default -> throw new IllegalStateException("Ferramenta inválida.");
            }
        }, "Mapa editado. Inicie para recalcular a partir do personagem.");
    }

    public static Labirinto exemplo() {
        Labirinto mapa = new Labirinto(13, 21);
        mapa.definirInicio(new Posicao(6, 1)); mapa.definirDestino(new Posicao(6, 19));
        for (int coluna : new int[]{5, 10, 15}) {
            for (int linha = 1; linha < 12; linha++) {
                if (linha != 3 && linha != 9) mapa.definirParede(new Posicao(linha, coluna), true);
            }
        }
        for (int coluna = 7; coluna <= 8; coluna++) mapa.definirParede(new Posicao(6, coluna), true);
        return mapa;
    }

    private final class Grade extends JPanel {
        private int tamanho, x0, y0;
        Grade() {
            setBackground(Color.WHITE); setPreferredSize(new Dimension(730, 560));
            MouseAdapter mouse = new MouseAdapter() {
                Posicao ultima;
                @Override public void mousePressed(MouseEvent e) { ultima = null; aplicar(e); }
                @Override public void mouseDragged(MouseEvent e) {
                    if (ferramenta.equals("Parede") || ferramenta.equals("Apagar")) aplicar(e);
                }
                private void aplicar(MouseEvent e) {
                    if (!SwingUtilities.isLeftMouseButton(e)
                            && (e.getModifiersEx() & InputEvent.BUTTON1_DOWN_MASK) == 0) return;
                    if (tamanho <= 0 || e.getX() < x0 || e.getY() < y0) return;
                    Posicao p = new Posicao((e.getY() - y0) / tamanho, (e.getX() - x0) / tamanho);
                    if (navegador.mapa().contem(p) && !p.equals(ultima)) { ultima = p; editar(p); }
                }
            }; addMouseListener(mouse); addMouseMotionListener(mouse);
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Labirinto mapa = navegador.mapa();
            tamanho = Math.max(1, Math.min((getWidth() - 38) / mapa.colunas(), (getHeight() - 100) / mapa.linhas()));
            x0 = (getWidth() - tamanho * mapa.colunas()) / 2;
            y0 = Math.max(38, (getHeight() - tamanho * mapa.linhas()) / 2 - 8);
            Set<Posicao> caminho = new HashSet<>(), visitados = new HashSet<>();
            navegador.resultado().ifPresent(r -> {caminho.addAll(r.caminho()); visitados.addAll(r.ordemExploracao());});
            for (int linha = 0; linha < mapa.linhas(); linha++) {
                for (int coluna = 0; coluna < mapa.colunas(); coluna++) {
                    Posicao p = new Posicao(linha, coluna);
                    int x = x0 + coluna * tamanho, y = y0 + linha * tamanho;
                    Color cor = mapa.ehParede(p) ? NAVY : caminho.contains(p) ? new Color(96, 199, 168)
                            : mostrarExploracao && visitados.contains(p) ? new Color(140, 196, 235) : new Color(226, 232, 240);
                    g.setColor(cor); g.fillRoundRect(x + 1, y + 1, tamanho - 2, tamanho - 2, 5, 5);
                    g.setColor(mapa.ehParede(p) ? NAVY : new Color(158, 176, 194));
                    g.drawRoundRect(x + 1, y + 1, tamanho - 2, tamanho - 2, 5, 5);
                    if (mostrarExploracao && visitados.contains(p) && !caminho.contains(p)) {
                        g.setColor(new Color(49, 104, 146));
                        int ponto = Math.max(2, tamanho / 10);
                        g.fillOval(x + (tamanho - ponto) / 2, y + (tamanho - ponto) / 2, ponto, ponto);
                    }
                    if (p.equals(mapa.inicio())) marcador(g,x,y,"S",new Color(0,132,111));
                    if (p.equals(mapa.destino())) marcador(g,x,y,"D",new Color(185,114,0));
                    if (p.equals(navegador.posicaoAtual())) {
                        g.setColor(new Color(51,106,213)); g.fillOval(x+tamanho/4,y+tamanho/4,tamanho/2,tamanho/2);
                        g.setColor(Color.WHITE); g.fillOval(x+tamanho*3/8,y+tamanho*3/8,Math.max(3,tamanho/4),Math.max(3,tamanho/4));
                    }
                }
            }
            g.setColor(MUTED); g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g.drawString("S  início    D  destino    Azul: personagem    Verde: rota    Azul-claro: exploração", 18, getHeight()-22);
            g.dispose();
        }

        private void marcador(Graphics2D g,int x,int y,String texto,Color cor) {
            g.setColor(cor); g.fillRoundRect(x+2,y+2,tamanho-4,tamanho-4,5,5);
            g.setColor(Color.WHITE); g.setFont(new Font("Segoe UI",Font.BOLD,Math.max(10,tamanho/2)));
            FontMetrics f = g.getFontMetrics();
            g.drawString(texto,x+(tamanho-f.stringWidth(texto))/2,y+(tamanho-f.getHeight())/2+f.getAscent());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UIManager.put("Button.font", new Font("Segoe UI",Font.PLAIN,12));
            UIManager.put("ComboBox.font", new Font("Segoe UI",Font.PLAIN,12));
            JFrame janela = new JFrame("Maze Runner | Parte de Gabriel - prévia local");
            PreviaLocal previa = new PreviaLocal();
            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            janela.addWindowListener(new WindowAdapter() {
                @Override public void windowClosed(WindowEvent e) {previa.relogio.stop();}
            });
            janela.setContentPane(previa); janela.setSize(1120, 810); janela.setMinimumSize(new Dimension(1000, 790));
            janela.setLocationRelativeTo(null); janela.setVisible(true);
        });
    }
}
