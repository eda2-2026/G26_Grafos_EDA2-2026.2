package br.edu.unb.mazerunner.app;

import br.edu.unb.mazerunner.analise.FloodFill;
import br.edu.unb.mazerunner.analise.RegiaoAlcancavel;
import br.edu.unb.mazerunner.busca.Busca;
import br.edu.unb.mazerunner.busca.BuscaBFS;
import br.edu.unb.mazerunner.busca.BuscaDFS;
import br.edu.unb.mazerunner.edicao.EdicaoMapa;
import br.edu.unb.mazerunner.modelo.Labirinto;
import br.edu.unb.mazerunner.modelo.Posicao;
import br.edu.unb.mazerunner.navegacao.EstadoNavegacao;
import br.edu.unb.mazerunner.navegacao.MetricasNavegacao;
import br.edu.unb.mazerunner.navegacao.Navegador;
import br.edu.unb.mazerunner.persistencia.ArquivoMapa;
import br.edu.unb.mazerunner.persistencia.ArquivoMapaException;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.EnumMap;
import java.util.Locale;
import java.util.function.Supplier;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Janela do Maze Runner: editor, escolha BFS/DFS, rota e navegação do personagem.
 *
 * Toda alteração passa pelos métodos do {@link Navegador} (seção 3 de docs/INTEGRACAO.md);
 * a grade só desenha snapshots. O Swing Timer fica ativo apenas em EM_MOVIMENTO.
 * Usar somente na thread de eventos do Swing.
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

    private final transient Busca bfs = new BuscaBFS();
    private final transient Busca dfs = new BuscaDFS();
    private final transient Navegador navegador = new Navegador(new Labirinto(LINHAS_PADRAO, COLUNAS_PADRAO), bfs);
    private final PainelLabirinto grade = new PainelLabirinto();
    private final JLabel mensagem = new JLabel(" ");
    private final JLabel resumo = new JLabel(" ");
    private final JLabel estado = new JLabel(" ");
    private final JLabel explicacaoAlgoritmo = new JLabel(" ");
    private final JLabel textoRegiao = new JLabel(" ");
    private final JLabel algoritmo = new JLabel(), planejados = new JLabel(), explorados = new JLabel(),
            tempo = new JLabel(), percorridos = new JLabel(), restantes = new JLabel();
    private final JRadioButton opcaoBfs = new JRadioButton("BFS (largura)", true);
    private final JRadioButton opcaoDfs = new JRadioButton("DFS (profundidade)");
    private final JButton continuar = new JButton("Iniciar / continuar");
    private final JButton pausar = new JButton("Pausar");
    private final JButton passo = new JButton("Um passo");
    private final EnumMap<Ferramenta, JToggleButton> botoesFerramenta = new EnumMap<>(Ferramenta.class);
    private final Timer relogio;
    private Ferramenta ferramenta = Ferramenta.PAREDE;
    private boolean mostrarExploracao = true;
    private boolean mostrarRegiao;
    /** Pasta inicial do seletor: mapas/ (exemplos) quando existir. */
    private File pastaArquivos = new File("mapas").isDirectory() ? new File("mapas") : new File(System.getProperty("user.dir"));

    public JanelaPrincipal() {
        super("Maze Runner | Grupo 26 - EDA2 2026.2");
        relogio = new Timer(260, e -> executar(navegador::avancar, null));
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
        lateral.setPreferredSize(new Dimension(330, 560));
        lateral.getVerticalScrollBar().setUnitIncrement(18);
        conteudo.add(lateral, BorderLayout.EAST);
        mensagem.setFont(Tema.fonte(Font.PLAIN, 12));
        conteudo.add(mensagem, BorderLayout.SOUTH);
        setContentPane(conteudo);
        atalhos(conteudo);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { relogio.stop(); }
        });
        setSize(1180, 820);
        setMinimumSize(new Dimension(980, 700));
        setLocationRelativeTo(null);
        avisar("Desenhe o labirinto, escolha BFS ou DFS e clique em Calcular rota ou Iniciar.");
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
        JLabel sub = new JLabel("Monte o labirinto, escolha BFS ou DFS e acompanhe o personagem.");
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

        secao(p, "ALGORITMO");
        ButtonGroup grupoAlgoritmo = new ButtonGroup();
        for (JRadioButton opcao : new JRadioButton[]{opcaoBfs, opcaoDfs}) {
            opcao.setOpaque(false);
            grupoAlgoritmo.add(opcao);
        }
        opcaoBfs.addActionListener(e -> trocarBusca(bfs));
        opcaoDfs.addActionListener(e -> trocarBusca(dfs));
        p.add(linha(dupla(opcaoBfs, opcaoDfs)));
        explicacaoAlgoritmo.setFont(Tema.fonte(Font.PLAIN, 11));
        explicacaoAlgoritmo.setForeground(Tema.TEXTO_SUAVE);
        p.add(linha(explicacaoAlgoritmo));

        secao(p, "NAVEGAÇÃO");
        estado.setFont(Tema.fonte(Font.BOLD, 13));
        p.add(linha(estado));
        JButton calcular = new JButton("Calcular rota");
        calcular.addActionListener(e -> executar(navegador::calcularRota, "Rota calculada a partir da posição atual."));
        p.add(linha(calcular));
        continuar.addActionListener(e -> executar(navegador::continuar, "Navegação em andamento."));
        p.add(linha(continuar));
        pausar.addActionListener(e -> executar(navegador::pausar, "Navegação pausada."));
        passo.addActionListener(e -> executar(navegador::passoManual, "Passo manual executado."));
        p.add(linha(dupla(pausar, passo)));
        JButton reiniciar = new JButton("Reiniciar na origem");
        reiniciar.addActionListener(e -> executar(navegador::reiniciar, "Personagem de volta à origem; mapa mantido."));
        JButton limpar = new JButton("Limpar rota");
        limpar.addActionListener(e -> executar(navegador::limparResultado, "Rota e exploração apagadas; mapa mantido."));
        p.add(linha(dupla(reiniciar, limpar)));
        JSlider velocidade = new JSlider(1, 10, 6);
        velocidade.setOpaque(false);
        velocidade.setToolTipText("Velocidade da animação: lenta à esquerda, rápida à direita.");
        velocidade.addChangeListener(e -> relogio.setDelay(atraso(velocidade.getValue())));
        relogio.setDelay(atraso(velocidade.getValue()));
        p.add(linha(rotulado("Velocidade", velocidade)));
        JCheckBox exploracao = new JCheckBox("Mostrar células exploradas", true);
        exploracao.setOpaque(false);
        exploracao.addActionListener(e -> { mostrarExploracao = exploracao.isSelected(); atualizar(); });
        p.add(linha(exploracao));

        secao(p, "REGIÃO ALCANÇÁVEL");
        JCheckBox regiao = new JCheckBox("Destacar com flood fill", false);
        regiao.setOpaque(false);
        regiao.setToolTipText("Marca toda a região livre conectada à posição atual do personagem.");
        regiao.addActionListener(e -> { mostrarRegiao = regiao.isSelected(); atualizar(); });
        p.add(linha(regiao));
        textoRegiao.setFont(Tema.fonte(Font.PLAIN, 11));
        textoRegiao.setForeground(Tema.TEXTO_SUAVE);
        p.add(linha(textoRegiao));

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
        p.add(linha(texto("Clique ou arraste na grade; botão direito apaga. Teclas 1 a 4 trocam a ferramenta, "
                + "espaço inicia/pausa. Editar pausa o personagem e invalida a rota.")));

        secao(p, "GRADE");
        JButton dimensoes = new JButton("Dimensões…");
        dimensoes.addActionListener(e -> dialogoDimensoes());
        JButton vazia = new JButton("Nova grade vazia");
        vazia.addActionListener(e -> {
            Labirinto atual = navegador.mapa();
            trocarMapa(() -> new Labirinto(atual.linhas(), atual.colunas()), "Grade vazia com as mesmas dimensões.");
        });
        p.add(linha(dupla(dimensoes, vazia)));
        JButton semParedes = new JButton("Limpar paredes");
        semParedes.setToolTipText("Remove as paredes; personagem, início e destino ficam onde estão.");
        semParedes.addActionListener(e -> limparParedes());
        p.add(linha(semParedes));
        resumo.setFont(Tema.fonte(Font.PLAIN, 12));
        resumo.setForeground(Tema.AZUL_ESCURO);
        p.add(linha(resumo));

        secao(p, "MÉTRICAS");
        JPanel metricas = new JPanel(new GridLayout(3, 2, 8, 8));
        metricas.setOpaque(false);
        metricas.add(metrica("ALGORITMO", algoritmo));
        metricas.add(metrica("PASSOS DA ROTA", planejados));
        metricas.add(metrica("EXPLORADOS", explorados));
        metricas.add(metrica("TEMPO DE BUSCA", tempo));
        metricas.add(metrica("PERCORRIDOS", percorridos));
        metricas.add(metrica("RESTANTES", restantes));
        p.add(linha(metricas));

        secao(p, "ARQUIVO");
        JButton abrir = new JButton("Abrir mapa…");
        abrir.setToolTipText("Abre um arquivo .maze; os exemplos ficam na pasta mapas.");
        abrir.addActionListener(e -> abrirMapa());
        JButton salvar = new JButton("Salvar mapa…");
        salvar.addActionListener(e -> salvarMapa());
        p.add(linha(dupla(abrir, salvar)));
        p.add(linha(texto("Exemplos em mapas/: rotas alternativas, sem solução e regiões isoladas.")));
        p.add(Box.createVerticalGlue());
        return p;
    }

    private static int atraso(int velocidade) { return 560 - 50 * velocidade; }

    private void secao(JPanel p, String titulo) {
        p.add(Box.createVerticalStrut(p.getComponentCount() == 0 ? 0 : 14));
        JLabel rotulo = new JLabel(titulo);
        rotulo.setFont(Tema.fonte(Font.BOLD, 11));
        rotulo.setForeground(Tema.VERDE_AGUA);
        p.add(linha(rotulo));
    }

    private static JLabel texto(String conteudo) {
        JLabel rotulo = new JLabel(html(conteudo));
        rotulo.setFont(Tema.fonte(Font.PLAIN, 11));
        rotulo.setForeground(Tema.TEXTO_SUAVE);
        return rotulo;
    }

    /** Texto com largura fixa, para quebrar linha dentro do painel lateral. */
    private static String html(String conteudo) {
        return "<html><body style='width:235px'>" + conteudo + "</body></html>";
    }

    private static JPanel metrica(String titulo, JLabel valor) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(7, 10, 7, 10));
        JLabel rotulo = new JLabel(titulo);
        rotulo.setFont(Tema.fonte(Font.BOLD, 9));
        rotulo.setForeground(Tema.TEXTO_SUAVE);
        valor.setFont(Tema.fonte(Font.BOLD, 19));
        valor.setForeground(Tema.AZUL_ESCURO);
        p.add(rotulo, BorderLayout.NORTH);
        p.add(valor, BorderLayout.CENTER);
        return p;
    }

    private static JPanel rotulado(String texto, JComponent componente) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        JLabel rotulo = new JLabel(texto);
        rotulo.setForeground(Tema.TEXTO_SUAVE);
        p.add(rotulo, BorderLayout.WEST);
        p.add(componente, BorderLayout.CENTER);
        return p;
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
        teclas.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "alternar");
        acoes.put("alternar", acao(() -> {
            if (navegador.estado() == EstadoNavegacao.EM_MOVIMENTO) executar(navegador::pausar, "Navegação pausada.");
            else if (navegador.estado() != EstadoNavegacao.CONCLUIDO) executar(navegador::continuar, "Navegação em andamento.");
        }));
        Ferramenta[] todas = Ferramenta.values();
        for (int i = 0; i < todas.length; i++) {
            Ferramenta f = todas[i];
            teclas.put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, 0), "ferramenta" + i);
            acoes.put("ferramenta" + i, acao(() -> escolherFerramenta(f)));
        }
    }

    private static Action acao(Runnable r) {
        return new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override public void actionPerformed(ActionEvent e) { r.run(); }
        };
    }

    // ------------------------------------------------------------------ ações

    private void escolherFerramenta(Ferramenta f) {
        ferramenta = f;
        botoesFerramenta.get(f).setSelected(true); // sincroniza quando a escolha vem do teclado
        avisar("Ferramenta: " + f.rotulo + ". Clique" + (f == Ferramenta.PAREDE || f == Ferramenta.APAGAR ? " ou arraste" : "")
                + " na grade.");
    }

    /** Troca a estratégia sem reescrever a navegação: preserva a posição e invalida a rota. */
    private void trocarBusca(Busca busca) {
        executar(() -> navegador.trocarBusca(busca), busca == bfs
                ? "BFS selecionada: rota mínima em número de passos."
                : "DFS selecionada: encontra uma rota possível, não necessariamente a menor.");
    }

    private void editar(Posicao celula, boolean botaoDireito, boolean arrastando) {
        Ferramenta f = botaoDireito ? Ferramenta.APAGAR : ferramenta;
        if (arrastando && f != Ferramenta.PAREDE && f != Ferramenta.APAGAR) return;
        Labirinto mapa = navegador.mapa();
        // Ao arrastar paredes, células protegidas são apenas puladas, sem mensagem de erro.
        if (arrastando && f == Ferramenta.PAREDE && (celula.equals(mapa.inicio()) || celula.equals(mapa.destino())
                || celula.equals(navegador.posicaoAtual()))) return;
        executar(() -> {
            navegador.pausar(); // pausar antes de alterar o mapa
            switch (f) {
                case PAREDE -> navegador.definirParede(celula, true);
                case APAGAR -> navegador.definirParede(celula, false);
                case INICIO -> navegador.definirInicio(celula);
                case DESTINO -> navegador.definirDestino(celula);
            }
        }, switch (f) {
            case INICIO -> "Início movido: o personagem recomeça dessa célula.";
            case DESTINO -> "Destino movido: continue para recalcular a partir do personagem.";
            default -> "Mapa editado: continue para recalcular a partir do personagem.";
        });
    }

    private void dialogoDimensoes() {
        navegador.pausar();
        atualizar();
        Labirinto atual = navegador.mapa();
        JSpinner linhas = new JSpinner(new SpinnerNumberModel(atual.linhas(), 1, Labirinto.MAX_DIMENSAO, 1));
        JSpinner colunas = new JSpinner(new SpinnerNumberModel(atual.colunas(), 1, Labirinto.MAX_DIMENSAO, 1));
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
        painel.add(new JLabel("<html><small>O personagem volta ao início. Ao reduzir, o que sair da grade é cortado"
                + "<br>e os marcadores vêm para a borda.</small></html>"), BorderLayout.SOUTH);
        if (JOptionPane.showConfirmDialog(this, painel, "Dimensões do labirinto", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        int l = (Integer) linhas.getValue(), c = (Integer) colunas.getValue();
        trocarMapa(() -> manter.isSelected() ? EdicaoMapa.redimensionar(atual, l, c) : new Labirinto(l, c),
                "Grade " + l + " × " + c + " pronta; personagem no início.");
    }

    /** Célula a célula pelo navegador: preserva a posição do personagem. */
    private void limparParedes() {
        Labirinto mapa = navegador.mapa();
        executar(() -> {
            navegador.pausar();
            for (int l = 0; l < mapa.linhas(); l++) {
                for (int c = 0; c < mapa.colunas(); c++) {
                    Posicao p = new Posicao(l, c);
                    if (mapa.ehParede(p)) navegador.definirParede(p, false);
                }
            }
        }, "Paredes removidas; personagem e marcadores mantidos.");
    }

    private JFileChooser seletor() {
        JFileChooser seletor = new JFileChooser(pastaArquivos);
        seletor.setFileFilter(new FileNameExtensionFilter("Mapas do Maze Runner (*." + ArquivoMapa.EXTENSAO + ")",
                ArquivoMapa.EXTENSAO));
        return seletor;
    }

    /** O arquivo é validado por inteiro antes de substituir o mapa; em erro, o mapa aberto não muda. */
    private void abrirMapa() {
        navegador.pausar();
        atualizar();
        JFileChooser seletor = seletor();
        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File arquivo = seletor.getSelectedFile();
        pastaArquivos = arquivo.getParentFile();
        Labirinto lido;
        try {
            lido = ArquivoMapa.carregar(arquivo.toPath());
        } catch (ArquivoMapaException | IOException e) {
            String motivo = e instanceof ArquivoMapaException ? e.getMessage()
                    : "Não foi possível ler o arquivo (" + e.getClass().getSimpleName() + ": " + e.getMessage() + ").";
            erro("Arquivo não carregado; o mapa atual foi mantido.");
            JOptionPane.showMessageDialog(this, motivo, "Mapa inválido: " + arquivo.getName(), JOptionPane.ERROR_MESSAGE);
            atualizar();
            return;
        }
        executar(() -> navegador.substituirLabirinto(lido), "Mapa \"" + arquivo.getName() + "\" carregado ("
                + lido.linhas() + " × " + lido.colunas() + "); personagem no início.");
    }

    private void salvarMapa() {
        navegador.pausar();
        atualizar();
        JFileChooser seletor = seletor();
        seletor.setSelectedFile(new File(pastaArquivos, "meu-labirinto." + ArquivoMapa.EXTENSAO));
        if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File arquivo = seletor.getSelectedFile();
        if (!arquivo.getName().contains(".")) arquivo = new File(arquivo.getParentFile(), arquivo.getName() + "." + ArquivoMapa.EXTENSAO);
        if (Files.exists(arquivo.toPath()) && JOptionPane.showConfirmDialog(this, "Substituir \"" + arquivo.getName() + "\"?",
                "Arquivo existente", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            ArquivoMapa.salvar(navegador.mapa(), arquivo.toPath());
            pastaArquivos = arquivo.getParentFile();
            avisar("Mapa salvo em \"" + arquivo.getName() + "\" (dimensões, paredes, início e destino).");
        } catch (IOException e) {
            erro("Não foi possível salvar o mapa.");
            JOptionPane.showMessageDialog(this, e.getClass().getSimpleName() + ": " + e.getMessage(),
                    "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Monta o mapa novo por completo e só então o entrega ao navegador; em erro, nada muda. */
    private void trocarMapa(Supplier<Labirinto> fabrica, String sucesso) {
        executar(() -> {
            Labirinto novo = fabrica.get();
            navegador.substituirLabirinto(novo);
        }, sucesso);
    }

    private void executar(Runnable acao, String sucesso) {
        try {
            acao.run();
            if (navegador.estado() == EstadoNavegacao.SEM_ROTA) {
                erro("Destino inacessível a partir da posição atual. Abra uma passagem ou mova o destino.");
            } else if (navegador.estado() == EstadoNavegacao.CONCLUIDO) {
                avisar("Destino alcançado com " + navegador.algoritmo() + " em " + navegador.metricas().passosPercorridos()
                        + " passos percorridos.");
            } else if (sucesso != null) {
                avisar(sucesso);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            relogio.stop();
            navegador.pausar();
            erro(e.getMessage());
        }
        atualizar();
    }

    private void avisar(String texto) { mensagem.setText(texto); mensagem.setForeground(Tema.TEXTO_SUAVE); }
    private void erro(String texto) { mensagem.setText(texto); mensagem.setForeground(Tema.ERRO); }

    // ------------------------------------------------------------------ estado → tela

    private void atualizar() {
        EstadoNavegacao s = navegador.estado();
        if (s == EstadoNavegacao.EM_MOVIMENTO) relogio.start(); else relogio.stop();
        estado.setText(switch (s) {
            case PRONTO -> "Pronto para calcular";
            case ROTA_CALCULADA -> "Rota pronta";
            case EM_MOVIMENTO -> "Em movimento";
            case PAUSADO -> "Pausado";
            case ROTA_INVALIDADA -> "Mapa ou algoritmo mudou: recalcule";
            case SEM_ROTA -> "Destino inacessível";
            case CONCLUIDO -> "Destino alcançado";
        });
        estado.setForeground(s == EstadoNavegacao.SEM_ROTA ? Tema.ERRO : Tema.AZUL_ESCURO);

        boolean usandoBfs = navegador.algoritmo().equals(bfs.nome());
        opcaoBfs.setSelected(usandoBfs);
        opcaoDfs.setSelected(!usandoBfs);
        explicacaoAlgoritmo.setText(html(usandoBfs
                ? "Fila: garante o menor número de passos."
                : "Pilha: acha uma rota possível, sem garantia de ser a menor."));

        MetricasNavegacao m = navegador.metricas();
        boolean temResultado = navegador.resultado().isPresent();
        algoritmo.setText(navegador.algoritmo());
        planejados.setText(m.passosPlanejados() < 0 ? "-" : String.valueOf(m.passosPlanejados()));
        restantes.setText(m.passosRestantes() < 0 ? "-" : String.valueOf(m.passosRestantes()));
        explorados.setText(temResultado ? String.valueOf(m.verticesExplorados()) : "-");
        percorridos.setText(String.valueOf(m.passosPercorridos()));
        tempo.setText(temResultado ? milissegundos(m.tempoBuscaNanos()) : "-");

        pausar.setEnabled(s == EstadoNavegacao.EM_MOVIMENTO);
        continuar.setEnabled(s != EstadoNavegacao.EM_MOVIMENTO && s != EstadoNavegacao.CONCLUIDO);
        passo.setEnabled(s != EstadoNavegacao.EM_MOVIMENTO && s != EstadoNavegacao.CONCLUIDO);

        Labirinto mapa = navegador.mapa();
        int paredes = EdicaoMapa.contarParedes(mapa);
        resumo.setText(html(mapa.linhas() + " × " + mapa.colunas() + " células · " + paredes + " paredes · "
                + (mapa.linhas() * mapa.colunas() - paredes) + " livres<br>Início (" + mapa.inicio().linha() + ", "
                + mapa.inicio().coluna() + ") · Destino (" + mapa.destino().linha() + ", " + mapa.destino().coluna() + ")"));
        // Recalculado a cada atualização: depois de qualquer edição a região nunca fica velha.
        RegiaoAlcancavel r = mostrarRegiao ? FloodFill.preencher(mapa, navegador.posicaoAtual()) : null;
        textoRegiao.setText(r == null ? " " : html(r.tamanho() + " células livres alcançáveis a partir do personagem. "
                + (r.contem(mapa.destino()) ? "O destino <b>está</b> nessa região."
                        : "<font color=#af2d2d>O destino <b>não está</b> nessa região: não há rota.</font>")));
        grade.mostrar(mapa, navegador.posicaoAtual(), navegador.resultado().orElse(null), mostrarExploracao, r);
    }

    static String milissegundos(long nanos) {
        return String.format(Locale.ROOT, "%.2f ms", nanos / 1_000_000.0).replace('.', ',');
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
            for (String chave : new String[]{"Button", "ToggleButton", "RadioButton", "CheckBox", "Label", "Spinner"}) {
                UIManager.put(chave + ".font", Tema.fonte(Font.PLAIN, 12));
            }
            new JanelaPrincipal().setVisible(true);
        });
    }
}
