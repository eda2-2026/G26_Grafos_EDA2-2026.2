package br.edu.unb.mazerunner.testes;

import br.edu.unb.mazerunner.busca.*;
import br.edu.unb.mazerunner.edicao.*;
import br.edu.unb.mazerunner.modelo.*;
import br.edu.unb.mazerunner.navegacao.*;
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

    public static void main(String[] args) {
        edicao(); dfs();
        System.out.println("\nAPROVADOS: " + aprovados + " testes de Maria. Mapas aleatórios comparados com a BFS: " + mapasAleatorios + ".");
    }
}
