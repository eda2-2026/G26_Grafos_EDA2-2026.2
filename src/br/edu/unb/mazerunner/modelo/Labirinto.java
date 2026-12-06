package br.edu.unb.mazerunner.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Grafo não direcionado, sem pesos, representado por uma grade de células. */
public final class Labirinto {
    public static final int MAX_DIMENSAO = 200;
    private static final int[][] DIRECOES = {{-1, 0}, {0, 1}, {1, 0}, {0, -1}};
    private final int linhas;
    private final int colunas;
    private final boolean[][] paredes;
    private Posicao inicio;
    private Posicao destino;

    public Labirinto(int linhas, int colunas) {
        if (linhas < 1 || colunas < 1 || linhas > MAX_DIMENSAO || colunas > MAX_DIMENSAO) {
            throw new IllegalArgumentException("Dimensões devem estar entre 1 e " + MAX_DIMENSAO + ".");
        }
        this.linhas = linhas;
        this.colunas = colunas;
        paredes = new boolean[linhas][colunas];
        inicio = new Posicao(0, 0);
        destino = new Posicao(linhas - 1, colunas - 1);
    }

    public int linhas() { return linhas; }
    public int colunas() { return colunas; }
    public Posicao inicio() { return inicio; }
    public Posicao destino() { return destino; }

    public boolean contem(Posicao posicao) {
        return posicao != null && posicao.linha() >= 0 && posicao.linha() < linhas
                && posicao.coluna() >= 0 && posicao.coluna() < colunas;
    }

    public boolean ehParede(Posicao posicao) {
        exigirDentro(posicao);
        return paredes[posicao.linha()][posicao.coluna()];
    }

    public boolean livre(Posicao posicao) {
        return contem(posicao) && !paredes[posicao.linha()][posicao.coluna()];
    }

    public void exigirLivre(Posicao posicao) {
        exigirDentro(posicao);
        if (!livre(posicao)) throw new IllegalArgumentException("A posição está em uma parede.");
    }

    private void exigirDentro(Posicao posicao) {
        Objects.requireNonNull(posicao, "Posição obrigatória.");
        if (!contem(posicao)) throw new IllegalArgumentException("Posição fora do labirinto: " + posicao);
    }

    public void definirInicio(Posicao posicao) {
        exigirLivre(posicao);
        inicio = posicao;
    }

    public void definirDestino(Posicao posicao) {
        exigirLivre(posicao);
        destino = posicao;
    }

    public void definirParede(Posicao posicao, boolean parede) {
        exigirDentro(posicao);
        if (parede && (posicao.equals(inicio) || posicao.equals(destino))) {
            throw new IllegalArgumentException("Não é permitido bloquear início ou destino.");
        }
        paredes[posicao.linha()][posicao.coluna()] = parede;
    }

    /** Ordem determinística: cima, direita, baixo e esquerda. Sem diagonais. */
    public List<Posicao> vizinhos(Posicao posicao) {
        exigirLivre(posicao);
        List<Posicao> resultado = new ArrayList<>(4);
        for (int[] direcao : DIRECOES) {
            Posicao vizinha = new Posicao(posicao.linha() + direcao[0], posicao.coluna() + direcao[1]);
            if (livre(vizinha)) resultado.add(vizinha);
        }
        return List.copyOf(resultado);
    }

    /** Cópia profunda: editar a cópia não altera o original. */
    public Labirinto copia() {
        Labirinto copia = new Labirinto(linhas, colunas);
        for (int linha = 0; linha < linhas; linha++) {
            System.arraycopy(paredes[linha], 0, copia.paredes[linha], 0, colunas);
        }
        copia.inicio = inicio;
        copia.destino = destino;
        return copia;
    }
}
