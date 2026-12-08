# Validação do Maze Runner

## Versão integrada

BFS, DFS, flood fill, interface final e persistência estão na `main`, a partir do merge `f68d6d6` do PR #1. São **72 testes**, sem bibliotecas externas.

## Conferência em Windows

Na revisão final, as duas suítes passaram com **JDK 26**, compilando com `--release 17`:

- 36 testes de Gabriel: modelo, BFS, navegação e 4.328 consultas confrontadas com Floyd-Warshall.
- 36 testes de Maria: DFS, flood fill, editor, arquivos e 360 mapas aleatórios comparados com BFS.
- Grades de 200 × 200, ausência de rota, origem igual ao destino, troca de estratégia e recálculo.
- Leitura/gravação em disco, conteúdos inválidos e preservação do mapa após erro.

Uma cópia limpa dos arquivos versionados foi extraída em uma pasta nova com espaços no nome, sem classes compiladas. O executor foi chamado a partir de outra pasta, sem `JAVA_HOME`, e compilou e aprovou os **72 testes**. Isso verifica independência dos caminhos do workspace e do build anterior.

## Máquinas independentes

O workflow [Testes Java 17](https://github.com/eda2-2026/G26_Grafos_EDA2-2026.2/actions/workflows/testes.yml) executa `executar.cmd --test` em Windows e `sh executar.sh --test` em Linux, com **Temurin JDK 17** em executores hospedados do GitHub.

Cada resultado fica registrado no link acima. A matriz testa compilação e lógica; não abre a interface gráfica.

## Interface

- A janela integrada foi aberta no Windows.
- O vídeo e as capturas de `docs/img/` mostram o editor, buscas, navegação e exemplos.
- Na validação anterior da parte de Maria, registrada em Linux com OpenJDK 21 e Xvfb, houve cliques simulados para editor, buscas, movimento/pausa, recálculo, flood fill e abertura/salvamento. Esse registro é separado da matriz automática atual.
- Abrir a janela e passar nos testes de lógica não equivale a validar todos os controles, resoluções ou configurações de tela.

## Explicação do vídeo

A transcrição automática de [DYsvYy8yat8](https://youtu.be/DYsvYy8yat8) foi comparada com o código. A explicação principal corresponde ao modelo em grade, BFS com fila, predecessores, DFS com pilha, flood fill sem parada no destino e custo linear no total de células.

O README esclarece duas distinções: a DFS segue ordem determinística, não sorteia movimentos; e o flood fill implementado usa BFS a partir da posição atual do personagem. A escolha BFS/DFS na interface é da busca de rota. A conferência de transcrição não substitui uma avaliação audiovisual completa.

## Limites

- macOS não foi executado nesta conferência.
- Os jobs não testam a aparência do Swing nem a integração com o sistema de janelas.
- O programa exige JDK 17+ e ambiente gráfico para abrir a janela.
- O tempo exibido na interface não é um benchmark de desempenho.
