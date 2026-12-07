# Validação

Em 06/12/2026, os 36 testes do núcleo passaram em Windows com JDK 26, compilando com `--release 17`.

A suíte foi executada novamente em 07/12/2026, antes da publicação do restante do núcleo, com os mesmos 36 testes aprovados. Essa verificação se refere à parte de Gabriel; a branch `maria/etapas` não foi alterada.

## Cobertura

- Modelo: dimensões, bordas, paredes, marcadores, vizinhança ortogonal e cópias independentes.
- BFS: caminho mínimo, ciclos, ausência de rota, origem igual ao destino e reconstrução do percurso.
- Verificação independente: 4.328 consultas confrontadas com Floyd-Warshall em mapas pequenos. Esse algoritmo é usado somente como oráculo nos testes.
- Escala: busca em grade livre de 200 × 200 células, sem recursão.
- Navegação: pausa, avanço, reinício, troca de mapa/origem/destino, invalidação e recálculo a partir da posição atual.
- Integração: aceitação de uma estratégia de teste com rota válida mais longa e rejeição de caminho inválido.

## Executar

No Windows, abra `testar.bat` ou execute `executar.cmd --test`.

## Limites

Os testes não dependem de janela gráfica. A prévia Swing foi aberta e inspecionada visualmente, mas a suíte não automatiza todos os cliques nem todas as resoluções de tela. Não foram executados testes em outros sistemas operacionais. DFS, flood fill e arquivos ainda não estão integrados nesta versão.
