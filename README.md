# 🧭 Maze Runner

**Navegação em labirintos com BFS, DFS e flood fill.**

Trabalho 4 · Grupo 26 · Estruturas de Dados 2 · Universidade de Brasília · 2026.2

[![Testes Java 17](https://github.com/eda2-2026/G26_Grafos_EDA2-2026.2/actions/workflows/testes.yml/badge.svg)](https://github.com/eda2-2026/G26_Grafos_EDA2-2026.2/actions/workflows/testes.yml)

[Vídeo](#-apresentação) · [Executar](#-como-executar) · [Usar](#-como-usar) · [Algoritmos](#-algoritmos-e-representação) · [Testes](#-testes-e-validação) · [Equipe](#-equipe)

## 🎯 Objetivo

Representar o problema de encontrar uma rota em um ambiente com corredores e obstáculos. O Maze Runner permite editar um labirinto, escolher início e destino e acompanhar um personagem seguindo o caminho calculado. Quando o mapa muda, a navegação pode ser recalculada a partir da posição atual.

## 🎬 Apresentação

[![Apresentação do Maze Runner — Grupo 26](https://img.youtube.com/vi/DYsvYy8yat8/hqdefault.jpg)](https://youtu.be/DYsvYy8yat8)

**[Assistir à apresentação do projeto no YouTube](https://youtu.be/DYsvYy8yat8)**

| Trecho | Conteúdo |
| --- | --- |
| [0:01 — Teoria](https://www.youtube.com/watch?v=DYsvYy8yat8&t=1s) | Grafo, BFS, predecessores, DFS, flood fill e complexidade |
| [2:03 — Demonstração](https://www.youtube.com/watch?v=DYsvYy8yat8&t=123s) | Editor, buscas, navegação, recálculo e mapa de exemplo |
| [4:42 — Complemento](https://www.youtube.com/watch?v=DYsvYy8yat8&t=282s) | Ferramentas, marcadores e velocidade |

## 🚀 Como executar

### Pré-requisitos

* **JDK 17 ou superior**, incluindo `java` e `javac`. Apenas um JRE não é suficiente.
* Ambiente gráfico para a janela Swing.
* Nenhuma biblioteca externa.

### Baixando pelo Navegador

1. No repositório, clique em **Code > Download ZIP**.
2. Extraia a pasta.
3. No Windows, abra **iniciar.bat**. No Linux ou macOS, execute `sh executar.sh` na pasta extraída.

O executor procura o JDK em JAVA_HOME, na instalação padrão de Java e no PATH. Caso existam vários JDKs, configure JAVA_HOME para a versão 17 ou superior desejada.

### Clonando o Projeto

```sh
git clone https://github.com/eda2-2026/G26_Grafos_EDA2-2026.2.git
cd G26_Grafos_EDA2-2026.2
```

No Windows, abra `iniciar.bat` ou execute `.\iniciar.bat` no PowerShell. No Linux/macOS, execute `sh executar.sh`.


A prévia de teste do núcleo continua disponível com `executar.cmd --previa` ou `sh executar.sh --previa`.

Usar `sh executar.sh` também funciona quando o ZIP não preserva a permissão de execução. No Linux/macOS, mantenha o JDK em `JAVA_HOME` ou `java` e `javac` no `PATH`. No Windows, instalações fora da pasta padrão também podem ser encontradas por essas configurações.

### Executando pela IDE

Abra a pasta em uma IDE Java, selecione o JDK 17 ou superior, configure `src`, `app`, `demo` e `tests` como diretórios de código-fonte e execute `br.edu.unb.mazerunner.app.JanelaPrincipal`, com a pasta do projeto como diretório de trabalho (para que **Abrir mapa…** comece em `mapas/`).

## 🎮 Como usar

A janela começa com uma grade vazia de **13 × 21**. Os mapas são fictícios; desenhe seu cenário ou abra um exemplo da pasta `mapas/`.

| Ação | Controle |
| --- | --- |
| Criar obstáculos | **Parede**, com clique ou arraste |
| Remover obstáculos | **Apagar** ou botão direito do mouse |
| Mover marcadores | **Início** ou **Destino**, depois clique em uma célula livre |
| Alterar o tamanho | **Dimensões…**, de 1 × 1 a 200 × 200 |
| Escolher a busca | **BFS** ou **DFS** |
| Encontrar o caminho | **Calcular rota** |
| Movimentar | **Iniciar / continuar**, **Pausar** e **Um passo** |
| Analisar a conectividade | **Destacar com flood fill** |
| Reutilizar um mapa | **Salvar mapa…** e **Abrir mapa…** |

**Editar pausa o movimento e invalida a rota.** Ao continuar, a busca parte da posição atual. Mover o início reinicia o personagem; mover o destino preserva sua posição. Início, destino e posição do personagem não podem virar parede.

**Limpar rota** preserva o mapa e a posição do personagem. **Limpar paredes** mantém início e destino. **Nova grade vazia** cria outro mapa com marcadores padrão.

## 🗺️ Mapas de exemplo

As medidas consideram cada mapa original, a partir do início e sem edições. A pasta `mapas/` traz três cenários de exemplo, abertos pelo botão **Abrir mapa…**:

| Mapa | Situação | BFS | DFS | Flood fill a partir do início |
| --- | --- | --- | --- | --- |
| `rotas-alternativas.maze` | Três barreiras com duas passagens cada (ciclos) | 24 passos | 32 passos | 244 de 244 células livres |
| `sem-solucao.maze` | Destino dentro de uma sala fechada | sem rota | sem rota | 208 de 243; destino fora da região |
| `regioes-isoladas.maze` | Há rota, mas duas salas fechadas não são alcançáveis | 30 passos | 42 passos | 204 de 228; destino na região |

## 📸 Interface

**BFS e DFS no mapa com rotas alternativas:** a BFS encontra 24 passos; a DFS, 32.

| BFS | DFS |
| :---: | :---: |
| <img src="docs/img/bfs-rotas-alternativas.png" width="420" alt="BFS no mapa com rotas alternativas" /> | <img src="docs/img/dfs-rotas-alternativas.png" width="420" alt="DFS no mapa com rotas alternativas" /> |

**Flood fill:** no mapa com regiões isoladas, as duas salas fechadas ficam fora da região alcançável. No mapa sem solução, o destino fica fora dela e a navegação informa destino inacessível.

| Regiões isoladas | Sem solução |
| :---: | :---: |
| <img src="docs/img/flood-fill-regioes-isoladas.png" width="420" alt="Flood fill no mapa com regiões isoladas" /> | <img src="docs/img/sem-solucao.png" width="420" alt="Destino inacessível no mapa sem solução" /> |

## 🧠 Algoritmos e representação

Cada **célula livre é um vértice** e cada passagem ortogonal é uma **aresta de custo 1**. O grafo é não direcionado e sem pesos. As vizinhanças são calculadas pelas coordenadas da grade, na ordem **cima, direita, baixo e esquerda**, sem diagonais.

| Algoritmo | Estrutura | Objetivo | Parada |
| --- | --- | --- | --- |
| **BFS — busca em largura** | Fila | Menor número de passos | Retirar o destino ou esgotar a fila |
| **DFS — busca em profundidade** | Pilha explícita | Caminho possível, sem garantia de mínimo | Retirar o destino ou esgotar a pilha |
| **Flood fill — preenchimento de região** | Fila, neste código | Toda a região alcançável | Esgotar a fila, mesmo após alcançar o destino |

### BFS e reconstrução

A BFS começa na origem e explora seus vizinhos por camadas, usando uma fila. Cada célula é marcada quando entra na fila, evitando enfileiramentos repetidos. O predecessor registra de onde cada célula foi alcançada.

Ao retirar o destino da fila, o caminho é reconstruído pelos predecessores, do destino até a origem. Como todos os movimentos têm custo 1, a BFS encontra a rota com menos passos.

O caminho inclui origem e destino; a quantidade de passos é o tamanho da lista menos um. Se origem e destino coincidirem, são zero passos. Quando não há conexão, a aplicação informa destino inacessível.

### DFS e ordem de exploração

A DFS usa uma pilha explícita (sem recursão), com as mesmas convenções da BFS: a célula é marcada como visitada ao entrar na pilha e registrada como explorada ao sair dela. Os vizinhos são empilhados na ordem inversa, para que "cima" seja processado primeiro.

Por seguir um caminho até o fim antes de voltar, a DFS encontra uma rota sempre que ela existe e termina mesmo com ciclos, mas a rota não é necessariamente a menor. No mapa `rotas-alternativas`, por exemplo, a BFS faz 24 passos e a DFS, 32. A interface nunca apresenta a rota da DFS como mínima.

**A DFS não escolhe ao acaso:** com o mesmo mapa, origem, destino e ordem de vizinhos, seu resultado é determinístico. Uma rota diferente da BFS decorre da ordem de exploração.

### Flood fill e origem da região

O flood fill parte da posição atual do personagem e marca, com uma fila, todas as células livres conectadas a ela, usando a mesma vizinhança ortogonal do modelo. Cada célula é marcada uma única vez. Ele apenas lê um snapshot do mapa: não altera paredes nem posições.

Na interface, a região é pintada e uma mensagem informa quantas células são alcançáveis e se o destino está entre elas. Se não estiver, nenhuma busca encontrará rota. A região é recalculada a cada edição.

Em termos gerais, flood fill pode usar BFS ou DFS. **Neste projeto, sempre usa uma fila (BFS)**; a seleção BFS/DFS da interface muda apenas a busca de rota. O preenchimento parte da posição atual do personagem, que inicialmente coincide com o início.

### Complexidade e métricas

* Na notação de grafos, **V** é a quantidade de vértices (células livres) e **E** é a quantidade de arestas (passagens entre vizinhas). BFS, DFS e flood fill custam **O(V + E)** em tempo e **O(V)** em memória auxiliar, considerando as estruturas de visita do grafo.
* Neste projeto, os vetores auxiliares abrangem toda a grade, inclusive as paredes. Definindo **n = linhas × colunas**, o tempo e a memória da implementação são **O(n)**: cada célula tem no máximo quatro vizinhos, de modo que V e E são limitados por uma constante vezes n. O modelo, a cópia do mapa, o desenho e a leitura ou gravação de um arquivo também têm custo O(n).
* Um avanço do personagem no controlador: **O(1)**. Copiar e desenhar o mapa têm custos separados.
* Vértice explorado é aquele retirado da fila (BFS) ou da pilha (DFS) para processamento.
* Passos percorridos são acumulados até reiniciar ou substituir mapa/origem; recalcular não zera esse contador.
* O tempo disponível no resultado mede a busca e a reconstrução, sem incluir a animação. Não constitui um benchmark comparativo.

Reconstruir uma rota de **k** posições custa **O(k)**.

## 💾 Arquivos de mapa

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

Ao abrir, o arquivo é validado por inteiro antes de substituir o mapa: tamanho (máximo de 128 KiB), cabeçalho e versão, dimensões de 1 a 200 (antes de alocar a grade), número e largura das linhas, símbolos, e início e destino dentro da grade e fora de paredes. Se algo estiver errado, uma mensagem explica o problema (com o número da linha, quando se aplica) e o mapa aberto não muda. Depois de carregar, o personagem começa na origem.

## ✅ Testes e validação

No Windows, abra **testar.bat** ou execute `executar.cmd --test`. No Linux ou macOS, execute `sh executar.sh --test`. As duas suítes rodam em sequência, a partir da pasta do projeto.

Ao todo são **72 testes**, todos sem bibliotecas externas.

**TestesGabriel (36 testes):** bordas, paredes, cópias independentes, caminho mínimo, ciclos, destino inacessível, origem igual ao destino, pausa, reinício, edição e recálculo.

As distâncias da BFS são verificadas em **4.328 consultas** contra um oráculo independente baseado em Floyd-Warshall. Também é exercitada uma grade de **200 × 200 células**. Floyd-Warshall é utilizado apenas nos testes, não no cálculo das rotas da aplicação.

**TestesMaria (36 testes):**

* **DFS:** ordem de exploração determinística, rota válida mais longa que a da BFS, ausência de rota explorando toda a região, origem igual ao destino, grade de 200 × 200 sem recursão, 300 mapas aleatórios em que DFS e BFS concordam sobre a existência de rota e integração com `trocarBusca`.
* **Flood fill:** regiões separadas por paredes, sem diagonais, sem alterar paredes ou posições, recálculo após edição, comparação célula a célula com a BFS em 60 mapas aleatórios e grade de 200 × 200.
* **Arquivos:** formato exato, ida e volta (inclusive 200 × 200), CRLF, conteúdos inválidos com mensagem, arquivo inexistente, grande demais ou com UTF-8 inválido, e preservação do mapa e da posição após erro de leitura.
* **Editor e exemplos:** redimensionamento, limpeza de paredes e propriedades dos três mapas de exemplo.

Os testes de lógica não precisam de janela gráfica. Testes automatizados não substituem a conferência visual dos controles.

### Verificação em outros ambientes

O [GitHub Actions](https://github.com/eda2-2026/G26_Grafos_EDA2-2026.2/actions/workflows/testes.yml) compila e executa essas suítes com **JDK 17 em Windows e Linux**, em máquinas independentes do computador de desenvolvimento. Os jobs de lógica não precisam de janela gráfica.

Os resultados, ambientes e limites estão em **[VALIDACAO.md](VALIDACAO.md)**. macOS não faz parte da matriz automática.

## 🗂️ Organização do código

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
.github/       Verificação automática Windows/Linux
iniciar.bat    Inicializador da interface (Windows)
testar.bat     Executor dos testes (Windows)
executar.cmd   Compilação e seleção do JDK (Windows)
executar.sh    Compilação, interface e testes (Linux e macOS)
VALIDACAO.md   Resultados e limites da validação
```

O núcleo em `src/` não depende de Swing. A interface altera o mapa apenas pelos métodos do navegador e desenha snapshots.

## 👥 Equipe

| Gabriel Ferreira | Maria Laura Cabral |
| :---: | :---: |
| <img src="https://github.com/diangellis.png" width="120" alt="Gabriel Ferreira" /> | <img src="https://github.com/Maria-Laura-Regis.png" width="120" alt="Maria Laura Cabral" /> |
| [@diangellis](https://github.com/diangellis) | [@Maria-Laura-Regis](https://github.com/Maria-Laura-Regis) |

### Responsabilidades

- **Gabriel:** modelo, BFS, reconstrução, controlador de navegação, métricas, contratos e testes do núcleo.
- **Maria Laura:** interface e editor finais, DFS, flood fill, persistência, mapas de exemplo e respectivos testes.
- **Dupla:** integração, revisão, documentação e apresentação.

## 📌 Limites

O modelo e a interface aceitam de 1 a 200 linhas e colunas; em grades grandes as células ficam pequenas na tela. Os arquivos guardam apenas o mapa, não a posição do personagem nem resultados de busca. A navegação é simulada, não representa localização geográfica real. O controlador deve ser utilizado em uma única thread; a interface e a prévia usam a thread de eventos do Swing.
