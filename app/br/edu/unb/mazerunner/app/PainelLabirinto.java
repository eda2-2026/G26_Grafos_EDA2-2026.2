package br.edu.unb.mazerunner.app;

import br.edu.unb.mazerunner.analise.RegiaoAlcancavel;
import br.edu.unb.mazerunner.busca.ResultadoBusca;
import br.edu.unb.mazerunner.modelo.Labirinto;
import br.edu.unb.mazerunner.modelo.Posicao;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Desenha a grade, a rota, as células exploradas, a região do flood fill e o personagem, e repassa
 * cliques/arrastos ao editor. Só recebe snapshots: nunca altera o mapa.
 */
final class PainelLabirinto extends JPanel {
    private static final long serialVersionUID = 1L;

    /** Recebe a célula clicada; {@code apagar} vem do botão direito; {@code arrastando} após o primeiro clique. */
    interface Editor { void editar(Posicao celula, boolean apagar, boolean arrastando); }

    private transient Labirinto mapa;
    private transient Posicao personagem;
    private transient RegiaoAlcancavel regiao;
    private boolean[][] naRota, explorada;
    private boolean mostrarExploracao = true;
    private transient Editor editor;
    private int tamanho, x0, y0;

    PainelLabirinto() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(760, 580));
        MouseAdapter mouse = new MouseAdapter() {
            private Posicao ultima;
            @Override public void mousePressed(MouseEvent e) { ultima = null; aplicar(e, false); }
            @Override public void mouseDragged(MouseEvent e) { aplicar(e, true); }
            private void aplicar(MouseEvent e, boolean arrastando) {
                boolean esquerdo = SwingUtilities.isLeftMouseButton(e) || (e.getModifiersEx() & InputEvent.BUTTON1_DOWN_MASK) != 0;
                boolean direito = SwingUtilities.isRightMouseButton(e) || (e.getModifiersEx() & InputEvent.BUTTON3_DOWN_MASK) != 0;
                if (mapa == null || editor == null || (!esquerdo && !direito)) return;
                Posicao p = celulaEm(e.getX(), e.getY());
                if (p != null && !p.equals(ultima)) { ultima = p; editor.editar(p, direito && !esquerdo, arrastando); }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    void definirEditor(Editor editor) { this.editor = editor; }

    /**
     * Recebe o snapshot do mapa, a posição do personagem, o último resultado (ou null)
     * e a região do flood fill (ou null quando o destaque está desligado).
     * As matrizes de consulta são montadas aqui, uma vez, e não a cada repaint.
     */
    void mostrar(Labirinto mapa, Posicao personagem, ResultadoBusca resultado, boolean mostrarExploracao,
                 RegiaoAlcancavel regiao) {
        this.mapa = mapa;
        this.personagem = personagem;
        this.regiao = regiao;
        this.mostrarExploracao = mostrarExploracao;
        naRota = new boolean[mapa.linhas()][mapa.colunas()];
        explorada = new boolean[mapa.linhas()][mapa.colunas()];
        if (resultado != null) {
            for (Posicao p : resultado.ordemExploracao()) explorada[p.linha()][p.coluna()] = true;
            for (Posicao p : resultado.caminho()) naRota[p.linha()][p.coluna()] = true;
        }
        repaint();
    }

    private Posicao celulaEm(int x, int y) {
        if (tamanho <= 0 || x < x0 || y < y0) return null;
        Posicao p = new Posicao((y - y0) / tamanho, (x - x0) / tamanho);
        return mapa.contem(p) ? p : null;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (mapa == null) return;
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int linhas = mapa.linhas(), colunas = mapa.colunas();
        tamanho = Math.max(1, Math.min((getWidth() - 32) / colunas, (getHeight() - 56) / linhas));
        x0 = (getWidth() - tamanho * colunas) / 2;
        y0 = Math.max(16, (getHeight() - 40 - tamanho * linhas) / 2);
        boolean detalhado = tamanho >= 8;
        for (int l = 0; l < linhas; l++) {
            for (int c = 0; c < colunas; c++) {
                Posicao p = new Posicao(l, c);
                int x = x0 + c * tamanho, y = y0 + l * tamanho;
                boolean parede = mapa.ehParede(p);
                boolean exploradaVisivel = mostrarExploracao && explorada[l][c];
                // Prioridade: rota > região do flood fill > explorada. A explorada mantém o ponto.
                Color fundo = parede ? Tema.AZUL_ESCURO : naRota[l][c] ? Tema.ROTA
                        : regiao != null && regiao.contem(p) ? Tema.REGIAO
                        : exploradaVisivel ? Tema.EXPLORADA : Tema.CELULA_LIVRE;
                celula(g, x, y, fundo, parede ? Tema.AZUL_ESCURO : Tema.BORDA_CELULA, detalhado);
                if (detalhado && exploradaVisivel && !naRota[l][c]) {
                    // Ponto discreto: distingue "explorada" de "rota" mesmo sem depender só da cor.
                    g.setColor(Tema.PONTO_EXPLORADA);
                    int ponto = Math.max(2, tamanho / 10);
                    g.fillOval(x + (tamanho - ponto) / 2, y + (tamanho - ponto) / 2, ponto, ponto);
                }
                if (p.equals(mapa.inicio())) marcador(g, x, y, "S", Tema.INICIO);
                if (p.equals(mapa.destino())) marcador(g, x, y, "D", Tema.DESTINO);
                if (p.equals(personagem)) personagem(g, x, y);
            }
        }
        legenda(g);
        g.dispose();
    }

    private void celula(Graphics2D g, int x, int y, Color fundo, Color borda, boolean detalhado) {
        g.setColor(fundo);
        if (!detalhado) {
            int lado = Math.max(1, tamanho - (tamanho > 3 ? 1 : 0));
            g.fillRect(x, y, lado, lado);
            return;
        }
        g.fillRoundRect(x + 1, y + 1, tamanho - 2, tamanho - 2, 5, 5);
        g.setColor(borda);
        g.drawRoundRect(x + 1, y + 1, tamanho - 2, tamanho - 2, 5, 5);
    }

    private void marcador(Graphics2D g, int x, int y, String texto, Color cor) {
        g.setColor(cor);
        if (tamanho < 8) { g.fillRect(x, y, tamanho, tamanho); return; }
        g.fillRoundRect(x + 2, y + 2, tamanho - 4, tamanho - 4, 5, 5);
        g.setColor(Color.WHITE);
        g.setFont(Tema.fonte(Font.BOLD, Math.max(9, tamanho / 2)));
        FontMetrics f = g.getFontMetrics();
        g.drawString(texto, x + (tamanho - f.stringWidth(texto)) / 2, y + (tamanho - f.getHeight()) / 2 + f.getAscent());
    }

    private void personagem(Graphics2D g, int x, int y) {
        g.setColor(Tema.PERSONAGEM);
        if (tamanho < 6) { g.fillRect(x, y, tamanho, tamanho); return; }
        g.fillOval(x + tamanho / 4, y + tamanho / 4, tamanho / 2, tamanho / 2);
        g.setColor(Color.WHITE);
        int brilho = Math.max(3, tamanho / 4);
        g.fillOval(x + tamanho * 3 / 8, y + tamanho * 3 / 8, brilho, brilho);
    }

    private void legenda(Graphics2D g) {
        g.setFont(Tema.fonte(Font.PLAIN, 11));
        int x = 16, y = getHeight() - 16;
        x = item(g, x, y, Tema.INICIO, "início (S)");
        x = item(g, x, y, Tema.DESTINO, "destino (D)");
        x = item(g, x, y, Tema.PERSONAGEM, "personagem");
        x = item(g, x, y, Tema.ROTA, "rota");
        x = item(g, x, y, Tema.EXPLORADA, "exploradas");
        x = item(g, x, y, Tema.CELULA_LIVRE, "livre");
        x = item(g, x, y, Tema.AZUL_ESCURO, "parede");
        if (regiao != null) item(g, x, y, Tema.REGIAO, "região alcançável");
        String dimensoes = mapa.linhas() + " × " + mapa.colunas();
        g.setColor(Tema.TEXTO_SUAVE);
        g.drawString(dimensoes, getWidth() - 12 - g.getFontMetrics().stringWidth(dimensoes), 16);
    }

    private int item(Graphics2D g, int x, int y, Color cor, String texto) {
        g.setColor(cor);
        g.fillRoundRect(x, y - 10, 12, 12, 4, 4);
        g.setColor(Tema.BORDA_CELULA);
        g.drawRoundRect(x, y - 10, 12, 12, 4, 4);
        g.setColor(Tema.TEXTO_SUAVE);
        g.drawString(texto, x + 17, y);
        return x + 17 + g.getFontMetrics().stringWidth(texto) + 16;
    }
}
