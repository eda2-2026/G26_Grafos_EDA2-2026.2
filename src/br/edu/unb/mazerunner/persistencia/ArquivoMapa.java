package br.edu.unb.mazerunner.persistencia;

import br.edu.unb.mazerunner.modelo.Labirinto;
import br.edu.unb.mazerunner.modelo.Posicao;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Salva e carrega mapas em texto UTF-8 com versão do formato (extensão .maze):
 *
 * <pre>
 * MAZERUNNER 1
 * dimensoes 3 4
 * inicio 0 0
 * destino 2 3
 * ..#.
 * ..#.
 * ....
 * </pre>
 *
 * Coordenadas (linha, coluna) a partir de zero; '.' é livre e '#' é parede.
 * Só o mapa é salvo, sem posição do personagem nem resultados de busca.
 * A leitura valida o arquivo inteiro e só então devolve um Labirinto novo;
 * quem chama decide quando substituir o mapa aberto.
 */
public final class ArquivoMapa {
    public static final String CABECALHO = "MAZERUNNER";
    public static final int VERSAO = 1;
    public static final String EXTENSAO = "maze";
    /** Um mapa 200x200 tem cerca de 40 KB; arquivos maiores são recusados sem serem lidos. */
    public static final long TAMANHO_MAXIMO_BYTES = 128 * 1024;
    private static final char LIVRE = '.';
    private static final char PAREDE = '#';
    private static final int LINHAS_CABECALHO = 4;

    private ArquivoMapa() { }

    public static String formatar(Labirinto mapa) {
        Objects.requireNonNull(mapa, "Labirinto obrigatório.");
        StringBuilder texto = new StringBuilder();
        texto.append(CABECALHO).append(' ').append(VERSAO).append('\n');
        texto.append("dimensoes ").append(mapa.linhas()).append(' ').append(mapa.colunas()).append('\n');
        texto.append("inicio ").append(mapa.inicio().linha()).append(' ').append(mapa.inicio().coluna()).append('\n');
        texto.append("destino ").append(mapa.destino().linha()).append(' ').append(mapa.destino().coluna()).append('\n');
        for (int l = 0; l < mapa.linhas(); l++) {
            for (int c = 0; c < mapa.colunas(); c++) texto.append(mapa.ehParede(new Posicao(l, c)) ? PAREDE : LIVRE);
            texto.append('\n');
        }
        return texto.toString();
    }

    public static Labirinto interpretar(String conteudo) throws ArquivoMapaException {
        Objects.requireNonNull(conteudo, "Conteúdo obrigatório.");
        if (conteudo.startsWith("﻿")) conteudo = conteudo.substring(1); // BOM de editores no Windows
        List<String> linhas = new ArrayList<>(List.of(conteudo.split("\r?\n", -1)));
        while (!linhas.isEmpty() && linhas.get(linhas.size() - 1).isBlank()) linhas.remove(linhas.size() - 1);
        if (linhas.isEmpty()) throw new ArquivoMapaException("Arquivo vazio.");

        String[] cabecalho = campos(linhas.get(0));
        if (cabecalho.length != 2 || !cabecalho[0].equals(CABECALHO)) {
            throw new ArquivoMapaException(1, "não é um mapa do Maze Runner (esperado \"" + CABECALHO + " " + VERSAO + "\").");
        }
        if (!cabecalho[1].equals(String.valueOf(VERSAO))) {
            throw new ArquivoMapaException(1, "versão " + cabecalho[1] + " não suportada (esperada " + VERSAO + ").");
        }
        int[] dimensoes = par(linhas, 2, "dimensoes");
        int totalLinhas = dimensoes[0], totalColunas = dimensoes[1];
        // Dimensões validadas antes de alocar qualquer estrutura do tamanho da grade.
        if (totalLinhas < 1 || totalColunas < 1 || totalLinhas > Labirinto.MAX_DIMENSAO || totalColunas > Labirinto.MAX_DIMENSAO) {
            throw new ArquivoMapaException(2, "dimensões devem estar entre 1 e " + Labirinto.MAX_DIMENSAO + ".");
        }
        int[] inicio = par(linhas, 3, "inicio");
        int[] destino = par(linhas, 4, "destino");
        int linhasGrade = linhas.size() - LINHAS_CABECALHO;
        if (linhasGrade != totalLinhas) {
            throw new ArquivoMapaException("A grade deve ter " + totalLinhas + " linhas, mas o arquivo tem " + linhasGrade + ".");
        }

        boolean[][] paredes = new boolean[totalLinhas][totalColunas];
        for (int l = 0; l < totalLinhas; l++) {
            int numero = LINHAS_CABECALHO + l + 1;
            String texto = linhas.get(LINHAS_CABECALHO + l).stripTrailing();
            if (texto.length() != totalColunas) {
                throw new ArquivoMapaException(numero, "esperadas " + totalColunas + " colunas, encontradas " + texto.length() + ".");
            }
            for (int c = 0; c < totalColunas; c++) {
                char simbolo = texto.charAt(c);
                if (simbolo != LIVRE && simbolo != PAREDE) {
                    throw new ArquivoMapaException(numero, "símbolo '" + simbolo + "' inválido na coluna " + c
                            + " (use '" + LIVRE + "' para livre e '" + PAREDE + "' para parede).");
                }
                paredes[l][c] = simbolo == PAREDE;
            }
        }
        Posicao posInicio = marcador(inicio, "Início", 3, paredes);
        Posicao posDestino = marcador(destino, "Destino", 4, paredes);

        // Marcadores antes das paredes, para não conflitar com os marcadores padrão dos cantos.
        Labirinto mapa = new Labirinto(totalLinhas, totalColunas);
        mapa.definirInicio(posInicio);
        mapa.definirDestino(posDestino);
        for (int l = 0; l < totalLinhas; l++) {
            for (int c = 0; c < totalColunas; c++) if (paredes[l][c]) mapa.definirParede(new Posicao(l, c), true);
        }
        return mapa;
    }

    public static void salvar(Labirinto mapa, Path arquivo) throws IOException {
        Objects.requireNonNull(arquivo, "Arquivo obrigatório.");
        Files.writeString(arquivo, formatar(mapa), StandardCharsets.UTF_8);
    }

    /** Lê e valida; em caso de erro lança exceção e nenhum mapa é devolvido. */
    public static Labirinto carregar(Path arquivo) throws IOException, ArquivoMapaException {
        Objects.requireNonNull(arquivo, "Arquivo obrigatório.");
        long tamanho = Files.size(arquivo);
        if (tamanho > TAMANHO_MAXIMO_BYTES) {
            throw new ArquivoMapaException("Arquivo grande demais para um mapa (" + tamanho / 1024 + " KB; máximo "
                    + TAMANHO_MAXIMO_BYTES / 1024 + " KB).");
        }
        String conteudo;
        try {
            conteudo = Files.readString(arquivo, StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            throw new ArquivoMapaException("O arquivo não é um texto UTF-8 válido.");
        }
        return interpretar(conteudo);
    }

    private static int[] par(List<String> linhas, int numero, String chave) throws ArquivoMapaException {
        if (linhas.size() < numero) throw new ArquivoMapaException(numero, "faltou a linha \"" + chave + " <linha> <coluna>\".");
        String[] partes = campos(linhas.get(numero - 1));
        if (partes.length != 3 || !partes[0].equals(chave)) {
            throw new ArquivoMapaException(numero, "esperado \"" + chave + "\" seguido de dois números inteiros.");
        }
        try {
            return new int[]{Integer.parseInt(partes[1]), Integer.parseInt(partes[2])};
        } catch (NumberFormatException e) {
            throw new ArquivoMapaException(numero, "\"" + chave + "\" precisa de dois números inteiros.");
        }
    }

    private static Posicao marcador(int[] valor, String nome, int numero, boolean[][] paredes) throws ArquivoMapaException {
        if (valor[0] < 0 || valor[0] >= paredes.length || valor[1] < 0 || valor[1] >= paredes[0].length) {
            throw new ArquivoMapaException(numero, nome + " (" + valor[0] + ", " + valor[1] + ") fora da grade.");
        }
        if (paredes[valor[0]][valor[1]]) {
            throw new ArquivoMapaException(numero, nome + " (" + valor[0] + ", " + valor[1] + ") está sobre uma parede.");
        }
        return new Posicao(valor[0], valor[1]);
    }

    private static String[] campos(String linha) {
        String limpa = linha.strip();
        return limpa.isEmpty() ? new String[0] : limpa.split("\\s+");
    }
}
