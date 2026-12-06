package br.edu.unb.mazerunner.busca;

import br.edu.unb.mazerunner.modelo.Posicao;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/** Caminho e ordem de processamento imutáveis. Não inclui a animação no tempo. */
public record ResultadoBusca(String algoritmo, Posicao origem, Posicao destino,
        boolean encontrou, List<Posicao> caminho, List<Posicao> ordemExploracao, long tempoNanos) {

    public ResultadoBusca {
        Objects.requireNonNull(algoritmo, "Nome do algoritmo obrigatório.");
        Objects.requireNonNull(origem, "Origem obrigatória.");
        Objects.requireNonNull(destino, "Destino obrigatório.");
        caminho = List.copyOf(caminho);
        ordemExploracao = List.copyOf(ordemExploracao);
        if (algoritmo.isBlank() || tempoNanos < 0) throw new IllegalArgumentException("Metadados inválidos.");
        if (new HashSet<>(ordemExploracao).size() != ordemExploracao.size()) {
            throw new IllegalArgumentException("A ordem de exploração não pode repetir vértices.");
        }
        if (encontrou) {
            if (caminho.isEmpty() || !caminho.get(0).equals(origem)
                    || !caminho.get(caminho.size() - 1).equals(destino)) {
                throw new IllegalArgumentException("O caminho precisa começar na origem e terminar no destino.");
            }
        } else if (!caminho.isEmpty()) {
            throw new IllegalArgumentException("Uma busca sem solução deve retornar caminho vazio.");
        }
    }

    /** -1 significa que não há rota; zero significa origem igual ao destino. */
    public int passos() { return encontrou ? caminho.size() - 1 : -1; }
    public int verticesExplorados() { return ordemExploracao.size(); }
}
