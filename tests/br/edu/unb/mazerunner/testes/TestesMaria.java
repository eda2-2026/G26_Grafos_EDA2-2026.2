package br.edu.unb.mazerunner.testes;

import br.edu.unb.mazerunner.analise.*;
import br.edu.unb.mazerunner.busca.*;
import br.edu.unb.mazerunner.edicao.*;
import br.edu.unb.mazerunner.modelo.*;
import br.edu.unb.mazerunner.navegacao.*;
import br.edu.unb.mazerunner.persistencia.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Testes da parte de Maria Laura, sem bibliotecas externas; falhas encerram com código 1. */
public final class TestesMaria {
    private static int aprovados;
    private static int mapasAleatorios;
    private static Posicao p(int linha, int coluna) { return new Posicao(linha, coluna); }
    private static void verificar(boolean ok, String mensagem) {
        if (!ok) throw new AssertionError(mensagem);
    }
    private static void igual(Object esperado, Object atual) {
        verificar(Objects.equals(esperado, atual), "Esperado " + esperado + "; obtido " + atual);
    }
    private static void falha(Class<? extends Throwable> tipo, Runnable acao) {
        try { acao.run(); }
        catch (Throwable t) {
            if (tipo.isInstance(t)) return;
            throw new AssertionError("Exceção inesperada: " + t, t);
        }
        throw new AssertionError("Era esperada " + tipo.getSimpleName());
    }
    private static void teste(String nome, Runnable acao) {
        try { acao.run(); aprovados++; System.out.println("OK  " + nome); }
        catch (Throwable t) { throw new AssertionError("FALHOU: " + nome, t); }
    }
    private static ResultadoBusca dfs(Labirinto mapa) {
        return new BuscaDFS().buscar(mapa, mapa.inicio(), mapa.destino());
    }
    private static ResultadoBusca bfs(Labirinto mapa, Posicao origem, Posicao destino) {
        return new BuscaBFS().buscar(mapa, origem, destino);
    }
    /** Mesmas verificações estruturais usadas para a BFS. */
    private static void validarRota(Labirinto mapa, ResultadoBusca r) {
        igual(r.ordemExploracao().size(), new HashSet<>(r.ordemExploracao()).size());
        for (Posicao posicao : r.ordemExploracao()) verificar(mapa.livre(posicao), "Explorou parede");
        if (!r.encontrou()) { igual(-1, r.passos()); verificar(r.caminho().isEmpty(), "Caminho indevido"); return; }
        igual(r.origem(), r.caminho().get(0)); igual(r.destino(), r.caminho().get(r.caminho().size() - 1));
        igual(r.caminho().size(), new HashSet<>(r.caminho()).size());
        for (int i = 0; i < r.caminho().size(); i++) {
            verificar(mapa.livre(r.caminho().get(i)), "Rota atravessa parede");
            if (i > 0) igual(1, r.caminho().get(i - 1).distanciaManhattan(r.caminho().get(i)));
        }
    }
    private static Labirinto aleatorio(Random rng, int linhas, int colunas, double densidade) {
        Labirinto m = new Labirinto(linhas, colunas);
        for (int l = 0; l < linhas; l++) for (int c = 0; c < colunas; c++) {
            Posicao q = p(l, c);
            if (!q.equals(m.inicio()) && !q.equals(m.destino()) && rng.nextDouble() < densidade) m.definirParede(q, true);
        }
        return m;
    }

    private static void mesmoMapa(Labirinto a, Labirinto b) {
        igual(a.linhas(), b.linhas()); igual(a.colunas(), b.colunas());
        igual(a.inicio(), b.inicio()); igual(a.destino(), b.destino());
        for (int l = 0; l < a.linhas(); l++) for (int c = 0; c < a.colunas(); c++)
            igual(a.ehParede(p(l, c)), b.ehParede(p(l, c)));
    }
    private interface Acao { void executar() throws Exception; }
    /** Como falha(), para métodos com exceções verificadas; devolve a exceção para conferir a mensagem. */
    private static <T extends Throwable> T lanca(Class<T> tipo, Acao acao) {
        try { acao.executar(); }
        catch (Throwable t) {
            if (tipo.isInstance(t)) return tipo.cast(t);
            throw new AssertionError("Exceção inesperada: " + t, t);
        }
        throw new AssertionError("Era esperada " + tipo.getSimpleName());
    }
    private static Labirinto ler(String texto) {
        try { return ArquivoMapa.interpretar(texto); }
        catch (ArquivoMapaException e) { throw new AssertionError("Arquivo válido recusado: " + e.getMessage(), e); }
    }
    private static String invalido(String texto) {
        return lanca(ArquivoMapaException.class, () -> ArquivoMapa.interpretar(texto)).getMessage();
    }
    private static Path pastaTemporaria() {
        try { return Files.createTempDirectory("maze-testes"); }
        catch (IOException e) { throw new AssertionError(e); }
    }
    private static void apagar(Path pasta) throws IOException {
        try (var arquivos = Files.list(pasta)) { for (Path q : arquivos.toList()) Files.delete(q); }
        Files.delete(pasta);
    }

    private static int livres(Labirinto m) {
        return m.linhas() * m.colunas() - EdicaoMapa.contarParedes(m);
    }

    private static void edicao() {
        teste("Redimensionar para maior mantém paredes e marcadores", () -> {
            Labirinto m = new Labirinto(3, 3); m.definirInicio(p(1, 0)); m.definirDestino(p(2, 1)); m.definirParede(p(0, 2), true);
            Labirinto g = EdicaoMapa.redimensionar(m, 6, 8);
            igual(6, g.linhas()); igual(8, g.colunas()); igual(p(1, 0), g.inicio()); igual(p(2, 1), g.destino());
            verificar(g.ehParede(p(0, 2)), "Perdeu parede"); verificar(g.livre(p(5, 7)), "Área nova deveria ser livre");
            igual(1, EdicaoMapa.contarParedes(g));
        });
        teste("Redimensionar para menor recorta e traz marcadores para dentro", () -> {
            Labirinto m = new Labirinto(10, 10);
            m.definirParede(p(3, 3), true); m.definirParede(p(4, 4), true); m.definirParede(p(1, 2), true);
            Labirinto r = EdicaoMapa.redimensionar(m, 4, 4);
            igual(p(0, 0), r.inicio()); igual(p(3, 3), r.destino());
            verificar(r.livre(p(3, 3)), "Parede ficou sob o destino"); verificar(r.ehParede(p(1, 2)), "Perdeu parede interna");
            igual(15, livres(r));
        });
        teste("Grade 1x1 e uma linha: início e destino podem coincidir", () -> {
            Labirinto um = EdicaoMapa.redimensionar(new Labirinto(5, 5), 1, 1);
            igual(um.inicio(), um.destino()); igual(1, livres(um));
            Labirinto linha = EdicaoMapa.redimensionar(new Labirinto(5, 5), 1, 5);
            igual(p(0, 0), linha.inicio()); igual(p(0, 4), linha.destino());
        });
        teste("Redimensionar valida dimensões e não altera o original", () -> {
            Labirinto m = new Labirinto(4, 4); m.definirParede(p(1, 1), true);
            falha(IllegalArgumentException.class, () -> EdicaoMapa.redimensionar(m, 0, 4));
            falha(IllegalArgumentException.class, () -> EdicaoMapa.redimensionar(m, 4, 201));
            falha(NullPointerException.class, () -> EdicaoMapa.redimensionar(null, 4, 4));
            EdicaoMapa.redimensionar(m, 2, 2); EdicaoMapa.redimensionar(m, 9, 9);
            igual(4, m.linhas()); verificar(m.ehParede(p(1, 1)), "Original alterado"); igual(p(3, 3), m.destino());
        });
        teste("Limpar paredes mantém dimensões e marcadores", () -> {
            Labirinto m = new Labirinto(5, 7); m.definirInicio(p(2, 1)); m.definirDestino(p(4, 6));
            for (int l = 0; l < 5; l++) m.definirParede(p(l, 3), true);
            Labirinto vazio = EdicaoMapa.semParedes(m);
            igual(p(2, 1), vazio.inicio()); igual(p(4, 6), vazio.destino()); igual(35, livres(vazio));
            igual(5, EdicaoMapa.contarParedes(m));
        });
        teste("Grade máxima 200x200 pode ser criada e redimensionada", () -> {
            Labirinto g = EdicaoMapa.redimensionar(new Labirinto(13, 21), 200, 200);
            igual(p(12, 20), g.destino()); igual(40000, livres(g));
            igual(p(0, 0), EdicaoMapa.redimensionar(g, 1, 1).destino());
        });
    }

    private static void dfs() {
        teste("DFS: nome, origem e destino seguem o contrato", () -> {
            Labirinto m = new Labirinto(4, 5); ResultadoBusca r = dfs(m);
            igual("DFS", new BuscaDFS().nome()); igual("DFS", r.algoritmo());
            igual(m.inicio(), r.origem()); igual(m.destino(), r.destino()); verificar(r.encontrou(), "Não encontrou");
            verificar(r.tempoNanos() >= 0, "Tempo negativo"); validarRota(m, r);
        });
        teste("DFS explora primeiro para cima e é determinística", () -> {
            Labirinto m = new Labirinto(3, 3);
            ResultadoBusca r = new BuscaDFS().buscar(m, p(1, 1), p(2, 2));
            igual(List.of(p(1,1), p(0,1), p(0,2), p(0,0), p(1,2), p(2,2)), r.ordemExploracao());
            igual(List.of(p(1,1), p(1,2), p(2,2)), r.caminho());
            igual(r.ordemExploracao(), new BuscaDFS().buscar(m, p(1, 1), p(2, 2)).ordemExploracao());
        });
        teste("DFS encontra rota possível, mas não necessariamente mínima", () -> {
            Labirinto m = new Labirinto(3, 3);
            ResultadoBusca d = new BuscaDFS().buscar(m, p(2, 0), p(2, 2));
            ResultadoBusca b = bfs(m, p(2, 0), p(2, 2));
            igual(2, b.passos()); igual(6, d.passos()); validarRota(m, d);
            igual(List.of(p(2,0), p(1,0), p(0,0), p(0,1), p(0,2), p(1,2), p(2,2)), d.caminho());
        });
        teste("DFS contorna paredes no desvio obrigatório", () -> {
            Labirinto m = new Labirinto(5, 5); m.definirInicio(p(2, 0)); m.definirDestino(p(2, 4));
            for (int i = 0; i < 4; i++) m.definirParede(p(i, 2), true);
            ResultadoBusca r = dfs(m); verificar(r.encontrou(), "Não achou o desvio");
            verificar(r.caminho().contains(p(4, 2)), "Não passou pela única abertura"); validarRota(m, r);
        });
        teste("DFS sem rota explora toda a região alcançável", () -> {
            Labirinto m = new Labirinto(3, 4);
            for (int l = 0; l < 3; l++) m.definirParede(p(l, 2), true);
            ResultadoBusca r = dfs(m);
            verificar(!r.encontrou(), "Atravessou parede"); igual(-1, r.passos()); verificar(r.caminho().isEmpty(), "Caminho indevido");
            igual(Set.of(p(0,0), p(0,1), p(1,0), p(1,1), p(2,0), p(2,1)), new HashSet<>(r.ordemExploracao()));
        });
        teste("DFS sem diagonais e com origem igual ao destino", () -> {
            Labirinto m = new Labirinto(2, 2); m.definirParede(p(0, 1), true); m.definirParede(p(1, 0), true);
            ResultadoBusca r = dfs(m); verificar(!r.encontrou(), "Atravessou diagonal"); igual(1, r.verticesExplorados());
            ResultadoBusca um = dfs(new Labirinto(1, 1)); igual(0, um.passos()); igual(List.of(p(0, 0)), um.caminho());
            igual(0, new BuscaDFS().buscar(new Labirinto(3, 3), p(1, 1), p(1, 1)).passos());
        });
        teste("DFS rejeita origem/destino inválidos e não altera o mapa", () -> {
            Labirinto m = new Labirinto(3, 3); m.definirParede(p(1, 1), true);
            falha(IllegalArgumentException.class, () -> new BuscaDFS().buscar(m, p(1, 1), m.destino()));
            falha(IllegalArgumentException.class, () -> new BuscaDFS().buscar(m, m.inicio(), p(3, 0)));
            falha(NullPointerException.class, () -> new BuscaDFS().buscar(null, p(0, 0), p(1, 1)));
            falha(NullPointerException.class, () -> new BuscaDFS().buscar(m, null, p(1, 1)));
            dfs(m); igual(p(0, 0), m.inicio()); igual(p(2, 2), m.destino()); verificar(m.ehParede(p(1, 1)), "Mudou parede");
        });
        teste("DFS em 200x200 termina sem recursão e sem repetições", () -> {
            Labirinto m = new Labirinto(200, 200); ResultadoBusca r = dfs(m);
            verificar(r.encontrou(), "Não encontrou"); verificar(r.passos() >= 398, "Menor que o mínimo possível");
            validarRota(m, r);
            Labirinto fechado = new Labirinto(200, 200); fechado.definirParede(p(199, 198), true); fechado.definirParede(p(198, 199), true);
            ResultadoBusca semRota = dfs(fechado); verificar(!semRota.encontrou(), "Atravessou parede");
            igual(40000 - 3, semRota.verticesExplorados());
        });
        teste("DFS concorda com a BFS sobre existência de rota (mapas aleatórios)", () -> {
            Random rng = new Random(2026);
            for (int caso = 0; caso < 300; caso++) {
                Labirinto m = aleatorio(rng, 2 + rng.nextInt(10), 2 + rng.nextInt(10), 0.35);
                ResultadoBusca d = dfs(m), b = bfs(m, m.inicio(), m.destino());
                igual(b.encontrou(), d.encontrou()); validarRota(m, d);
                if (d.encontrou()) verificar(d.passos() >= b.passos(), "DFS menor que o mínimo da BFS");
                else igual(new HashSet<>(b.ordemExploracao()), new HashSet<>(d.ordemExploracao()));
                mapasAleatorios++;
            }
        });
        teste("Navegador usa a DFS por trocarBusca e chega ao destino", () -> {
            Navegador n = new Navegador(new Labirinto(3, 3)); n.definirInicio(p(2, 0)); n.definirDestino(p(2, 2));
            n.calcularRota(); igual("BFS", n.algoritmo()); igual(2, n.metricas().passosPlanejados());
            n.trocarBusca(new BuscaDFS()); igual("DFS", n.algoritmo());
            igual(EstadoNavegacao.ROTA_INVALIDADA, n.estado()); verificar(n.resultado().isEmpty(), "Manteve rota da BFS");
            n.continuar(); igual(6, n.metricas().passosPlanejados());
            int limite = 100; while (n.estado() == EstadoNavegacao.EM_MOVIMENTO && limite-- > 0) n.avancar();
            igual(p(2, 2), n.posicaoAtual()); igual(6, n.metricas().passosPercorridos()); igual(EstadoNavegacao.CONCLUIDO, n.estado());
        });
        teste("Trocar BFS↔DFS no meio do caminho preserva a posição", () -> {
            Navegador n = new Navegador(new Labirinto(4, 4), new BuscaDFS()); n.passoManual(); n.passoManual();
            Posicao atual = n.posicaoAtual(); n.trocarBusca(new BuscaBFS());
            igual(atual, n.posicaoAtual()); igual(2, n.metricas().passosPercorridos());
            n.continuar(); igual(atual, n.resultado().orElseThrow().origem());
            igual(atual.distanciaManhattan(p(3, 3)), n.metricas().passosPlanejados());
        });
    }

    private static void floodFill() {
        teste("Flood fill em grade livre marca todas as células, a partir da semente", () -> {
            RegiaoAlcancavel r = FloodFill.preencher(new Labirinto(4, 6), p(2, 3));
            igual(24, r.tamanho()); igual(p(2, 3), r.semente()); igual(p(2, 3), r.celulas().get(0));
            igual(24, new HashSet<>(r.celulas()).size());
        });
        teste("Flood fill com regiões separadas para nas paredes", () -> {
            Labirinto m = new Labirinto(3, 5);
            for (int l = 0; l < 3; l++) m.definirParede(p(l, 2), true);
            RegiaoAlcancavel esquerda = FloodFill.preencher(m, p(0, 0)), direita = FloodFill.preencher(m, p(2, 4));
            igual(6, esquerda.tamanho()); igual(6, direita.tamanho());
            verificar(esquerda.contem(p(2, 1)) && !esquerda.contem(p(0, 3)), "Atravessou a parede");
            verificar(!esquerda.contem(p(1, 2)), "Incluiu parede");
            verificar(!esquerda.contem(m.destino()) && direita.contem(m.destino()), "Destino na região errada");
            verificar(!esquerda.contem(p(-1, 0)) && !esquerda.contem(p(0, 9)) && !esquerda.contem(null), "Fora da grade");
        });
        teste("Flood fill não atravessa diagonais", () -> {
            Labirinto m = new Labirinto(2, 2); m.definirParede(p(0, 1), true); m.definirParede(p(1, 0), true);
            RegiaoAlcancavel r = FloodFill.preencher(m, p(0, 0));
            igual(1, r.tamanho()); verificar(!r.contem(p(1, 1)), "Atravessou diagonal");
        });
        teste("Flood fill não muda paredes nem posições", () -> {
            Labirinto m = new Labirinto(4, 4); m.definirParede(p(1, 1), true); m.definirDestino(p(3, 0));
            FloodFill.preencher(m, p(0, 0));
            verificar(m.ehParede(p(1, 1)), "Removeu parede"); igual(1, EdicaoMapa.contarParedes(m));
            igual(p(0, 0), m.inicio()); igual(p(3, 0), m.destino());
            Navegador n = new Navegador(new Labirinto(3, 3)); n.passoManual();
            Posicao atual = n.posicaoAtual(); FloodFill.preencher(n.mapa(), atual); igual(atual, n.posicaoAtual());
        });
        teste("Flood fill rejeita semente inválida e protege a lista", () -> {
            Labirinto m = new Labirinto(3, 3); m.definirParede(p(1, 1), true);
            falha(IllegalArgumentException.class, () -> FloodFill.preencher(m, p(1, 1)));
            falha(IllegalArgumentException.class, () -> FloodFill.preencher(m, p(5, 5)));
            falha(NullPointerException.class, () -> FloodFill.preencher(null, p(0, 0)));
            falha(UnsupportedOperationException.class, () -> FloodFill.preencher(m, p(0, 0)).celulas().clear());
        });
        teste("Região calculada no snapshot muda só quando é recalculada após edição", () -> {
            Navegador n = new Navegador(new Labirinto(3, 3));
            RegiaoAlcancavel antes = FloodFill.preencher(n.mapa(), n.posicaoAtual());
            n.definirParede(p(0, 1), true); n.definirParede(p(1, 0), true);
            igual(9, antes.tamanho()); igual(1, FloodFill.preencher(n.mapa(), n.posicaoAtual()).tamanho());
        });
        teste("Flood fill marca exatamente o que a BFS alcança (mapas aleatórios)", () -> {
            Random rng = new Random(77);
            for (int caso = 0; caso < 60; caso++) {
                Labirinto m = aleatorio(rng, 2 + rng.nextInt(7), 2 + rng.nextInt(7), 0.4);
                RegiaoAlcancavel r = FloodFill.preencher(m, m.inicio());
                for (int l = 0; l < m.linhas(); l++) for (int c = 0; c < m.colunas(); c++) {
                    Posicao q = p(l, c);
                    boolean alcanca = m.livre(q) && bfs(m, m.inicio(), q).encontrou();
                    igual(alcanca, r.contem(q));
                }
                igual(bfs(m, m.inicio(), m.destino()).encontrou(), r.contem(m.destino()));
                mapasAleatorios++;
            }
        });
        teste("Flood fill em 200x200 termina sem recursão", () -> {
            Labirinto m = new Labirinto(200, 200);
            for (int l = 0; l < 199; l++) m.definirParede(p(l, 100), true);
            igual(40000 - 199, FloodFill.preencher(m, p(0, 0)).tamanho());
            m.definirParede(p(199, 100), true);
            RegiaoAlcancavel esquerda = FloodFill.preencher(m, p(0, 0));
            igual(200 * 100, esquerda.tamanho()); verificar(!esquerda.contem(m.destino()), "Destino deveria estar isolado");
        });
    }

    private static final String PEQUENO = "MAZERUNNER 1\ndimensoes 3 4\ninicio 0 0\ndestino 2 3\n..#.\n..#.\n....\n";

    private static void arquivos() {
        teste("Arquivo: formato exato e leitura do mesmo texto", () -> {
            Labirinto m = new Labirinto(3, 4); m.definirParede(p(0, 2), true); m.definirParede(p(1, 2), true);
            igual(PEQUENO, ArquivoMapa.formatar(m)); mesmoMapa(m, ler(PEQUENO));
        });
        teste("Ida e volta preserva dimensões, paredes e posições (aleatórios e 200x200)", () -> {
            Random rng = new Random(11);
            for (int caso = 0; caso < 40; caso++) {
                Labirinto m = aleatorio(rng, 1 + rng.nextInt(30), 1 + rng.nextInt(30), 0.3);
                mesmoMapa(m, ler(ArquivoMapa.formatar(m)));
            }
            Labirinto grande = aleatorio(rng, 200, 200, 0.3); mesmoMapa(grande, ler(ArquivoMapa.formatar(grande)));
        });
        teste("Ida e volta com início igual ao destino e paredes nos cantos", () -> {
            Labirinto m = new Labirinto(4, 4); m.definirInicio(p(2, 1)); m.definirDestino(p(2, 1));
            m.definirParede(p(0, 0), true); m.definirParede(p(3, 3), true);
            mesmoMapa(m, ler(ArquivoMapa.formatar(m)));
        });
        teste("Aceita CRLF, BOM, espaços no fim e linhas vazias no final", () -> {
            mesmoMapa(ler(PEQUENO), ler("\uFEFF" + PEQUENO.replace("\n", "  \r\n") + "\r\n\r\n"));
        });
        teste("Conteúdo inválido: cabeçalho, versão e linhas de configuração", () -> {
            verificar(invalido("").contains("vazio"), "Vazio aceito");
            verificar(invalido("labirinto\n").startsWith("Linha 1"), "Sem número da linha");
            verificar(invalido(PEQUENO.replace("MAZERUNNER 1", "MAZERUNNER 2")).contains("versão"), "Versão aceita");
            invalido("MAZERUNNER 1\n");
            invalido(PEQUENO.replace("dimensoes 3 4", "dimensoes 3"));
            invalido(PEQUENO.replace("dimensoes 3 4", "tamanho 3 4"));
            invalido(PEQUENO.replace("inicio 0 0", "inicio a b"));
            invalido(PEQUENO.replace("destino 2 3", "destino 99999999999 3"));
        });
        teste("Conteúdo inválido: dimensões fora de 1 a 200, recusadas antes de alocar", () -> {
            for (String d : new String[]{"0 4", "3 0", "-1 4", "201 4", "3 201", "2147483647 2147483647"})
                verificar(invalido(PEQUENO.replace("dimensoes 3 4", "dimensoes " + d)).startsWith("Linha 2"), "Dimensão " + d);
        });
        teste("Conteúdo inválido: grade incompleta, excedente, largura errada e símbolo", () -> {
            invalido(PEQUENO.replace("....\n", ""));
            invalido(PEQUENO + "....\n");
            verificar(invalido(PEQUENO.replace("..#.\n....", "..#.\n...")).startsWith("Linha 7"), "Linha errada");
            verificar(invalido(PEQUENO.replace("....\n", "..S.\n")).contains("'S'"), "Símbolo aceito");
        });
        teste("Conteúdo inválido: início/destino fora da grade ou sobre parede", () -> {
            verificar(invalido(PEQUENO.replace("inicio 0 0", "inicio 3 0")).contains("fora"), "Início fora aceito");
            verificar(invalido(PEQUENO.replace("inicio 0 0", "inicio -1 0")).contains("fora"), "Início negativo aceito");
            verificar(invalido(PEQUENO.replace("destino 2 3", "destino 0 2")).contains("parede"), "Destino em parede aceito");
        });
        teste("Salvar e carregar em disco; recusa inexistente, grande demais e UTF-8 inválido", () -> {
            try {
                Path pasta = pastaTemporaria(), arquivo = pasta.resolve("mapa teste.maze");
                Labirinto m = aleatorio(new Random(5), 13, 21, 0.25);
                ArquivoMapa.salvar(m, arquivo); mesmoMapa(m, ArquivoMapa.carregar(arquivo));
                Labirinto outro = new Labirinto(2, 2); ArquivoMapa.salvar(outro, arquivo); mesmoMapa(outro, ArquivoMapa.carregar(arquivo));
                lanca(NoSuchFileException.class, () -> ArquivoMapa.carregar(pasta.resolve("nao-existe.maze")));
                Path grande = Files.write(pasta.resolve("grande.maze"), new byte[(int) ArquivoMapa.TAMANHO_MAXIMO_BYTES + 1]);
                verificar(lanca(ArquivoMapaException.class, () -> ArquivoMapa.carregar(grande)).getMessage().contains("grande"), "Tamanho");
                Path binario = Files.write(pasta.resolve("binario.maze"), new byte[]{(byte) 0xC3, (byte) 0x28, 10});
                verificar(lanca(ArquivoMapaException.class, () -> ArquivoMapa.carregar(binario)).getMessage().contains("UTF-8"), "UTF-8");
                apagar(pasta);
            } catch (IOException | ArquivoMapaException e) { throw new AssertionError(e); }
        });
        teste("Erro de leitura preserva o mapa aberto; arquivo válido substitui e reinicia na origem", () -> {
            try {
                Path pasta = pastaTemporaria(), ruim = pasta.resolve("ruim.maze"), bom = pasta.resolve("bom.maze");
                Files.writeString(ruim, PEQUENO.replace("....\n", "..x.\n"));
                Files.writeString(bom, PEQUENO);
                Navegador n = new Navegador(new Labirinto(5, 5)); n.definirParede(p(2, 2), true); n.calcularRota(); n.passoManual();
                Posicao atual = n.posicaoAtual(); Labirinto antes = n.mapa(); EstadoNavegacao estadoAntes = n.estado();
                // Mesma ordem da janela: carregar (validar) primeiro, substituir só se deu certo.
                lanca(ArquivoMapaException.class, () -> n.substituirLabirinto(ArquivoMapa.carregar(ruim)));
                mesmoMapa(antes, n.mapa()); igual(atual, n.posicaoAtual()); igual(estadoAntes, n.estado());
                n.substituirLabirinto(ArquivoMapa.carregar(bom));
                igual(4, n.mapa().colunas()); igual(p(0, 0), n.posicaoAtual()); igual(0, n.metricas().passosPercorridos());
                n.continuar(); igual(5, n.metricas().passosPlanejados());
                apagar(pasta);
            } catch (IOException | ArquivoMapaException e) { throw new AssertionError(e); }
        });
        teste("Os três mapas de exemplo: rotas alternativas, sem solução e regiões isoladas", () -> {
            try {
                Labirinto rotas = ArquivoMapa.carregar(Path.of("mapas", "rotas-alternativas.maze"));
                ResultadoBusca b = bfs(rotas, rotas.inicio(), rotas.destino()), d = dfs(rotas);
                verificar(b.encontrou() && d.passos() > b.passos(), "Deveria haver rota mínima e uma rota DFS mais longa");
                Labirinto semSolucao = ArquivoMapa.carregar(Path.of("mapas", "sem-solucao.maze"));
                verificar(!dfs(semSolucao).encontrou(), "Sem solução tem rota");
                verificar(!FloodFill.preencher(semSolucao, semSolucao.inicio()).contem(semSolucao.destino()), "Destino alcançável");
                Labirinto isoladas = ArquivoMapa.carregar(Path.of("mapas", "regioes-isoladas.maze"));
                RegiaoAlcancavel r = FloodFill.preencher(isoladas, isoladas.inicio());
                verificar(r.contem(isoladas.destino()), "Regiões isoladas deveria ter rota");
                verificar(r.tamanho() < livres(isoladas), "Deveria haver células livres fora da região");
            } catch (IOException | ArquivoMapaException e) {
                throw new AssertionError("Rode os testes a partir da pasta do projeto (onde fica mapas/).", e);
            }
        });
    }

    public static void main(String[] args) {
        edicao(); dfs(); floodFill(); arquivos();
        System.out.println("\nAPROVADOS: " + aprovados + " testes de Maria. Mapas aleatórios comparados com a BFS: " + mapasAleatorios + ".");
    }
}
