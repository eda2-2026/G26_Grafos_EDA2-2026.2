package br.edu.unb.mazerunner.testes;

import br.edu.unb.mazerunner.edicao.*;
import br.edu.unb.mazerunner.modelo.*;
import java.util.*;

/** Testes da parte de Maria Laura, sem bibliotecas externas; falhas encerram com código 1. */
public final class TestesMaria {
    private static int aprovados;
    private static Posicao p(int linha, int coluna) { return new Posicao(linha, coluna); }
    private static void verificar(boolean ok, String mensagem) {
        if (!ok) throw new AssertionError(mensagem);
    }
    private static void igual(Object esperado, Object atual) {
        verificar(Objects.equals(esperado, atual), "Esperado " + esperado + "; obtido " + atual);
    }
    private static void falha(Class<? extends Throwable> tipo, Runnable acao) {
        try { acao.run(); }
        catch (Throwable t) {
            if (tipo.isInstance(t)) return;
            throw new AssertionError("Exceção inesperada: " + t, t);
        }
        throw new AssertionError("Era esperada " + tipo.getSimpleName());
    }
    private static void teste(String nome, Runnable acao) {
        try { acao.run(); aprovados++; System.out.println("OK  " + nome); }
        catch (Throwable t) { throw new AssertionError("FALHOU: " + nome, t); }
    }
    private static int livres(Labirinto m) {
        return m.linhas() * m.colunas() - EdicaoMapa.contarParedes(m);
    }

    private static void edicao() {
        teste("Redimensionar para maior mantém paredes e marcadores", () -> {
            Labirinto m = new Labirinto(3, 3); m.definirInicio(p(1, 0)); m.definirDestino(p(2, 1)); m.definirParede(p(0, 2), true);
            Labirinto g = EdicaoMapa.redimensionar(m, 6, 8);
            igual(6, g.linhas()); igual(8, g.colunas()); igual(p(1, 0), g.inicio()); igual(p(2, 1), g.destino());
            verificar(g.ehParede(p(0, 2)), "Perdeu parede"); verificar(g.livre(p(5, 7)), "Área nova deveria ser livre");
            igual(1, EdicaoMapa.contarParedes(g));
        });
        teste("Redimensionar para menor recorta e traz marcadores para dentro", () -> {
            Labirinto m = new Labirinto(10, 10);
            m.definirParede(p(3, 3), true); m.definirParede(p(4, 4), true); m.definirParede(p(1, 2), true);
            Labirinto r = EdicaoMapa.redimensionar(m, 4, 4);
            igual(p(0, 0), r.inicio()); igual(p(3, 3), r.destino());
            verificar(r.livre(p(3, 3)), "Parede ficou sob o destino"); verificar(r.ehParede(p(1, 2)), "Perdeu parede interna");
            igual(15, livres(r));
        });
        teste("Grade 1x1 e uma linha: início e destino podem coincidir", () -> {
            Labirinto um = EdicaoMapa.redimensionar(new Labirinto(5, 5), 1, 1);
            igual(um.inicio(), um.destino()); igual(1, livres(um));
            Labirinto linha = EdicaoMapa.redimensionar(new Labirinto(5, 5), 1, 5);
            igual(p(0, 0), linha.inicio()); igual(p(0, 4), linha.destino());
        });
        teste("Redimensionar valida dimensões e não altera o original", () -> {
            Labirinto m = new Labirinto(4, 4); m.definirParede(p(1, 1), true);
            falha(IllegalArgumentException.class, () -> EdicaoMapa.redimensionar(m, 0, 4));
            falha(IllegalArgumentException.class, () -> EdicaoMapa.redimensionar(m, 4, 201));
            falha(NullPointerException.class, () -> EdicaoMapa.redimensionar(null, 4, 4));
            EdicaoMapa.redimensionar(m, 2, 2); EdicaoMapa.redimensionar(m, 9, 9);
            igual(4, m.linhas()); verificar(m.ehParede(p(1, 1)), "Original alterado"); igual(p(3, 3), m.destino());
        });
        teste("Limpar paredes mantém dimensões e marcadores", () -> {
            Labirinto m = new Labirinto(5, 7); m.definirInicio(p(2, 1)); m.definirDestino(p(4, 6));
            for (int l = 0; l < 5; l++) m.definirParede(p(l, 3), true);
            Labirinto vazio = EdicaoMapa.semParedes(m);
            igual(p(2, 1), vazio.inicio()); igual(p(4, 6), vazio.destino()); igual(35, livres(vazio));
            igual(5, EdicaoMapa.contarParedes(m));
        });
        teste("Grade máxima 200x200 pode ser criada e redimensionada", () -> {
            Labirinto g = EdicaoMapa.redimensionar(new Labirinto(13, 21), 200, 200);
            igual(p(12, 20), g.destino()); igual(40000, livres(g));
            igual(p(0, 0), EdicaoMapa.redimensionar(g, 1, 1).destino());
        });
    }

    public static void main(String[] args) {
        edicao();
        System.out.println("\nAPROVADOS: " + aprovados + " testes de Maria.");
    }
}
