# Integração com a parte de Maria Laura

## 1. Contrato de uma busca

Implemente `br.edu.unb.mazerunner.busca.Busca` na sua DFS:

```java
public String nome() { return "DFS"; }

public ResultadoBusca buscar(Labirinto mapa, Posicao origem, Posicao destino) {
    // Pilha, visitados e predecessores: implementação da sua parte.
    // Retornar caminho e ordem de exploração segundo o contrato abaixo.
}
```

`ResultadoBusca` recebe, nessa ordem:

```text
algoritmo, origem, destino, encontrou, caminho, ordemExploracao, tempoNanos
```

- Coordenadas `(linha, coluna)` iniciadas em zero.
- `mapa.vizinhos(posicao)` entrega posições livres, dentro da grade, na ordem cima/direita/baixo/esquerda.
- Origem e destino devem ser livres. O modelo valida com `exigirLivre`.
- Marque visitado ao inserir na pilha para evitar duplicações. Registre explorado ao retirar para processamento.
- Para explorar primeiro a direção cima com uma pilha LIFO, empilhe os vizinhos na ordem inversa à de processamento desejada.
- Se encontrar: caminho simples incluindo origem e destino, com passos adjacentes e sem paredes. A DFS não precisa retornar o mínimo.
- Se não encontrar: `encontrou=false`, caminho vazio, exploração da região alcançável.
- Origem igual ao destino: caminho com uma posição e zero passos.
- O tempo é não negativo e deve excluir a animação.
- `ResultadoBusca` faz cópias imutáveis das listas. A interface pode ler, mas não alterar o resultado.

## 2. Como ligar o núcleo à janela

```java
Navegador navegador = new Navegador(new Labirinto(13, 21));
navegador.definirInicio(new Posicao(6, 1));
navegador.definirDestino(new Posicao(6, 19));

// Botão de busca (apenas calcula, não movimenta):
ResultadoBusca resultado = navegador.calcularRota();

// Iniciar ou continuar: calcula automaticamente se a rota foi invalidada.
navegador.continuar();

// O Swing Timer chama isto a cada tick:
boolean moveu = navegador.avancar();

// Controles:
navegador.pausar();
navegador.passoManual();
navegador.reiniciar();
navegador.limparResultado();
```

O Timer só deve ficar ativo em `EM_MOVIMENTO`. Pare-o em pausa, edição, ausência de rota e conclusão. Não use `Thread.sleep` na thread de eventos do Swing. O núcleo não possui timer próprio e não abre janelas.

Para trocar algoritmo, use `navegador.trocarBusca(new BuscaDFS())` depois de implementar a classe. Isso preserva posição e invalida o resultado anterior. O controlador aceita rotas válidas mais longas e não presume que a estratégia seja BFS.

## 3. Editor e substituição de mapa

O navegador possui sua própria cópia do mapa. `navegador.mapa()` devolve um snapshot independente, adequado para desenho e flood fill. Não tente editar o estado real alterando esse snapshot.

```java
navegador.pausar();
navegador.definirParede(posicaoClicada, true); // false para apagar
navegador.definirDestino(novoDestino);        // preserva personagem
navegador.definirInicio(novaOrigem);          // reinicia personagem e contador

// Após criar, carregar ou redimensionar:
navegador.substituirLabirinto(mapaValidado);
```

Não chamar esses comandos todos para um mesmo clique: escolher conforme a ferramenta ativa. Início/destino/posição atual não podem receber parede. Colocar início ou destino numa parede gera erro, sem apagar a parede automaticamente. Alterações efetivas em paredes/destino invalidam a rota; repetir um valor já existente é uma operação sem efeito. Limpar resultados não apaga paredes nem move o personagem.

Qualquer sobreposição de flood fill mantida pela interface deve ser limpa ou recalculada após edição. Recalcular navegação usa a posição atual, e não necessariamente o início gravado no mapa.

## 4. Salvar/carregar

Use `navegador.mapa()` para salvar dimensões, paredes, início e destino. O formato de arquivo pode ser texto versionado; não é necessário serializar objetos Java.

Na leitura, valide formato e dimensões antes de alocar. Construa um `Labirinto` temporário; defina os marcadores válidos antes de inserir paredes, para não conflitar com os marcadores padrão dos cantos. Valide que nenhuma parede recobre os marcadores. Só então chame `substituirLabirinto`.

Se houver erro de leitura/validação, mostre a mensagem e mantenha o mapa original. O núcleo aceita de 1 a 200 linhas e colunas; a interface pode oferecer um intervalo menor para facilitar o uso. Não é preciso salvar a posição intermediária do personagem nem resultados de busca.

## 5. Não duplicar as regras

- Não reimplementar vizinhança ou movimentação na janela.
- Usar `ResultadoBusca.caminho()` e `ordemExploracao()` para desenhar.
- Usar `metricas()` para os contadores e `estado()` para os botões.
- Exibir ausência de rota como mensagem, não como caminho de zero passos.
- DFS, flood fill e persistência continuam sendo implementações da sua parte; a prévia em `demo/` é uma bancada de teste e pode ser substituída pela interface final.

## 6. Estado da integração

A parte de Maria segue este contrato sem alterá-lo: `BuscaDFS` implementa `Busca` como na seção 1; a janela final (`app/JanelaPrincipal`) liga o núcleo como na seção 2 e edita apenas pelos métodos da seção 3; o flood fill (`analise/FloodFill`) lê o snapshot de `navegador.mapa()` e é recalculado a cada atualização da tela; e `persistencia/ArquivoMapa` segue a seção 4, validando o arquivo inteiro e definindo os marcadores antes das paredes, para só então chamar `substituirLabirinto`.
