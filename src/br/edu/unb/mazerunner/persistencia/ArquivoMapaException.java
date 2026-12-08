package br.edu.unb.mazerunner.persistencia;

/** Arquivo de mapa com formato ou conteúdo inválido. A mensagem pode ser mostrada ao usuário. */
public final class ArquivoMapaException extends Exception {
    private static final long serialVersionUID = 1L;

    public ArquivoMapaException(String mensagem) { super(mensagem); }

    public ArquivoMapaException(int linha, String mensagem) { super("Linha " + linha + ": " + mensagem); }
}
