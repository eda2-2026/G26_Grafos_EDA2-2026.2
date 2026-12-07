package br.edu.unb.mazerunner.navegacao;

import br.edu.unb.mazerunner.busca.Busca;
import br.edu.unb.mazerunner.busca.BuscaBFS;
import br.edu.unb.mazerunner.busca.ResultadoBusca;
import br.edu.unb.mazerunner.modelo.Labirinto;
import br.edu.unb.mazerunner.modelo.Posicao;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;

/**
 * Controlador independente da interface. Todas as edições passam por ele para
 * impedir uso de rota desatualizada. Usar em uma única thread (na prévia, a EDT).
 */
public final class Navegador {
    private Labirinto labirinto;
    private Busca busca;
    private Posicao posicaoAtual;
    private EstadoNavegacao estado;
    private ResultadoBusca resultado;
    private int indiceRota;
    private int passosPercorridos;

    public Navegador(Labirinto labirinto) { this(labirinto, new BuscaBFS()); }

    public Navegador(Labirinto labirinto, Busca busca) {
        this.busca = Objects.requireNonNull(busca, "Busca obrigatória.");
        substituirLabirinto(labirinto);
    }

    /** Snapshot: a interface pode ler ou editar a cópia sem corromper a navegação. */
    public Labirinto mapa() { return labirinto.copia(); }
    public Posicao posicaoAtual() { return posicaoAtual; }
    public EstadoNavegacao estado() { return estado; }
    public String algoritmo() { return busca.nome(); }
    public Optional<ResultadoBusca> resultado() { return Optional.ofNullable(resultado); }

    public void substituirLabirinto(Labirinto novo) {
        Labirinto copia = Objects.requireNonNull(novo, "Labirinto obrigatório.").copia();
        labirinto = copia;
        reiniciar();
    }

    public void trocarBusca(Busca nova) {
        Objects.requireNonNull(nova, "Busca obrigatória.");
        if (busca == nova) return;
        busca = nova;
        invalidarRota();
    }

    public ResultadoBusca calcularRota() {
        if (estado == EstadoNavegacao.EM_MOVIMENTO) estado = EstadoNavegacao.PAUSADO;
        // A estratégia recebe uma cópia, não podendo alterar o mapa em uso.
        ResultadoBusca novo = busca.buscar(labirinto.copia(), posicaoAtual, labirinto.destino());
        validarResultado(novo);
        resultado = novo;
        indiceRota = 0;
        estado = !novo.encontrou() ? EstadoNavegacao.SEM_ROTA
                : novo.passos() == 0 ? EstadoNavegacao.CONCLUIDO : EstadoNavegacao.ROTA_CALCULADA;
        return novo;
    }

    /** Calcula quando necessário; continuar após uma edição usa a posição atual. */
    public void continuar() {
        if (resultado == null || !resultado.encontrou()) calcularRota();
        if (resultado.encontrou() && indiceRota < resultado.caminho().size() - 1) {
            estado = EstadoNavegacao.EM_MOVIMENTO;
        }
    }

    public void pausar() {
        if (estado == EstadoNavegacao.EM_MOVIMENTO) estado = EstadoNavegacao.PAUSADO;
    }

    /** Um tick do relógio. Retorna true apenas quando houve deslocamento. */
    public boolean avancar() {
        if (estado != EstadoNavegacao.EM_MOVIMENTO) return false;
        Posicao proxima = resultado.caminho().get(indiceRota + 1);
        posicaoAtual = proxima;
        indiceRota++;
        passosPercorridos++;
        if (indiceRota == resultado.caminho().size() - 1) estado = EstadoNavegacao.CONCLUIDO;
        return true;
    }

    public boolean passoManual() {
        continuar();
        boolean moveu = avancar();
        pausar();
        return moveu;
    }

    public void reiniciar() {
        posicaoAtual = labirinto.inicio();
        passosPercorridos = 0;
        limparResultado();
    }

    /** Limpa sobreposições e métricas da busca, preservando mapa e posição atual. */
    public void limparResultado() {
        resultado = null;
        indiceRota = 0;
        estado = EstadoNavegacao.PRONTO;
    }

    public void definirParede(Posicao posicao, boolean parede) {
        if (parede && Objects.equals(posicao, posicaoAtual)) {
            throw new IllegalArgumentException("Não é permitido bloquear a posição do personagem.");
        }
        boolean anterior = labirinto.ehParede(posicao);
        labirinto.definirParede(posicao, parede);
        if (anterior != parede) invalidarRota();
    }

    public void definirInicio(Posicao inicio) {
        Posicao anterior = labirinto.inicio();
        labirinto.definirInicio(inicio);
        if (!anterior.equals(inicio)) reiniciar();
    }

    public void definirDestino(Posicao destino) {
        Posicao anterior = labirinto.destino();
        labirinto.definirDestino(destino);
        if (!anterior.equals(destino)) invalidarRota();
    }

    private void invalidarRota() {
        resultado = null;
        indiceRota = 0;
        estado = EstadoNavegacao.ROTA_INVALIDADA;
    }

    public MetricasNavegacao metricas() {
        return new MetricasNavegacao(passosPercorridos,
                resultado == null ? -1 : resultado.passos(),
                resultado == null || !resultado.encontrou() ? -1 : resultado.passos() - indiceRota,
                resultado == null ? 0 : resultado.verticesExplorados(),
                resultado == null ? 0 : resultado.tempoNanos());
    }

    /** Não confiar em um caminho retornado por uma implementação futura de Busca. */
    private void validarResultado(ResultadoBusca novo) {
        Objects.requireNonNull(novo, "A busca retornou resultado nulo.");
        if (!novo.origem().equals(posicaoAtual) || !novo.destino().equals(labirinto.destino())) {
            throw new IllegalArgumentException("A busca retornou origem ou destino incorretos.");
        }
        HashSet<Posicao> caminhoUnico = new HashSet<>();
        Posicao anterior = null;
        for (Posicao posicao : novo.caminho()) {
            labirinto.exigirLivre(posicao);
            if (!caminhoUnico.add(posicao) || anterior != null && anterior.distanciaManhattan(posicao) != 1) {
                throw new IllegalArgumentException("A busca retornou um caminho inválido.");
            }
            anterior = posicao;
        }
        for (Posicao posicao : novo.ordemExploracao()) labirinto.exigirLivre(posicao);
    }
}
