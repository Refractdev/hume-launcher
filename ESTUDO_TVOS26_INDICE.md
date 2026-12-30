# Estudo do índice tvOS 26.6 para o tvappOS

Fonte: https://github.com/AazainKhan/tvos-26-decompiled, commit `4e7535d17846621eab21f7fdc859c3a8be5411e1`. O autor identifica o firmware como tvOS 26.6, Apple TV HD AppleTV5,3, build 23L773. O índice é pesquisa independente, não documentação Apple. As tabelas curadas declaram análise de métodos; constantes extraídas automaticamente e nomes de métodos exigem validação. Os prints do utilizador continuam a ser a referência visual. A tabela curada do Control Center também cita um kit de tvOS 18 e outro de iOS 27: nenhum deles comprova valores de tvOS 26 e não são usados abaixo.

As dimensões da fonte estão em pontos (pt), não devem ser consideradas píxeis sem confirmar a escala e a variante standard/scaled na captura e no dispositivo. Valores `constants_seen` não estabelecem necessariamente o significado de cada número. `?` indica resultado não resolvido. Parâmetros de animações são específicos de cada elemento: frequências globais não provam os valores do foco da Home.

## Home e edição

Fonte: [home-edit-jiggle.tsv](https://github.com/AazainKhan/tvos-26-decompiled/blob/4e7535d17846621eab21f7fdc859c3a8be5411e1/index/constants/curated/home-edit-jiggle.tsv), `HBAppGridView`, identificada como análise curada.

- Só a célula em movimento abana; possui foco persistente e é trazida para a frente. O tvappOS atual chama `editing(true)` em todos os cartões em `HomeScreen.startMove`.
- Rotação aditiva: −0,02822 → +0,02822 → −0,02822 radianos (aprox. ±1,62°), em 0,325 s, linear e repetida. A posição tem cinco keyframes: (−1,1), (−1,−2), (−1,0), (1,−1), (−1,1) pt, em 0,325 s. Atualmente `FocusCard.editing` usa ±0,65° e 190 ms por ida, sem deslocamento. Confirmar que a duração de ida e volta da API Android coincide com os 325 ms totais.
- Ao parar, a fonte descreve retorno da apresentação atual ao repouso em 0,0875 s. Cada movimento direcional usa animação de mola de 0,65 s, damping ratio 1,0, com velocidade inicial derivada do gesto; retoma o balanço. O nosso `HOME_MOVE_MS` é 220 ms e usa interpolador fixo. Uma adaptação para D-pad deve preservar interrupção e continuidade; velocidade real do pan não existe no comando digital.
- Confirmação de criação de pasta por sobreposição: escala 0,7 do destino e da célula movida durante 0,3 s. Não extrapolar que todas as ações de criar pasta usem esse gesto.
- Scroll em edição: 0,5 s; recentrar célula numa mudança de estilo: 0,3 s. Redução de movimento deve prevalecer sobre efeitos.

## Ícones, foco e scroll

[HeadBoardHome.tsv](https://github.com/AazainKhan/tvos-26-decompiled/blob/4e7535d17846621eab21f7fdc859c3a8be5411e1/index/constants/HeadBoardHome.tsv) associa `400,240` ao tamanho de um ícone placeholder de loja: apoia a proporção 5:3 para esse recurso, não prova as dimensões apresentadas na Home. Não foi identificado um valor inequívoco de escala de foco da grelha: o nosso 1,23 continua **estimativa**. As entradas FocusEngine e TVUIKit incluem interfaces de foco, movimento e scroll, não revelam por si só curvas, sombras ou parâmetros completos. Usar capturas do mesmo estado para medir foco e ausência de cortes; não aplicar um valor de outra classe.

O índice descreve comportamento dependente de foco e grupos de navegação. Para o nosso `HomeScreen`, `FocusCard` e `MotionValue`, manter um foco visível, retomar animações da posição atual, conservar foco por ecrã e verificar navegação rápida, limites e retorno. A existência desses requisitos no índice por nomes de métodos não prova equivalência da nossa implementação.

## Control Center

Fonte: [control-center-controls.tsv](https://github.com/AazainKhan/tvos-26-decompiled/blob/4e7535d17846621eab21f7fdc859c3a8be5411e1/index/constants/curated/control-center-controls.tsv), complementada por [TVSystemPanelUI.tsv](https://github.com/AazainKhan/tvos-26-decompiled/blob/4e7535d17846621eab21f7fdc859c3a8be5411e1/index/constants/TVSystemPanelUI.tsv).

- Ordem identificada: energia, Wi‑Fi, Não incomodar, áudio/AirPlay, temporizador, comandos de jogos, acessibilidade, restrições e pesquisa. Os atalhos Settings e protetor de ecrã do nosso launcher foram pedidos pelo utilizador e são adaptações explícitas.
- Botão grande de energia: símbolo e título. Wi‑Fi: símbolo, título e linha de valor; áudio e temporizador: símbolo e título; botões pequenos: símbolos centrados sem título visível. Em pills, símbolo à esquerda e texto ao lado. A tabela descreve labels de uma linha e marquee enquanto focados; o nosso divide alguns textos manualmente.
- `defaultPlatterDesiredWidth` 480 pt standard / 520 pt scaled; linha padrão 96/106, curta 80/88, smedium 90/99, muito curta 60/66; espaçamento entre linhas 10 e grupos 20. São constantes de componentes e não provam sozinhas dimensões do painel inteiro em todas as configurações.
- Raio geral 24 pt; linha simples 40; grupo 36; platter 48/64. Sombra focada: raio 30, deslocamento vertical 30/20, opacidade 0,3 segundo tabela curada; desfocada: raio 20 e deslocamento 4, com ramos condicionais na extração automática. Coluna de símbolo padrão 86/96, intervalo símbolo-texto 7; tamanho do glifo 42/48.
- `ShellOverlays.controls` usa 218 unidades de desenho de largura e controlos de 104/105 × 48 unidades; as suas unidades são metade de 1920×1080. Não converter diretamente os valores Apple sem validar a escala. Controlos e sombras devem ser comparados com `referencias/apple-tvos26-control.png`.
- `TVSPAnimator._defaultPropertyAnimator` retorna 0,25 s; não implica que todas as transições do centro tenham essa duração. `propertyAnimatorForTransitionKind...` lista múltiplas constantes sem mapear com segurança cada propriedade.

## Pastas e seletor de apps

- [HeadBoardHome.tsv](https://github.com/AazainKhan/tvos-26-decompiled/blob/4e7535d17846621eab21f7fdc859c3a8be5411e1/index/constants/HeadBoardHome.tsv) associa 0,5 s a vários animadores de abertura/regresso de pastas; não garante que todas as transições de pasta tenham a mesma curva. Comparar com `HomeScreen.enterFolder`, `closeFolder` e `TvStyle.enter`, atualmente animação genérica de 280 ms.
- [PineBoard.tsv](https://github.com/AazainKhan/tvos-26-decompiled/blob/4e7535d17846621eab21f7fdc859c3a8be5411e1/index/constants/PineBoard.tsv) associa 0,5 s ao cancelamento e conclusão do gesto de dispensar e à atualização de foco do seletor. O nosso seletor usa histórico próprio: deslizar para cima remove a entrada, não pode forçar o encerramento de outro app Android comum. As imagens de apps externos também não são capturas reais de janelas. Preservar essa distinção.

## Top Shelf e artes

O índice identifica modelos estáticos, secções, célula com título/legenda/imagem e componente de progresso. Estas interfaces indicam que há apresentações diferentes; não provam posições de uma composição específica. Os valores numéricos em métodos de layout não podem ser associados automaticamente a margens ou tamanhos. Continuar a comparar `TopShelf` e `ShelfArtwork` com os prints, com imagens de origem apropriada e fallback honesto. O índice não contém artwork, logotipos nem a arquitetura de APIs públicas de recomendação entre apps.

## Settings, pesquisa, setup e protetor

- [TVSettings.tsv](https://github.com/AazainKhan/tvos-26-decompiled/blob/4e7535d17846621eab21f7fdc859c3a8be5411e1/index/constants/TVSettings.tsv) identifica classes e valores para operações específicas; a maioria das páginas, cores, dimensões da raiz e foco não está estabelecida. Não tomar valores de calibração ou rede como animações universais das Settings. A captura guardada e a página oficial continuam a prova visual.
- [ca-packages.txt](https://github.com/AazainKhan/tvos-26-decompiled/blob/4e7535d17846621eab21f7fdc859c3a8be5411e1/index/ca-packages.txt) lista pacotes de animação do setup; [animations.tsv](https://github.com/AazainKhan/tvos-26-decompiled/blob/4e7535d17846621eab21f7fdc859c3a8be5411e1/index/animations.tsv) traz propriedades e tempos por pacote. Identificar pacote e camada antes de usar valores; nomes e parâmetros não incluem os elementos visuais.
- Pesquisa e protetor: o índice localiza componentes e classes, mas não foi encontrada neste estudo uma tabela curada que determine a composição completa ou os timings destas telas. Permanecem **não verificados** contra execução real.

## Cuidados de aplicação e prioridades

1. Corrigir edição por célula e animações de 325/87,5 ms, scroll e deslocamento, com opção Reduce Motion. Validar frames e movimentos na TV.
2. Comparar Control Center com a captura oficial, mapear escala pt/unidades e só então adaptar medidas e labels; manter atalhos autorizados.
3. Comparar transições de pasta e seletor com as referências e validar 0,5 s apenas nos métodos correspondentes.
4. Investigar o foco da Home e Top Shelf antes de substituir a escala ou a mola. O README cita molas frequentes (2/300/50 e 1/435/25), mas frequência não atribui esses parâmetros ao foco da Home.
5. Rever Settings, pesquisa, setup e protetor com capturas e índices específicos. Material CoreMaterial e nomes de métodos não permitem reconstruir refração, desfoque ou aparência final. Conservar material pré-desfocado e orçamento de memória da TV.

Este documento é investigação: não certifica equivalência com tvOS, frames por segundo ou execução em Android. Não houve alterações ao código nem validação por screenshots nesta etapa.
