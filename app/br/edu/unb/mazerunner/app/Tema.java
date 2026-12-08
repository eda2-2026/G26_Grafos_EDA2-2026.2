package br.edu.unb.mazerunner.app;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;

/** Cores e fontes da interface (mesma paleta da prévia de Gabriel). */
final class Tema {
    static final Color AZUL_ESCURO = new Color(23, 43, 65);
    static final Color VERDE_AGUA = new Color(0, 125, 128);
    static final Color FUNDO = new Color(242, 246, 249);
    static final Color TEXTO_SUAVE = new Color(88, 106, 125);
    static final Color ERRO = new Color(175, 45, 45);
    static final Color CELULA_LIVRE = new Color(226, 232, 240);
    static final Color BORDA_CELULA = new Color(158, 176, 194);
    static final Color ROTA = new Color(96, 199, 168);
    static final Color EXPLORADA = new Color(150, 202, 238);
    static final Color PONTO_EXPLORADA = new Color(49, 104, 146);
    static final Color REGIAO = new Color(248, 232, 176);
    static final Color INICIO = new Color(0, 132, 111);
    static final Color DESTINO = new Color(185, 114, 0);
    static final Color PERSONAGEM = new Color(51, 106, 213);

    private static final String FAMILIA = escolherFamilia();

    private Tema() { }

    static Font fonte(int estilo, int tamanho) { return new Font(FAMILIA, estilo, tamanho); }

    private static String escolherFamilia() {
        if (GraphicsEnvironment.isHeadless()) return Font.SANS_SERIF;
        String[] instaladas = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        return Arrays.asList(instaladas).contains("Segoe UI") ? "Segoe UI" : Font.SANS_SERIF;
    }
}
