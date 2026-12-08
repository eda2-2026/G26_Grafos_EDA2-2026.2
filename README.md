# Maze Runner - Navegação em Labirintos com Grafos

## Objetivo do Projeto

Representar o problema de encontrar uma rota em um ambiente com corredores e obstáculos. O Maze Runner permite editar um labirinto, escolher início e destino e acompanhar um personagem seguindo o caminho calculado. Quando o mapa muda, a navegação pode ser recalculada a partir da posição atual.

Trabalho 4 do **Grupo 26**, da disciplina de **Estruturas de Dados 2**, no semestre **2026.2**.

## Características dos Dados e da Arquitetura

* **Mapa:** grade de células livres e paredes, com início e destino editáveis.
* **Grafo:** não direcionado e sem pesos; cada célula livre é um vértice e cada passagem ortogonal é uma aresta de custo 1.
* **Vizinhanças:** cima, direita, baixo e esquerda, nessa ordem. Não há movimentos diagonais.
* **Buscas:** BFS (fila) encontra a rota mínima em número de passos; DFS (pilha) encontra uma rota possível, sem garantia de mínimo. As duas seguem o mesmo contrato e podem ser trocadas na interface.
* **Flood fill:** destaca a região livre alcançável a partir da posição atual e indica se o destino está nela.
* **Navegação:** iniciar, pausar, continuar, avançar um passo e reiniciar na origem.
* **Recálculo:** uma edição efetiva invalida a rota; ao continuar, a nova busca parte da posição atual do personagem.
* **Métricas:** passos planejados, vértices explorados, passos percorridos e passos restantes.
* **Editor:** paredes, início, destino e dimensões de 1 × 1 a 200 × 200, com clique e arraste.
* **Arquivos:** salvar e carregar mapas em texto (`.maze`), com validação completa antes de substituir o mapa aberto.
* **Interface:** janela final em Java Swing (`app/`), separada do núcleo. A prévia de teste do núcleo continua em `demo/`.
* **Integração:** contrato comum de busca; a DFS foi incorporada sem reescrever o controlador de navegação.

### Origem dos Dados

A interface abre com uma grade vazia de 13 × 21. O usuário pode desenhar paredes, mover início e destino, mudar as dimensões ou abrir um dos mapas de exemplo da pasta `mapas/`. Os mapas representam ambientes fictícios e podem ser salvos e reabertos como arquivos de texto.

## Divisão de Responsabilidades

### Gabriel Ferreira

* Modelo do labirinto, coordenadas, vizinhanças e validações.
* Implementação da BFS e reconstrução do caminho mínimo.
* Controlador de navegação, pausa, reinício e recálculo.
* Definição das métricas e contratos de integração.
* Testes do modelo, BFS e navegação.

### Maria Laura Cabral

* Janela final, grade e ferramentas do editor, inclusive a escolha das dimensões.
* Integração da interface com o navegador: escolha BFS/DFS, controles de navegação e métricas.
* Implementação da DFS pelo contrato comum de busca.
* Flood fill para destacar a região alcançável.
* Salvamento e carregamento de mapas, com validação, e os três mapas de exemplo.
* Testes da DFS, do flood fill e dos arquivos.

### Responsabilidade Compartilhada

* Integração e revisão das duas partes.
* Testes do fluxo completo da aplicação.
* Documentação e apresentação do trabalho.

## Como Funciona a Busca em Largura

A BFS começa na origem e explora seus vizinhos por camadas, usando uma fila. Cada célula é marcada quando entra na fila, evitando enfileiramentos repetidos. O predecessor registra de onde cada célula foi alcançada.

Ao retirar o destino da fila, o caminho é reconstruído pelos predecessores, do destino até a origem. Como todos os movimentos têm custo 1, a BFS encontra a rota com menos passos.

O caminho inclui origem e destino; a quantidade de passos é o tamanho da lista menos um. Se origem e destino coincidirem, são zero passos. Quando não há conexão, a aplicação informa destino inacessível.

## Como Funciona a Busca em Profundidade

A DFS usa uma pilha explícita (sem recursão), com as mesmas convenções da BFS: a célula é marcada como visitada ao entrar na pilha e registrada como explorada ao sair dela. Os vizinhos são empilhados na ordem inversa, para que "cima" seja processado primeiro.

Por seguir um caminho até o fim antes de voltar, a DFS encontra uma rota sempre que ela existe e termina mesmo com ciclos, mas a rota não é necessariamente a menor. No mapa `rotas-alternativas`, por exemplo, a BFS faz 24 passos e a DFS, 32. A interface nunca apresenta a rota da DFS como mínima.

## Como Funciona o Flood Fill

O flood fill parte da posição atual do personagem e marca, com uma fila, todas as células livres conectadas a ela, usando a mesma vizinhança ortogonal do modelo. Cada célula é marcada uma única vez. Ele apenas lê um snapshot do mapa: não altera paredes nem posições.

Na interface, a região é pintada e uma mensagem informa quantas células são alcançáveis e se o destino está entre elas. Se não estiver, nenhuma busca encontrará rota. A região é recalculada a cada edição.

## Complexidade e Métricas

* Na notação de grafos, **V** é a quantidade de vértices (células livres) e **E** é a quantidade de arestas (passagens entre vizinhas). BFS, DFS e flood fill custam **O(V + E)** em tempo e **O(V)** em memória auxiliar, considerando as estruturas de visita do grafo.
* Neste projeto, os vetores auxiliares abrangem toda a grade, inclusive as paredes. Definindo **n = linhas × colunas**, o tempo e a memória da implementação são **O(n)**: cada célula tem no máximo quatro vizinhos, de modo que V e E são limitados por uma constante vezes n. O modelo, a cópia do mapa, o desenho e a leitura ou gravação de um arquivo também têm custo O(n).
* Um avanço do personagem no controlador: **O(1)**. Copiar e desenhar o mapa têm custos separados.
* Vértice explorado é aquele retirado da fila (BFS) ou da pilha (DFS) para processamento.
* Passos percorridos são acumulados até reiniciar ou substituir mapa/origem; recalcular não zera esse contador.
* O tempo disponível no resultado mede a busca e a reconstrução, sem incluir a animação. Não constitui um benchmark comparativo.

## Arquivos de Mapa

Os mapas são salvos em texto UTF-8 com a extensão `.maze`:

```text
MAZERUNNER 1
dimensoes 3 4
inicio 0 0
destino 2 3
..#.
..#.
....
```

A primeira linha identifica o formato e sua versão. Coordenadas são `(linha, coluna)` a partir de zero; `.` é célula livre e `#` é parede. São salvos apenas dimensões, paredes, início e destino, sem a posição do personagem nem resultados de busca.

Ao abrir, o arquivo é validado por inteiro antes de substituir o mapa: tamanho, cabeçalho e versão, dimensões de 1 a 200 (antes de alocar a grade), número e largura das linhas, símbolos, e início e destino dentro da grade e fora de paredes. Se algo estiver errado, uma mensagem explica o problema (com o número da linha, quando se aplica) e o mapa aberto não muda. Depois de carregar, o personagem começa na origem.

## Mapas de Exemplo

A pasta `mapas/` traz os três mapas pedidos, abertos pelo botão **Abrir mapa…**:

| Mapa | Situação | BFS | DFS | Flood fill a partir do início |
| --- | --- | --- | --- | --- |
| `rotas-alternativas.maze` | Três barreiras com duas passagens cada (ciclos) | 24 passos | 32 passos | 244 de 244 células livres |
| `sem-solucao.maze` | Destino dentro de uma sala fechada | sem rota | sem rota | 208 de 243; destino fora da região |
| `regioes-isoladas.maze` | Há rota, mas duas salas fechadas não são alcançáveis | 30 passos | 42 passos | 204 de 228; destino na região |

## Como Baixar e Executar

### Pré-requisitos

* JDK 17 ou superior.
* Ambiente gráfico para a janela Swing.
* Nenhuma biblioteca externa.

### Baixando pelo Navegador

1. No repositório, clique em **Code > Download ZIP**.
2. Extraia a pasta.
3. No Windows, abra **iniciar.bat**. No Linux ou macOS, execute `./executar.sh` na pasta extraída.

O executor procura o JDK em JAVA_HOME, na instalação padrão de Java e no PATH. Caso existam vários JDKs, configure JAVA_HOME para a versão 17 ou superior desejada.

### Clonando o Projeto

```text
git clone https://github.com/eda2-2026/G26_Grafos_EDA2-2026.2.git
cd G26_Grafos_EDA2-2026.2
iniciar.bat          (Windows)
./executar.sh        (Linux ou macOS)
```

A prévia de teste do núcleo continua disponível com `executar.cmd --previa` ou `./executar.sh --previa`.

### Executando pela IDE

Abra a pasta em uma IDE Java, selecione o JDK 17 ou superior, configure `src`, `app`, `demo` e `tests` como diretórios de código-fonte e execute `br.edu.unb.mazerunner.app.JanelaPrincipal`, com a pasta do projeto como diretório de trabalho (para que **Abrir mapa…** comece em `mapas/`).

## Executando os Testes

No Windows, abra **testar.bat** ou execute `executar.cmd --test`. No Linux ou macOS, execute `./executar.sh --test`. As duas suítes rodam em sequência, a partir da pasta do projeto.

Ao todo são **72 testes**, todos sem bibliotecas externas.

**TestesGabriel (36 testes):** bordas, paredes, cópias independentes, caminho mínimo, ciclos, destino inacessível, origem igual ao destino, pausa, reinício, edição e recálculo.

As distâncias da BFS são verificadas em **4.328 consultas** contra um oráculo independente baseado em Floyd-Warshall. Também é exercitada uma grade de **200 × 200 células**. Floyd-Warshall é utilizado apenas nos testes, não no cálculo das rotas da aplicação.

**TestesMaria (36 testes):**

* **DFS:** ordem de exploração determinística, rota válida mais longa que a da BFS, ausência de rota explorando toda a região, origem igual ao destino, grade de 200 × 200 sem recursão, 300 mapas aleatórios em que DFS e BFS concordam sobre a existência de rota e integração com `trocarBusca`.
* **Flood fill:** regiões separadas por paredes, sem diagonais, sem alterar paredes ou posições, recálculo após edição, comparação célula a célula com a BFS em 60 mapas aleatórios e grade de 200 × 200.
* **Arquivos:** formato exato, ida e volta (inclusive 200 × 200), CRLF, conteúdos inválidos com mensagem, arquivo inexistente, grande demais ou com UTF-8 inválido, e preservação do mapa e da posição após erro de leitura.
* **Editor e exemplos:** redimensionamento, limpeza de paredes e propriedades dos três mapas de exemplo.

Os testes de lógica não precisam de janela gráfica. Testes automatizados não substituem a conferência visual dos controles.

## Demonstração Visual

[![Apresentação do Maze Runner — Grupo 26](https://img.youtube.com/vi/DYsvYy8yat8/hqdefault.jpg)](https://youtu.be/DYsvYy8yat8)

**[Assistir à apresentação do projeto no YouTube](https://youtu.be/DYsvYy8yat8)**

Na interface é possível:

1. Desenhar paredes com clique e arraste, mover início e destino e escolher as dimensões.
2. Escolher BFS ou DFS, calcular a rota e distinguir o caminho verde das células exploradas em azul.
3. Iniciar, pausar e avançar o personagem; editar uma passagem da rota e continuar, recalculando da posição atual.
4. Destacar com flood fill a região alcançável e verificar se o destino está nela.
5. Salvar o mapa, reabri-lo e abrir os exemplos; um arquivo inválido mostra a mensagem e mantém o mapa.

**BFS e DFS no mapa com rotas alternativas:** a BFS encontra 24 passos; a DFS, 32.

| BFS | DFS |
| :---: | :---: |
| <img src="docs/img/bfs-rotas-alternativas.png" width="420" alt="BFS no mapa com rotas alternativas" /> | <img src="docs/img/dfs-rotas-alternativas.png" width="420" alt="DFS no mapa com rotas alternativas" /> |

**Flood fill:** no mapa com regiões isoladas, as duas salas fechadas ficam fora da região alcançável. No mapa sem solução, o destino fica fora dela e a navegação informa destino inacessível.

| Regiões isoladas | Sem solução |
| :---: | :---: |
| <img src="docs/img/flood-fill-regioes-isoladas.png" width="420" alt="Flood fill no mapa com regiões isoladas" /> | <img src="docs/img/sem-solucao.png" width="420" alt="Destino inacessível no mapa sem solução" /> |

## Estrutura do Projeto

```text
src/br/edu/unb/mazerunner/
  modelo/        Posicao e Labirinto
  busca/         Busca, BuscaBFS, BuscaDFS e ResultadoBusca
  navegacao/     Navegador, EstadoNavegacao e MetricasNavegacao
  analise/       FloodFill e RegiaoAlcancavel
  persistencia/  ArquivoMapa e ArquivoMapaException
  edicao/        EdicaoMapa (dimensões e limpeza de paredes)
app/           Interface final Swing (JanelaPrincipal, PainelLabirinto, Tema)
demo/          Prévia Swing do núcleo
tests/         TestesGabriel e TestesMaria
mapas/         Três mapas de exemplo (.maze)
docs/          Contratos de integração e capturas de tela
iniciar.bat    Inicializador da interface (Windows)
testar.bat     Executor dos testes (Windows)
executar.cmd   Compilação e seleção do JDK (Windows)
executar.sh    Compilação, interface e testes (Linux e macOS)
VALIDACAO.md   Resultados e limites da validação
```

O núcleo em `src/` não depende de Swing. A interface altera o mapa apenas pelos métodos do navegador e desenha snapshots.

## Limites da Versão

O modelo e a interface aceitam de 1 a 200 linhas e colunas; em grades grandes as células ficam pequenas na tela. Os arquivos guardam apenas o mapa, não a posição do personagem nem resultados de busca. A navegação é simulada, não representa localização geográfica real. O controlador deve ser utilizado em uma única thread; a interface e a prévia usam a thread de eventos do Swing.

## Equipe de Desenvolvimento

| Gabriel Ferreira | Maria Laura Cabral |
| :---: | :---: |
| <img src="https://github.com/diangellis.png" width="120" alt="Gabriel Ferreira" /> | <img src="https://github.com/Maria-Laura-Regis.png" width="120" alt="Maria Laura Cabral" /> |
| [@diangellis](https://github.com/diangellis) | [@Maria-Laura-Regis](https://github.com/Maria-Laura-Regis) |
