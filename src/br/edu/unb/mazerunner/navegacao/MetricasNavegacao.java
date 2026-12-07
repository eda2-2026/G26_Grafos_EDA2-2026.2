package br.edu.unb.mazerunner.navegacao;

/** passosPlanejados/restantes = -1 quando não existe uma rota válida. */
public record MetricasNavegacao(int passosPercorridos, int passosPlanejados,
        int passosRestantes, int verticesExplorados, long tempoBuscaNanos) { }
