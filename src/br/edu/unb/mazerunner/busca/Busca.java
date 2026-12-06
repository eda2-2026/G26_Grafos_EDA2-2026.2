package br.edu.unb.mazerunner.busca;

import br.edu.unb.mazerunner.modelo.Labirinto;
import br.edu.unb.mazerunner.modelo.Posicao;

/** Contrato para BFS e para a futura DFS, sem dependência de Swing. */
public interface Busca {
    String nome();
    ResultadoBusca buscar(Labirinto labirinto, Posicao origem, Posicao destino);
}
