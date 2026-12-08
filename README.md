# Maze Runner - Navegação em Labirintos com Grafos

## Objetivo do Projeto

Representar o problema de encontrar uma rota em um ambiente com corredores e obstáculos. O Maze Runner permite editar um labirinto, escolher início e destino e acompanhar um personagem seguindo o caminho calculado. Quando o mapa muda, a navegação pode ser recalculada a partir da posição atual.

Trabalho 4 do **Grupo 26**, da disciplina de **Estruturas de Dados 2**, no semestre **2026.2**.

## Características dos Dados e da Arquitetura

* **Mapa:** grade de células livres e paredes, com início e destino editáveis.
* **Grafo:** não direcionado e sem pesos; cada célula livre é um vértice e cada passagem ortogonal é uma aresta de custo 1.
* **Vizinhanças:** cima, direita, baixo e esquerda, nessa ordem. Não há movimentos diagonais.
* **Busca atual:** BFS implementada com fila, visitados e predecessores, com reconstrução da rota mínima em número de passos.
* **Navegação:** iniciar, pausar, continuar, avançar um passo e reiniciar na origem.
* **Recálculo:** uma edição efetiva invalida a rota; ao continuar, a nova busca parte da posição atual do personagem.
* **Métricas:** passos planejados, vértices explorados, passos percorridos e passos restantes.
* **Interface de teste:** prévia gráfica em Java Swing, separada do núcleo.
* **Integração:** contrato comum de busca para incorporar a DFS sem reescrever o controlador de navegação.

### Origem dos Dados

A prévia abre um mapa de exemplo definido no projeto. O usuário pode alterar paredes, início e destino ou criar uma grade vazia. Os mapas representam ambientes fictícios. Nesta versão, os dados ficam em memória durante a execução.

## Divisão de Responsabilidades

### Gabriel Ferreira

* Modelo do labirinto, coordenadas, vizinhanças e validações.
* Implementação da BFS e reconstrução do caminho mínimo.
* Controlador de navegação, pausa, reinício e recálculo.
* Definição das métricas e contratos de integração.
* Testes do modelo, BFS e navegação.

### Maria Laura Cabral

Responsabilidades da segunda parte, em desenvolvimento na branch `maria/etapas`:

* Implementação da DFS pelo contrato comum de busca.
* Flood fill para destacar a região alcançável.
* Editor definitivo e seleção das dimensões do mapa.
* Salvamento e carregamento de mapas.
* Visualização final e testes dessas funcionalidades.

A branch `maria/etapas` contém a implementação inicial da interface e do editor. A versão desta branch principal publica o núcleo de BFS e navegação e sua prévia de teste; a integração da interface definitiva permanece separada.

### Responsabilidade Compartilhada

* Integração e revisão das duas partes.
* Testes do fluxo completo da aplicação.
* Documentação e apresentação do trabalho.

## Como Funciona a Busca em Largura

A BFS começa na origem e explora seus vizinhos por camadas, usando uma fila. Cada célula é marcada quando entra na fila, evitando enfileiramentos repetidos. O predecessor registra de onde cada célula foi alcançada.

Ao retirar o destino da fila, o caminho é reconstruído pelos predecessores, do destino até a origem. Como todos os movimentos têm custo 1, a BFS encontra a rota com menos passos.

O caminho inclui origem e destino; a quantidade de passos é o tamanho da lista menos um. Se origem e destino coincidirem, são zero passos. Quando não há conexão, a aplicação informa destino inacessível.

### Complexidade e Métricas

* Na notação de grafos, **V** é a quantidade de vértices (células livres) e **E** é a quantidade de arestas (passagens entre vizinhas). A BFS custa **O(V + E)** em tempo e **O(V)** em memória auxiliar, considerando as estruturas de visita do grafo.
* Neste projeto, os vetores auxiliares abrangem toda a grade, inclusive as paredes. Definindo **n = linhas × colunas**, o tempo e a memória da implementação são **O(n)**: cada célula tem no máximo quatro vizinhos, de modo que V e E são limitados por uma constante vezes n. O modelo, a cópia do mapa e o desenho também têm custo O(n).
* Um avanço do personagem no controlador: **O(1)**. Copiar e desenhar o mapa têm custos separados.
* Vértice explorado é aquele retirado da fila para processamento.
* Passos percorridos são acumulados até reiniciar ou substituir mapa/origem; recalcular não zera esse contador.
* O tempo disponível no resultado mede a busca e a reconstrução, sem incluir a animação. Não constitui um benchmark comparativo.

## Como Baixar e Executar

### Pré-requisitos

* JDK 17 ou superior.
* Ambiente gráfico para a janela Swing.
* Nenhuma biblioteca externa.

### Baixando pelo Navegador

1. No repositório, clique em **Code > Download ZIP**.
2. Extraia a pasta.
3. No Windows, abra **iniciar.bat**.

O executor procura o JDK em JAVA_HOME, na instalação padrão de Java e no PATH. Caso existam vários JDKs, configure JAVA_HOME para a versão 17 ou superior desejada.

### Clonando o Projeto

```text
git clone https://github.com/eda2-2026/G26_Grafos_EDA2-2026.2.git
cd G26_Grafos_EDA2-2026.2
iniciar.bat
```

### Executando pela IDE

Abra a pasta em uma IDE Java, selecione o JDK 17 ou superior, configure src e demo como diretórios de código-fonte e execute br.edu.unb.mazerunner.demo.PreviaLocal.

## Executando os Testes

No Windows, abra **testar.bat** ou execute:

```text
executar.cmd --test
```

A suíte atual contém **36 testes**. Inclui bordas, paredes, cópias independentes, caminho mínimo, ciclos, destino inacessível, origem igual ao destino, pausa, reinício, edição e recálculo.

As distâncias da BFS são verificadas em **4.328 consultas** contra um oráculo independente baseado em Floyd-Warshall. Também é exercitada uma grade de **200 × 200 células**. Floyd-Warshall é utilizado apenas nos testes, não no cálculo das rotas da aplicação.

Os testes do núcleo não precisam de janela gráfica. Testes automatizados não substituem a conferência visual dos controles.

## Demonstração Visual

[![Apresentação do Maze Runner — Grupo 26](https://img.youtube.com/vi/DYsvYy8yat8/hqdefault.jpg)](https://youtu.be/DYsvYy8yat8)

**[Assistir à apresentação do projeto no YouTube](https://youtu.be/DYsvYy8yat8)**

Na prévia gráfica é possível:

1. Calcular uma rota e distinguir o caminho verde das células exploradas em azul.
2. Avançar o personagem manualmente ou iniciar a animação.
3. Pausar e editar uma passagem da rota.
4. Continuar, recalculando da posição atual.
5. Reposicionar início e destino e verificar a ausência de caminho quando a região fica isolada.

As ferramentas básicas de edição da prévia permitem testar o núcleo. A interface definitiva será integrada à segunda parte.

## Estrutura do Projeto

```text
src/br/edu/unb/mazerunner/
  modelo/      Posicao e Labirinto
  busca/       Busca, BuscaBFS e ResultadoBusca
  navegacao/   Navegador, EstadoNavegacao e MetricasNavegacao
demo/          Prévia Swing do núcleo
tests/         Testes do modelo, BFS e navegação
docs/          Contratos de integração
iniciar.bat    Inicializador da prévia
testar.bat     Executor de testes
executar.cmd  Compilação e seleção do JDK
VALIDACAO.md  Resultados e limites da validação
```

## Limites da Versão

A versão inicial contém o núcleo de BFS e navegação e uma prévia de teste. DFS, flood fill, arquivos, escolha de dimensões pela interface e editor definitivo ainda dependem da integração da segunda parte.

O modelo aceita de 1 a 200 linhas e colunas; a prévia fornece uma grade de 13 × 21. A navegação é simulada, não representa localização geográfica real. O controlador deve ser utilizado em uma única thread; os controles da prévia usam a thread de eventos do Swing.

## Equipe de Desenvolvimento

| Gabriel Ferreira | Maria Laura Cabral |
| :---: | :---: |
| <img src="https://github.com/diangellis.png" width="120" alt="Gabriel Ferreira" /> | <img src="https://github.com/Maria-Laura-Regis.png" width="120" alt="Maria Laura Cabral" /> |
| [@diangellis](https://github.com/diangellis) | [@Maria-Laura-Regis](https://github.com/Maria-Laura-Regis) |
