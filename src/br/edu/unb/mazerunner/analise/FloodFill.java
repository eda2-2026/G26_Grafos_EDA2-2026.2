package br.edu.unb.mazerunner.analise;

import br.edu.unb.mazerunner.modelo.Labirinto;
import br.edu.unb.mazerunner.modelo.Posicao;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Flood fill: marca toda a região livre conectada a uma célula.
 *
 * Reutiliza {@link Labirinto#vizinhos(Posicao)} (cima, direita, baixo, esquerda,
 * só células livres) e uma fila explícita, sem recursão. Cada célula é marcada
 * no máximo uma vez: O(V + E), ou O(linhas × colunas) na grade. Apenas lê o
 * mapa: não muda paredes nem posições. A interface passa o snapshot de
 * {@code navegador.mapa()} e recalcula a região depois de cada edição.
 */
public final class FloodFill {
    private FloodFill() { }

    public static RegiaoAlcancavel preencher(Labirinto mapa, Posicao semente) {
        Objects.requireNonNull(mapa, "Labirinto obrigatório.");
        mapa.exigirLivre(semente);
        boolean[][] marcadas = new boolean[mapa.linhas()][mapa.colunas()];
        List<Posicao> celulas = new ArrayList<>();
        ArrayDeque<Posicao> fila = new ArrayDeque<>();
        marcadas[semente.linha()][semente.coluna()] = true;
        fila.addLast(semente);
        while (!fila.isEmpty()) {
            Posicao atual = fila.removeFirst();
            celulas.add(atual);
            for (Posicao vizinha : mapa.vizinhos(atual)) {
                if (!marcadas[vizinha.linha()][vizinha.coluna()]) {
                    marcadas[vizinha.linha()][vizinha.coluna()] = true;
                    fila.addLast(vizinha);
                }
            }
        }
        return new RegiaoAlcancavel(semente, celulas, marcadas);
    }
}
