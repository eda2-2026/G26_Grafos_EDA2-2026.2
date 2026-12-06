package br.edu.unb.mazerunner.busca;

import br.edu.unb.mazerunner.modelo.Labirinto;
import br.edu.unb.mazerunner.modelo.Posicao;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Busca em largura: menor número de passos em um grafo sem pesos. */
public final class BuscaBFS implements Busca {
    @Override public String nome() { return "BFS"; }

    @Override
    public ResultadoBusca buscar(Labirinto labirinto, Posicao origem, Posicao destino) {
        Objects.requireNonNull(labirinto, "Labirinto obrigatório.");
        labirinto.exigirLivre(origem);
        labirinto.exigirLivre(destino);
        long inicioTempo = System.nanoTime();
        boolean[][] visitado = new boolean[labirinto.linhas()][labirinto.colunas()];
        Posicao[][] anterior = new Posicao[labirinto.linhas()][labirinto.colunas()];
        ArrayDeque<Posicao> fila = new ArrayDeque<>();
        List<Posicao> exploracao = new ArrayList<>();
        fila.addLast(origem);
        visitado[origem.linha()][origem.coluna()] = true;
        boolean encontrou = false;

        while (!fila.isEmpty()) {
            Posicao atual = fila.removeFirst();
            exploracao.add(atual);
            if (atual.equals(destino)) {
                encontrou = true;
                break;
            }
            for (Posicao vizinha : labirinto.vizinhos(atual)) {
                if (!visitado[vizinha.linha()][vizinha.coluna()]) {
                    // Marcar ao entrar na fila evita enfileirar o mesmo vértice várias vezes.
                    visitado[vizinha.linha()][vizinha.coluna()] = true;
                    anterior[vizinha.linha()][vizinha.coluna()] = atual;
                    fila.addLast(vizinha);
                }
            }
        }

        List<Posicao> caminho = new ArrayList<>();
        if (encontrou) {
            for (Posicao atual = destino; atual != null; atual = anterior[atual.linha()][atual.coluna()]) {
                caminho.add(atual);
            }
            Collections.reverse(caminho);
        }
        return new ResultadoBusca(nome(), origem, destino, encontrou, caminho, exploracao,
                System.nanoTime() - inicioTempo);
    }
}
