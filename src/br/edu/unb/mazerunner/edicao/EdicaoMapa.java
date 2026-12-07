package br.edu.unb.mazerunner.edicao;

import br.edu.unb.mazerunner.modelo.Labirinto;
import br.edu.unb.mazerunner.modelo.Posicao;
import java.util.Objects;

/** Operações do editor que produzem um mapa novo, sem alterar o recebido. */
public final class EdicaoMapa {
    private EdicaoMapa() { }

    /**
     * Nova grade com as dimensões pedidas, mantendo as paredes da área em comum.
     * Marcadores que ficariam fora são trazidos para a borda mais próxima; se lá
     * houver parede, ela é removida para o marcador continuar livre.
     */
    public static Labirinto redimensionar(Labirinto mapa, int linhas, int colunas) {
        Objects.requireNonNull(mapa, "Labirinto obrigatório.");
        Labirinto novo = new Labirinto(linhas, colunas);
        Posicao inicio = limitar(mapa.inicio(), linhas, colunas);
        Posicao destino = limitar(mapa.destino(), linhas, colunas);
        // Marcadores antes das paredes: os padrões nos cantos não podem conflitar.
        novo.definirInicio(inicio);
        novo.definirDestino(destino);
        for (int l = 0; l < Math.min(linhas, mapa.linhas()); l++) {
            for (int c = 0; c < Math.min(colunas, mapa.colunas()); c++) {
                Posicao p = new Posicao(l, c);
                if (mapa.ehParede(p) && !p.equals(inicio) && !p.equals(destino)) novo.definirParede(p, true);
            }
        }
        return novo;
    }

    /** Mesmas dimensões e marcadores, sem nenhuma parede. */
    public static Labirinto semParedes(Labirinto mapa) {
        Objects.requireNonNull(mapa, "Labirinto obrigatório.");
        Labirinto novo = new Labirinto(mapa.linhas(), mapa.colunas());
        novo.definirInicio(mapa.inicio());
        novo.definirDestino(mapa.destino());
        return novo;
    }

    /** Quantidade de paredes da grade (exibida no editor). */
    public static int contarParedes(Labirinto mapa) {
        Objects.requireNonNull(mapa, "Labirinto obrigatório.");
        int total = 0;
        for (int l = 0; l < mapa.linhas(); l++) {
            for (int c = 0; c < mapa.colunas(); c++) if (mapa.ehParede(new Posicao(l, c))) total++;
        }
        return total;
    }

    private static Posicao limitar(Posicao p, int linhas, int colunas) {
        return new Posicao(Math.min(p.linha(), linhas - 1), Math.min(p.coluna(), colunas - 1));
    }
}
