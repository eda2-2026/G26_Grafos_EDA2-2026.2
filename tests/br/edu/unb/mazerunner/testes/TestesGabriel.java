package br.edu.unb.mazerunner.testes;

import br.edu.unb.mazerunner.modelo.*;
import br.edu.unb.mazerunner.busca.*;
import br.edu.unb.mazerunner.navegacao.*;
import java.util.*;

/** Testes sem bibliotecas externas; falhas encerram o processo com código 1. */
public final class TestesGabriel {
    private static int aprovados;
    private static int consultasOracle;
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
        catch (Throwable t) {throw new AssertionError("FALHOU: " + nome, t);}
    }
    private static ResultadoBusca bfs(Labirinto mapa) {
        return new BuscaBFS().buscar(mapa, mapa.inicio(), mapa.destino());
    }
    private static void validarRota(Labirinto mapa, ResultadoBusca r) {
        igual(r.ordemExploracao().size(), new HashSet<>(r.ordemExploracao()).size());
        for (Posicao posicao : r.ordemExploracao()) verificar(mapa.livre(posicao), "Explorou parede");
        if (!r.encontrou()) {igual(-1, r.passos()); verificar(r.caminho().isEmpty(), "Caminho indevido"); return;}
        igual(r.origem(), r.caminho().get(0)); igual(r.destino(), r.caminho().get(r.caminho().size()-1));
        igual(r.caminho().size(), new HashSet<>(r.caminho()).size());
        for (int i=0;i<r.caminho().size();i++) {
            verificar(mapa.livre(r.caminho().get(i)), "Rota atravessa parede");
            if (i>0) igual(1, r.caminho().get(i-1).distanciaManhattan(r.caminho().get(i)));
        }
    }

    private static void modelo() {
        teste("Dimensões inválidas e limite de tamanho", () -> {
            for (int[] d : new int[][]{{0,2},{2,0},{-1,2},{201,2},{2,201}})
                falha(IllegalArgumentException.class, () -> new Labirinto(d[0],d[1]));
        });
        teste("Posições são valores imutáveis e iguais por coordenada", () -> {
            igual(p(1,2),p(1,2)); igual(3,p(1,2).distanciaManhattan(p(3,3)));
        });
        teste("Vizinhos na ordem cima/direita/baixo/esquerda", () -> {
            igual(List.of(p(0,1),p(1,2),p(2,1),p(1,0)),new Labirinto(3,3).vizinhos(p(1,1)));
        });
        teste("Bordas, cantos e ausência de diagonais", () -> {
            Labirinto m=new Labirinto(3,3);
            igual(List.of(p(0,1),p(1,0)),m.vizinhos(p(0,0)));
            igual(List.of(p(1,2),p(2,1)),m.vizinhos(p(2,2)));
            verificar(!m.livre(p(-1,0))&&!m.livre(p(3,0)),"Fora da grade");
            falha(IllegalArgumentException.class,()->m.vizinhos(p(3,0)));
        });
        teste("Paredes saem da vizinhança e podem ser apagadas", () -> {
            Labirinto m=new Labirinto(3,3);m.definirParede(p(1,2),true);
            verificar(!m.vizinhos(p(1,1)).contains(p(1,2)),"Atravessou parede");
            falha(IllegalArgumentException.class,()->m.vizinhos(p(1,2)));
            m.definirParede(p(1,2),false);igual(4,m.vizinhos(p(1,1)).size());
        });
        teste("Início/destino protegidos e operações inválidas preservam o mapa", () -> {
            Labirinto m=new Labirinto(3,3);m.definirParede(p(1,1),true);
            falha(IllegalArgumentException.class,()->m.definirParede(m.inicio(),true));
            falha(IllegalArgumentException.class,()->m.definirParede(m.destino(),true));
            falha(IllegalArgumentException.class,()->m.definirInicio(p(1,1)));
            falha(IllegalArgumentException.class,()->m.definirDestino(p(99,0)));
            falha(NullPointerException.class,()->m.definirInicio(null));
            igual(p(0,0),m.inicio());igual(p(2,2),m.destino());
        });
        teste("Cópia do mapa é profunda", () -> {
            Labirinto m=new Labirinto(3,3);Labirinto copia=m.copia();
            copia.definirParede(p(1,1),true);copia.definirInicio(p(0,1));
            verificar(m.livre(p(1,1)),"Cópia alterou paredes originais");igual(p(0,0),m.inicio());
        });
        teste("Lista de vizinhos não permite alteração externa", () -> {
            falha(UnsupportedOperationException.class,()->new Labirinto(2,2).vizinhos(p(0,0)).clear());
        });
    }

    private static void buscas() {
        teste("BFS em grade livre: distância Manhattan", () -> {
            Labirinto m=new Labirinto(8,11);ResultadoBusca r=bfs(m);igual(17,r.passos());validarRota(m,r);
        });
        teste("Empate de rotas tem resultado determinístico", () -> {
            Labirinto m=new Labirinto(3,3);ResultadoBusca r=bfs(m);
            igual(List.of(p(0,0),p(0,1),p(0,2),p(1,2),p(2,2)),r.caminho());
            igual(List.of(p(0,0),p(0,1),p(1,0),p(0,2),p(1,1),p(2,0),p(1,2),p(2,1),p(2,2)),r.ordemExploracao());
        });
        teste("BFS encontra desvio obrigatório", () -> {
            Labirinto m=new Labirinto(5,5);m.definirInicio(p(2,0));m.definirDestino(p(2,4));
            for(int i=0;i<4;i++)m.definirParede(p(i,2),true);
            ResultadoBusca r=bfs(m);igual(8,r.passos());validarRota(m,r);
        });
        teste("Destino sem conexão e nenhuma diagonal permitida", () -> {
            Labirinto m=new Labirinto(2,2);m.definirParede(p(0,1),true);m.definirParede(p(1,0),true);
            ResultadoBusca r=bfs(m);verificar(!r.encontrou(),"Atravessou diagonal");igual(1,r.verticesExplorados());validarRota(m,r);
        });
        teste("Origem igual ao destino, inclusive grade 1x1", () -> {
            ResultadoBusca r=bfs(new Labirinto(1,1));igual(0,r.passos());igual(1,r.verticesExplorados());
        });
        teste("Grade com uma linha e grade com uma coluna", () -> {
            igual(6,bfs(new Labirinto(1,7)).passos());igual(6,bfs(new Labirinto(7,1)).passos());
        });
        teste("Busca usa a origem recebida, não o início gravado", () -> {
            Labirinto m=new Labirinto(4,4);ResultadoBusca r=new BuscaBFS().buscar(m,p(2,2),p(0,3));
            igual(3,r.passos());igual(p(2,2),r.origem());validarRota(m,r);
        });
        teste("BFS rejeita origem/destino inválidos", () -> {
            Labirinto m=new Labirinto(3,3);m.definirParede(p(1,1),true);
            falha(IllegalArgumentException.class,()->new BuscaBFS().buscar(m,p(1,1),m.destino()));
            falha(IllegalArgumentException.class,()->new BuscaBFS().buscar(m,m.inicio(),p(4,0)));
            falha(NullPointerException.class,()->new BuscaBFS().buscar(null,p(0,0),p(1,1)));
        });
        teste("BFS não modifica o mapa nem seus marcadores", () -> {
            Labirinto m=new Labirinto(4,4);m.definirParede(p(1,1),true);bfs(m);
            igual(p(0,0),m.inicio());igual(p(3,3),m.destino());verificar(m.ehParede(p(1,1)),"Mudou parede");
            igual(bfs(m).caminho(),bfs(m).caminho());
        });
        teste("Resultado tem cópias imutáveis e valida seus metadados", () -> {
            ArrayList<Posicao> lista=new ArrayList<>(List.of(p(0,0)));
            ResultadoBusca r=new ResultadoBusca("BFS",p(0,0),p(0,0),true,lista,lista,0);lista.clear();
            igual(1,r.caminho().size());falha(UnsupportedOperationException.class,()->r.caminho().clear());
            falha(IllegalArgumentException.class,()->new ResultadoBusca("BFS",p(0,0),p(0,1),true,List.of(),List.of(),0));
            falha(IllegalArgumentException.class,()->new ResultadoBusca("BFS",p(0,0),p(0,1),false,List.of(p(0,0)),List.of(),0));
            falha(IllegalArgumentException.class,()->new ResultadoBusca("BFS",p(0,0),p(0,0),true,List.of(p(0,0)),List.of(p(0,0),p(0,0)),0));
        });
        teste("BFS em 200x200 termina sem recursão e sem repetições", () -> {
            Labirinto m=new Labirinto(200,200);ResultadoBusca r=bfs(m);
            igual(398,r.passos());igual(40000,r.verticesExplorados());validarRota(m,r);
        });
        teste("Distâncias BFS contra Floyd-Warshall independente", TestesGabriel::compararFloyd);
    }

    /** Oráculo por programação dinâmica; não replica a implementação de BFS. */
    private static void compararFloyd() {
        Random rng=new Random(2604);
        for(int caso=0;caso<32;caso++) {
            Labirinto m=new Labirinto(4,4);
            for(int i=0;i<16;i++) {
                Posicao q=p(i/4,i%4);
                if(!q.equals(m.inicio())&&!q.equals(m.destino())&&rng.nextDouble()<0.3)m.definirParede(q,true);
            }
            int[][] d=new int[16][16];
            for(int i=0;i<16;i++)for(int j=0;j<16;j++) {
                Posicao a=p(i/4,i%4),b=p(j/4,j%4);
                d[i][j]=m.livre(a)&&m.livre(b)?i==j?0:a.distanciaManhattan(b)==1?1:999:999;
            }
            for(int k=0;k<16;k++)for(int i=0;i<16;i++)for(int j=0;j<16;j++)d[i][j]=Math.min(d[i][j],d[i][k]+d[k][j]);
            for(int i=0;i<16;i++)for(int j=0;j<16;j++) {
                Posicao a=p(i/4,i%4),b=p(j/4,j%4);
                if(!m.livre(a)||!m.livre(b))continue;
                ResultadoBusca r=new BuscaBFS().buscar(m,a,b);
                igual(d[i][j]>=999?-1:d[i][j],r.passos());validarRota(m,r);consultasOracle++;
            }
        }
    }

    private static void chegar(Navegador n) {
        n.continuar();int limite=50000;
        while(n.estado()==EstadoNavegacao.EM_MOVIMENTO&&limite-->0)verificar(n.avancar(),"Não avançou");
        verificar(limite>0,"Loop de navegação");
    }

    private static void navegacao() {
        teste("Calcular não movimenta; métricas iniciais e de chegada", () -> {
            Navegador n=new Navegador(new Labirinto(3,3));igual(EstadoNavegacao.PRONTO,n.estado());
            igual(-1,n.metricas().passosRestantes());n.calcularRota();igual(p(0,0),n.posicaoAtual());
            igual(EstadoNavegacao.ROTA_CALCULADA,n.estado());igual(4,n.metricas().passosPlanejados());
            chegar(n);igual(p(2,2),n.posicaoAtual());igual(4,n.metricas().passosPercorridos());igual(0,n.metricas().passosRestantes());
            igual(EstadoNavegacao.CONCLUIDO,n.estado());verificar(!n.avancar(),"Andou após concluir");
        });
        teste("Pause e continue preservam posição e rota", () -> {
            Navegador n=new Navegador(new Labirinto(3,3));n.continuar();n.avancar();n.pausar();
            Posicao atual=n.posicaoAtual();ResultadoBusca r=n.resultado().orElseThrow();
            verificar(!n.avancar(),"Avançou pausado");igual(atual,n.posicaoAtual());n.continuar();
            verificar(n.resultado().orElseThrow()==r,"Recalculou sem necessidade");chegar(n);
        });
        teste("Passo manual move só uma célula e deixa pausado", () -> {
            Navegador n=new Navegador(new Labirinto(1,4));n.passoManual();
            igual(p(0,1),n.posicaoAtual());igual(EstadoNavegacao.PAUSADO,n.estado());igual(1,n.metricas().passosPercorridos());
        });
        teste("Bloquear a rota recalcula da posição atual, sem teletransporte", () -> {
            Navegador n=new Navegador(new Labirinto(5,7));n.passoManual();Posicao atual=n.posicaoAtual();
            Posicao proxima=n.resultado().orElseThrow().caminho().get(2);n.definirParede(proxima,true);
            igual(atual,n.posicaoAtual());igual(EstadoNavegacao.ROTA_INVALIDADA,n.estado());verificar(n.resultado().isEmpty(),"Rota antiga mantida");
            igual(-1,n.metricas().passosRestantes());verificar(!n.avancar(),"Usou rota inválida");
            n.continuar();igual(atual,n.resultado().orElseThrow().origem());
            verificar(!n.resultado().orElseThrow().caminho().contains(proxima),"Usou célula bloqueada");chegar(n);
        });
        teste("Isolar destino, informar sem rota e recuperar ao apagar parede", () -> {
            Navegador n=new Navegador(new Labirinto(1,5));n.definirParede(p(0,2),true);n.continuar();
            igual(EstadoNavegacao.SEM_ROTA,n.estado());igual(-1,n.metricas().passosPlanejados());
            verificar(!n.passoManual(),"Moveu sem rota");n.definirParede(p(0,2),false);chegar(n);igual(p(0,4),n.posicaoAtual());
        });
        teste("Posição atual, início e destino não podem ser bloqueados", () -> {
            Navegador n=new Navegador(new Labirinto(3,3));n.passoManual();ResultadoBusca r=n.resultado().orElseThrow();
            falha(IllegalArgumentException.class,()->n.definirParede(n.posicaoAtual(),true));
            falha(IllegalArgumentException.class,()->n.definirParede(p(0,0),true));
            falha(IllegalArgumentException.class,()->n.definirParede(p(2,2),true));
            verificar(n.resultado().orElseThrow()==r,"Edição inválida apagou resultado");
        });
        teste("Editar durante movimento pausa e invalida a rota", () -> {
            Navegador n=new Navegador(new Labirinto(4,4));n.continuar();n.definirParede(p(2,0),true);
            igual(EstadoNavegacao.ROTA_INVALIDADA,n.estado());verificar(!n.avancar(),"Continuou após edição");
        });
        teste("Edição sem alteração real não invalida resultado", () -> {
            Navegador n=new Navegador(new Labirinto(3,3));n.calcularRota();ResultadoBusca r=n.resultado().orElseThrow();
            n.definirParede(p(1,1),false);n.definirInicio(p(0,0));n.definirDestino(p(2,2));
            verificar(n.resultado().orElseThrow()==r,"No-op invalidou rota");
        });
        teste("Mover destino preserva posição e recalcula", () -> {
            Navegador n=new Navegador(new Labirinto(4,4));n.passoManual();Posicao atual=n.posicaoAtual();
            n.definirDestino(p(3,0));igual(atual,n.posicaoAtual());igual(1,n.metricas().passosPercorridos());
            chegar(n);igual(p(3,0),n.posicaoAtual());
        });
        teste("Mover origem reinicia navegação e zera passos", () -> {
            Navegador n=new Navegador(new Labirinto(4,4));n.passoManual();n.definirInicio(p(2,0));
            igual(p(2,0),n.posicaoAtual());igual(0,n.metricas().passosPercorridos());verificar(n.resultado().isEmpty(),"Rota não limpa");
        });
        teste("Início igual ao destino e destino igual à posição atual", () -> {
            Navegador n=new Navegador(new Labirinto(1,1));n.continuar();igual(EstadoNavegacao.CONCLUIDO,n.estado());igual(0,n.metricas().passosPercorridos());
            n=new Navegador(new Labirinto(3,3));n.passoManual();n.definirDestino(n.posicaoAtual());n.continuar();igual(0,n.metricas().passosRestantes());
            igual(EstadoNavegacao.CONCLUIDO,n.estado());
        });
        teste("Reinício preserva paredes e limpar resultado preserva personagem", () -> {
            Navegador n=new Navegador(new Labirinto(3,3));n.definirParede(p(1,1),true);n.passoManual();
            Posicao atual=n.posicaoAtual();n.limparResultado();igual(atual,n.posicaoAtual());igual(1,n.metricas().passosPercorridos());
            n.reiniciar();igual(p(0,0),n.posicaoAtual());igual(0,n.metricas().passosPercorridos());verificar(n.mapa().ehParede(p(1,1)),"Perdeu parede");
        });
        teste("Substituir mapa reinicia e não compartilha referências", () -> {
            Labirinto origem=new Labirinto(4,4);Navegador n=new Navegador(origem);origem.definirParede(p(1,1),true);
            verificar(n.mapa().livre(p(1,1)),"Construtor compartilha mapa");
            n.mapa().definirParede(p(1,1),true);verificar(n.mapa().livre(p(1,1)),"Snapshot compartilha mapa");
            n.passoManual();n.substituirLabirinto(new Labirinto(2,3));igual(p(0,0),n.posicaoAtual());igual(3,n.mapa().colunas());igual(0,n.metricas().passosPercorridos());
            falha(NullPointerException.class,()->n.substituirLabirinto(null));igual(3,n.mapa().colunas());
        });
        teste("Estratégia futura pode fornecer uma rota válida mais longa", () -> {
            Navegador n=new Navegador(new Labirinto(2,3));n.definirDestino(p(0,2));
            n.trocarBusca(new Busca() {
                public String nome(){return "Estratégia de teste";}
                public ResultadoBusca buscar(Labirinto m,Posicao o,Posicao d){
                    List<Posicao> rota=List.of(p(0,0),p(1,0),p(1,1),p(1,2),p(0,2));
                    return new ResultadoBusca(nome(),o,d,true,rota,rota,0);
                }
            });
            chegar(n);igual(4,n.metricas().passosPercorridos());igual(p(0,2),n.posicaoAtual());
        });
        teste("Controlador rejeita teletransporte de uma estratégia inválida", () -> {
            Navegador n=new Navegador(new Labirinto(1,3));n.trocarBusca(new Busca() {
                public String nome(){return "Inválida";}
                public ResultadoBusca buscar(Labirinto m,Posicao o,Posicao d){return new ResultadoBusca(nome(),o,d,true,List.of(o,d),List.of(o,d),0);}
            });
            falha(IllegalArgumentException.class,n::continuar);igual(p(0,0),n.posicaoAtual());verificar(n.resultado().isEmpty(),"Aceitou rota inválida");
        });
        teste("Recalcular durante movimento pausa antes de substituir a rota", () -> {
            Navegador n=new Navegador(new Labirinto(3,3));n.continuar();n.avancar();Posicao atual=n.posicaoAtual();n.calcularRota();
            igual(EstadoNavegacao.ROTA_CALCULADA,n.estado());igual(atual,n.resultado().orElseThrow().origem());verificar(!n.avancar(),"Recalcular não pausou");
        });
    }

    public static void main(String[] args) {
        modelo();buscas();navegacao();
        System.out.println("\nAPROVADOS: "+aprovados+" testes. Comparações com Floyd-Warshall: "+consultasOracle+".");
    }
}
