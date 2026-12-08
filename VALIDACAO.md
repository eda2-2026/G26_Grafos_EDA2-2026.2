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

## Validação da parte de Maria e da integração

Em 07/12/2026, com a branch `maria/etapas` atualizada com a `main`, as duas suítes passaram em Linux com OpenJDK 21, compilando com `--release 17`: **36 testes de Gabriel e 36 de Maria**, executados por `./executar.sh --test`. A compilação com `-Xlint:all` não gerou avisos.

### Cobertura da parte de Maria

- DFS: ordem de exploração, rota válida e não necessariamente mínima, ausência de rota, origem igual ao destino, 200 × 200 sem recursão e 300 mapas aleatórios comparados com a BFS quanto à existência de rota.
- Flood fill: regiões separadas, sem diagonais, sem alterar o mapa, recálculo após edição e comparação célula a célula com a BFS em 60 mapas aleatórios.
- Arquivos: ida e volta, conteúdos inválidos com mensagem e preservação do mapa e da posição após erro de leitura.
- Integração com o navegador: troca BFS/DFS preservando a posição, recálculo da posição atual e substituição do mapa após leitura válida.

### Revisão da integração

- A interface usa apenas os métodos públicos do `Navegador` descritos em `docs/INTEGRACAO.md`. Nenhum arquivo do núcleo de Gabriel (`modelo/`, `navegacao/`, `BuscaBFS`, `ResultadoBusca`, `demo/`, `TestesGabriel`) foi alterado pela parte de Maria.
- A interface final foi aberta em servidor gráfico virtual (Xvfb), com cliques simulados por um programa auxiliar que não faz parte do projeto. Foram conferidos: editor com arrasto e marcadores protegidos, BFS e DFS, movimento e pausa, bloqueio e recálculo, destino inacessível, flood fill, abrir exemplo, arquivo inválido com mensagem, e salvar e reabrir. As capturas de `docs/img/` vêm dessa execução.

### Limites

- `executar.cmd`, usado por `iniciar.bat` e `testar.bat`, passou a compilar `app/`, abrir a interface final e rodar as duas suítes, mas não pôde ser executado no Windows neste ambiente. Precisa ser conferido no Windows antes da entrega.
- Os cliques na janela foram simulados; a conferência manual dos botões em tela real faz parte do ensaio do vídeo.
