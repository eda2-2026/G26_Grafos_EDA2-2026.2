package br.edu.unb.mazerunner.busca;

import br.edu.unb.mazerunner.modelo.Labirinto;
import br.edu.unb.mazerunner.modelo.Posicao;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Busca em profundidade iterativa (pilha explícita, sem recursão).
 *
 * Encontra uma rota quando ela existe, mas não garante a menor: o caminho
 * segue a árvore de descoberta da pilha, que tende a "mergulhar" numa direção
 * antes de voltar. Mesmo contrato e mesmas convenções da BFS:
 * visitado ao entrar na pilha, explorado ao sair dela, vizinhos processados na
 * ordem cima/direita/baixo/esquerda.
 */
public final class BuscaDFS implements Busca {
    @Override public String nome() { return "DFS"; }

    @Override
    public ResultadoBusca buscar(Labirinto labirinto, Posicao origem, Posicao destino) {
        Objects.requireNonNull(labirinto, "Labirinto obrigatório.");
        labirinto.exigirLivre(origem);
        labirinto.exigirLivre(destino);
        long inicioTempo = System.nanoTime();
        boolean[][] visitado = new boolean[labirinto.linhas()][labirinto.colunas()];
        Posicao[][] anterior = new Posicao[labirinto.linhas()][labirinto.colunas()];
        ArrayDeque<Posicao> pilha = new ArrayDeque<>();
        List<Posicao> exploracao = new ArrayList<>();
        pilha.push(origem);
        visitado[origem.linha()][origem.coluna()] = true;
        boolean encontrou = false;

        while (!pilha.isEmpty()) {
            Posicao atual = pilha.pop();
            exploracao.add(atual);
            if (atual.equals(destino)) {
                encontrou = true;
                break;
            }
            List<Posicao> vizinhos = labirinto.vizinhos(atual);
            // Pilha é LIFO: empilhar ao contrário faz "cima" sair primeiro.
            for (int i = vizinhos.size() - 1; i >= 0; i--) {
                Posicao vizinha = vizinhos.get(i);
                if (!visitado[vizinha.linha()][vizinha.coluna()]) {
                    visitado[vizinha.linha()][vizinha.coluna()] = true;
                    anterior[vizinha.linha()][vizinha.coluna()] = atual;
                    pilha.push(vizinha);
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
