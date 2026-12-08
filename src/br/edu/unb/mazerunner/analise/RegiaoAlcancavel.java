package br.edu.unb.mazerunner.analise;

import br.edu.unb.mazerunner.modelo.Posicao;
import java.util.List;
import java.util.Objects;

/** Resultado imutável do flood fill: as células livres conectadas à semente. */
public final class RegiaoAlcancavel {
    private final Posicao semente;
    private final List<Posicao> celulas;
    private final boolean[][] marcadas;

    RegiaoAlcancavel(Posicao semente, List<Posicao> celulas, boolean[][] marcadas) {
        this.semente = Objects.requireNonNull(semente);
        this.celulas = List.copyOf(celulas);
        this.marcadas = marcadas;
    }

    public Posicao semente() { return semente; }

    /** Células na ordem em que foram marcadas, começando pela semente. */
    public List<Posicao> celulas() { return celulas; }

    public int tamanho() { return celulas.size(); }

    /** Consulta O(1), usada também pelo desenho da grade. */
    public boolean contem(Posicao posicao) {
        return posicao != null && posicao.linha() >= 0 && posicao.linha() < marcadas.length
                && posicao.coluna() >= 0 && posicao.coluna() < marcadas[0].length
                && marcadas[posicao.linha()][posicao.coluna()];
    }
}
