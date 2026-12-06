package br.edu.unb.mazerunner.modelo;

/** Coordenada imutável, em índices de linha e coluna iniciados em zero. */
public record Posicao(int linha, int coluna) {
    public int distanciaManhattan(Posicao outra) {
        return Math.abs(linha - outra.linha) + Math.abs(coluna - outra.coluna);
    }
}
