# Plano de polimento visual — tvappOS / referência tvOS 26

**Estado:** implementação de polimento aplicada ao launcher existente; APK `0.26.0-preview.2` compilado e assinado. A comparação visual na TV física continua por validar porque este ambiente não tem um AVD configurado nem ligação ADB ao aparelho.

**Referência alvo:** tvOS 26. As gravações de tvOS 27.3 encontradas no arquivo ficam fora deste plano.

**Pasta usada pelo app:** `assets/artwork/`. A pasta vazia `artwork/` que eu tinha criado na raiz foi removida, conforme pediste.

## 1. Como foi feita a comparação

Comparei a estrutura e os métodos existentes no checkout local com o pacote de imagens do utilizador em `inspiration/drive-archive/` e com os segmentos tvOS 26 dos dois vídeos arquivados abaixo. A comparação atual é de código e referências guardadas; **não é uma captura ao vivo da TV**, porque não foi obtido um screenshot do dispositivo nesta etapa. Não vou descrever como confirmado algo que o material não mostra.

Referências de vídeo disponíveis localmente:

- `inspiration/drive-archive/tvOS 26 is Out! - Every New Feature! - zollotech (1080p, h264).mp4`: 00:45–00:53 Home/Top Shelf e grelha; 01:40 perfis; 02:15 raiz de Settings; 02:35 Settings de Screen Saver; 03:20 seletor de Aerials; 04:10 lista AirPlay; 07:30–08:20 Top Shelf com filas de conteúdo. O vídeo tem elementos do apresentador sobrepostos e a perspetiva limita medições rigorosas.
- `inspiration/drive-archive/tvOS 26 First Look! Transparent UI Magic - TechTopia (1080p, h264).mp4`: 00:00–00:04 Home, arte e grelha; cerca de 00:05–00:08 Search e painel lateral; cerca de 00:12 grelha. É uma gravação vertical da TV com perspetiva, por isso serve para forma, hierarquia e sequência, não para medir píxeis com precisão.
- `inspiration/drive-archive/*.PNG` e imagens HEIC: referências visuais fornecidas pelo utilizador. Usá-las como guia visual; a origem de cada uma tem de ser registada antes de a chamar captura oficial.

Os valores atuais abaixo vêm do código e de comentários existentes. São valores de implementação, não prova de medidas da Apple. Valores alvo que não possam ser lidos de referência fiável são **APROXIMAÇÃO** e continuam por confirmar na TV.

## 2. Estado atual observado no código

| Área | O que já existe | Diferença concreta que o polimento tem de resolver |
|---|---|---|
| Base e foco | `Ui` trabalha numa tela lógica 960×540, correspondente ao canvas 1920×1080; `FocusCard` tem spring redirecionável, escala, sombra/elevação e parallax. `ShellMotion` centraliza escalas e tempos. | O foco e o scroll precisam de ser avaliados como uma composição: clipping nas extremidades, transição entre Top Shelf e grelha, repetição rápida do D-pad e saída de overlays. A escala Home atual é 1,23; preservá-la como valor de trabalho até medir uma referência comparável, sem alegar que é um número oficial. |
| Home/dock | `HomeScreen.render()` constrói grelha de seis colunas (cinco em ícones grandes), linha superior, dock/material e labels; seleção da primeira fila chama o Top Shelf. | O material do dock pode ficar separado visualmente do wallpaper; falta confirmar que arte, crop e ponto focal continuam coerentes ao mover foco. A borda, o brilho, os labels e a passagem entre filas precisam de comparação em TV e de verificação de cortes. |
| Top Shelf/arte | `TopShelf.select()` pede arte por app; `ShelfArtwork` combina preferência local, catálogo, fotos, sugestões Android TV e fallback de marca. O Top Shelf já roda itens a cada 12 s quando há mais de um e permite avançar/recuar. | Cobertura e qualidade do catálogo variam por app; fallback pode virar um ícone grande em vez de uma composição editorial. Falta ingestão simples de lotes do utilizador, seleção consistente por app, gestão de lifecycle e prova de que o timer para/recomeça corretamente quando a superfície deixa de estar visível. |
| Pastas/edição | `HomeLayout` persiste ordem e pastas, move itens, retira apps e elimina pasta vazia. A Home desenha miniaturas com ícones horizontais 5:3. | Validar máscara e proporção final dos ícones internos em captura: a miniatura, o crop e o clipping podem fazer um tile 5:3 parecer quadrado. Rever continuidade de movimento e foco depois de guardar/cancelar, sobretudo na última app de uma pasta. |
| Overlays | `ShellOverlays` tem seletor de perfil, menu de app/pasta, Control Center e app switcher; Control Center lê sessões de mídia Android reais quando permitido. | Existem estilos e tamanhos diferentes por tipo de overlay. O Control Center atual organiza categorias em tabs textuais e ícones; precisa de comparação com a faixa visual do tvOS, estados reais por controlo e navegação sem atalhos fictícios. O switcher mostra histórico do launcher, não controla todas as apps Android como o sistema. |
| Settings | `SettingsActivity.render()` usa título centrado, ilustração grande à esquerda e lista à direita, com páginas e restauração de linha focada. | A composição de raiz está encaminhada, mas páginas internas continuam a depender de uma lista genérica e de hand-offs Android. Falta dar identidade visual às páginas tvOS visíveis nas referências, mantendo claro quando o Android assume. O fundo gradiente plano não acompanha o material/wallpaper de referência. |
| Pesquisa | `SearchPanel` tem query, microfone Android quando disponível, teclado horizontal, resultados locais e pesquisa opcional de títulos. | O overlay aplica tint escuro forte (`0xE10E1922`); hierarquia de query/teclado/resultados e o estado da sidebar precisam de ser comparados com os segmentos 00:05–00:08. Search local e pesquisa de títulos não podem parecer o mesmo serviço se usam fontes diferentes. |
| Protetor de ecrã | `ScreenSaverPickerActivity` tem sidebar, seleção/ocultação, cinco paisagens, fotos locais e opção de vídeo NASA; `ScreenSaverScene` trata apresentação. | O picker atual usa cinco cartões em grelha e categorias limitadas. A referência em 03:20 mostra uma página de escolha de Aerials com categoria à esquerda e miniaturas à direita. Rever affordance de pré-visualização, esconder/mostrar, seleção atual e retorno à Home; evitar forçar um estilo genérico de lista Android. |
| Setup | `SetupActivity` tem seis etapas: boas-vindas, perfil, apps visíveis, preferência visual, permissões/Home e conclusão. | Funcionalidade e ordem já existem, mas apresentação usa título grande, lista de escolhas e progresso em pontos. O plano preserva todas as escolhas e melhora composição, foco e transições; etapas que não têm prova tvOS serão adaptação tvappOS, não apresentadas como ecrãs Apple. |

## 3. Plano de implementação

### Fase A — inventário visual e base comum

1. Capturar, sem iniciar automaticamente no dispositivo do utilizador, as superfícies acessíveis no ambiente de desenvolvimento e manter uma matriz de estados. Se o ambiente não tiver emulador/TV disponível, usar screenshots de preview do projeto e marcar “sem validação na TV”.
2. Comparar o mesmo estado e proporção: repouso, foco, OK, retorno e navegação rápida. Guardar as referências do utilizador como referência, não as embutir no APK.
3. Rever `TvStyle`, `ShellStyle`, `ClassicMaterial`, `FocusCard` e `ShellMotion` como uma única base. Preservar 1920×1080 lógico, safe area já documentada no `AGENTS.md`, 5:3 para ícones e áreas de desenho que não cortem a escala de foco.
4. Centralizar no `ShellMotion` os valores que hoje estão espalhados. Cada duração/curva sem evidência de tvOS 26 fica identificada como aproximação; interromper uma animação deve redirecionar do valor atual, sem saltar para o início.
5. Corrigir material estático: recorte do wallpaper por coordenadas da tela, alinhamento entre camadas, tonalidade por superfície, contorno fino e sombra. Sem blur em tempo real, refração pesada ou shader. O blur de fundo é uma imagem previamente desfocada e alinhada ao wallpaper.

**Arquivos principais:** `Ui.java`, `TvStyle.java`, `ShellStyle.java`, `ClassicMaterial.java`, `FocusCard.java`, `ShellMotion.java`, `MainActivity.java`.

### Fase B — Home, ícones, dock e foco

1. Em `HomeScreen.render()`, validar a linha superior, linhas abaixo, labels, estado selecionado e dock em tamanhos normal/grande. Registar as caixas antes/depois do foco em coordenadas de 1920×1080; não mudar 1,23 sem comparação lado a lado.
2. Corrigir áreas de clipping e sobreposição em `FocusCard` e contentores da grelha. O foco tem de manter o centro ótico, sombra e iluminação sem tapar vizinhos nem cortar o próprio ícone. O parallax fica discreto e só em assets com camadas verdadeiras; imagens planas não recebem parallax falso.
3. Fazer o dock e o painel de fundo partilharem o mesmo alinhamento de wallpaper. Reduzir o aspeto de placa opaca usando o material estático definido na Fase A, sem inventar transparência de lente. Confirmar contraste em wallpaper claro e escuro.
4. Auditar os masters do icon pack e os mapeamentos em `IconPack.java`/ferramentas de build. Corrigir fontes de baixa resolução, padding desigual, logos deformados e máscaras. Todos os ícones mantêm 5:3; os tiles internos de pastas, switcher e dock usam o mesmo asset e máscara de app, nunca uma miniatura quadrada diferente.
5. Para cada marca, aceitar apenas arte/logótipo que já esteja no projeto ou que o utilizador forneça e possa usar. Não misturar arte de uma marca com outra. Fallback sem arte é material neutro do app, não poster emprestado.

**Arquivos principais:** `HomeScreen.java`, `HomeLayout.java`, `FocusCard.java`, `IconPack.java`, `MainActivity.java`, `res/` e `tools/build_iconpack*.py`.

### Fase C — biblioteca de artwork e rotação automática

1. Usar `assets/artwork/` como entrada e biblioteca runtime, conforme a correção do utilizador. Os 10 JPEGs recebidos já estão nesta pasta e entram no APK através do catálogo. Os ficheiros auxiliares `__MACOSX` não foram importados.
2. O catálogo associa visualmente Marvel a Disney+, F1 e The Odyssey a Apple TV, Spider-Verse a Netflix, James Bond a Prime Video, Batman/Superman a Max, GTA VI a Arcade e a montanha a Gallery. Estas associações são agrupamentos visuais; disponibilidade em cada serviço não foi verificada.
3. As imagens mantêm resolução original, sem upscaling nem redimensionamento. Duas tinham o marcador final JPEG ausente; restaurei só o marcador, sem alterar pixels ou dimensões. `sources.json` regista origem do utilizador e dimensões. A proveniência/licença original não foi verificada.
4. Expandir `ShelfArtwork.forApp()` e o catálogo para carregar uma sequência curada por app. Ao focar app A, o Top Shelf só mostra/roda artwork de A; ao focar B, troca para a sequência de B. Não fazer rotação aleatória global nem trocar os ícones da grelha.
5. Reutilizar o timer de 12 s existente como valor inicial, mas cancelar quando Home perde visibilidade, o utilizador abre overlay/Settings/app, entra no screen saver ou muda de perfil. Ao regressar, retomar pela app focada e evitar reiniciar uma transição já em curso. O dwell final e o crossfade serão confirmados por vídeo/captura; se não houver evidência, ficam **APROXIMAÇÃO**.
6. As teclas esquerda/direita continuam a permitir percorrer manualmente a arte se o Top Shelf tiver várias peças; cima expande, baixo regressa à grelha, OK abre o destino real. Sem destino disponível, a arte não deve fingir que abriu um serviço.

**Arquivos principais:** `TopShelf.java`, `ShelfArtwork.java`, `assets/artwork/catalog.json`, `assets/artwork/sources.json`, `MainActivity.java`. O catálogo agora inclui os 10 artworks recebidos; o comportamento Java da rotação não foi alterado.

### Fase D — pastas, menu de contexto e edição

1. Usar `HomeLayout` como fonte de verdade para ordem e pertença. Não reescrever dados: manter IDs e preferências atuais.
2. Em `HomeScreen` e no menu de `ShellOverlays`, validar: manter OK abre contexto; mover para pasta cria/seleciona destino; mover para fora atualiza imediatamente; última app retirada apaga a pasta; cancelar preserva ordem. Restaurar foco à app/pasta que acionou a operação.
3. Reestilizar a superfície e as ações do menu usando material estático e estados de foco legíveis. Eliminar aparência de AlertDialog Android nos menus próprios; diálogo do sistema Android fica reconhecível como hand-off inevitável.
4. Em edição, a direção move o item e OK guarda; Voltar cancela ou confirma conforme o fluxo já existente, sem deixar foco órfão. Verificar extremidades da linha, auto-scroll e retorno após exclusão.
5. Comparar capturas de pastas fechadas/abertas e de foco. A referência disponível não demonstra estes estados com fidelidade suficiente; posições e animações específicas ficam **APROXIMAÇÃO** até haver prova tvOS 26.

**Arquivos principais:** `HomeScreen.java`, `HomeLayout.java`, `ShellOverlays.java`, `TvDialog.java`, `ShellMotion.java`.

### Fase E — Control Center, perfis e app switcher

1. Control Center: redesenhar a hierarquia da faixa superior e do painel a partir das referências aprovadas. O vídeo 04:10 é uma lista AirPlay, não prova do Control Center; não usar esse frame como prova do painel. Separar General, Playing, Audio e Profiles apenas quando houver estado real para mostrar.
2. Preservar os atalhos de Settings e Screen Saver. Exibir Wi‑Fi, áudio, DND/timer e mídia somente quando o estado ou ação correspondente é real no Android; ocultar ou desativar com texto claro o que a plataforma não expõe. Manter Now Playing associado a `MediaSession` real.
3. Aperfeiçoar blur/tint por trás do painel com imagem estática alinhada. Rever largura, gaps, símbolos, foco e retorno. Evitar tabs de texto com aspeto de app mobile se a referência apresentar uma faixa compacta de ícones.
4. Perfis: manter avatar/foco, destino “Manage Profiles” e foco restaurado. Corrigir recorte do avatar e consistência dos estados ativos sem adicionar contas Apple/iCloud.
5. Switcher: preservar o histórico real do launcher e a capacidade de abrir um item. Mostrar screenshot somente para superfície tvappOS capturada; para app externo usar a identidade visual/ícone do próprio app. A app normal Android não consegue forçar o fecho de apps externas como o switcher do sistema: isso permanece limite da plataforma.

**Arquivos principais:** `ShellOverlays.java`, `RecentSnapshots.java`, `MediaWatchService.java`, `Profiles.java`, `ClassicMaterial.java`.

### Fase F — Settings, Search e diálogos próprios

1. Settings root: partir da composição já existente (título, ilustração, lista) e comparar com 02:15. Corrigir escala/posição relativa, peso do título, espessura das linhas, highlight branco e fundo. O frame de vídeo é referência real mas não permite declarar píxeis oficiais exatos.
2. Criar composições por família de página em vez de aplicar uma única coluna genérica: General/Appearance, Video and Audio, Screen Saver, Apps, Profiles, Network e System. Manter dados e destinos existentes. Cada hand-off para Settings Android deve ser explicitamente tratado como integração Android, não como página tvOS.
3. Em `SearchPanel`, comparar query, teclado de uma linha, separadores/resultados e sidebar com 00:05–00:08 e screenshots do utilizador. Baixar o tint somente após comparar legibilidade com wallpaper claro/escuro. Foco no teclado e resultado tem de sobreviver à abertura e fecho do detalhe.
4. Auditar `TvDialog` e chamadas internas: seleção, confirmação, nome, lista de apps e detalhes de título. Substituir formato Android genérico por superfícies próprias só onde o fluxo pertence ao launcher; não tentar imitar prompts de permissões do sistema.
5. Manter teclado D-pad, mic de reconhecimento Android se disponível e indicação precisa de disponibilidade. Não criar Siri.

**Arquivos principais:** `SettingsActivity.java`, `SearchPanel.java`, `TvDialog.java`, `TvStyle.java`, `ShellStyle.java`.

### Fase G — Screen Saver, setup e consistência

1. Screen Saver picker: manter as categorias e media existentes, redesenhar a organização para apresentar categoria, pré-visualização, estado atual e ocultação com foco previsível. O vídeo 03:20 mostra categoria à esquerda e tiles de Aerials à direita; a aplicação tem cinco imagens locais hoje. Não criar Aerials Apple protegidos nem alegar equivalência de catálogo.
2. Revisar entrada, pausa, tecla para avançar/voltar, preview e retorno à Home. `ScreenSaverScene` deve respeitar visibilidade e preferências, e o wallpaper anterior deve ser restaurado sem flash.
3. Setup: conservar as seis etapas, permissões, seleção de apps e escolhas. Tornar foco inicial, ações primária/secundária, progresso e transição de etapa consistentes com a base visual. O desenho do setup tvappOS é **adaptação**, porque não há prova de que tvOS 26 tenha este mesmo fluxo.
4. Fazer uma ronda de consistência por todos os ecrãs da app que não são placeholders: proporção 5:3, máscaras, alinhamento, fonte Inter existente, cores, padding, foco, texto comprido, voltar e estados vazios. Não alterar os placeholders de Music, Gallery, FaceTime, Arcade e Fitness.

**Arquivos principais:** `ScreenSaverPickerActivity.java`, `ScreenSaverActivity.java`, `ScreenSaverScene.java`, `SetupActivity.java`, `TvStyle.java`, `ShellMotion.java`.

## 4. Critérios de aceite

- Não há ícones quadrados em dock, grelha, pasta, diálogo ou switcher; confirmar por screenshot, incluindo foco.
- Foco não some em nenhum ciclo D-pad → OK → Voltar; nenhuma escala corta tile ou label.
- Fundo, dock e overlays usam o mesmo mapa de wallpaper onde se sobrepõem; blur é estático, sem blur ao vivo.
- Top Shelf troca apenas conteúdo ligado ao app focado; sequência automática e navegação manual não competem; timer para quando a superfície não está ativa.
- Artwork não é ampliado para alegar resolução superior e tem dono/origem/focal point no catálogo.
- Control Center mantém Settings e Screen Saver; mídia e estados vêm da sessão/Android, não de valores inventados.
- Settings e Search mantêm posição de foco e scroll ao voltar; os hand-offs Android são identificados.
- Pastas continuam a preservar estado e desaparecem quando ficam vazias.
- Sem regressão dos placeholders ou dos dados atuais do utilizador.

## 5. O que exige validação posterior

- A perspetiva e compressão dos vídeos não permitem obter medições exatas de escala, raio ou curva. Escala Home 1,23 permanece a hipótese de implementação existente até sobrepor duas imagens equivalentes.
- Os segmentos locais não mostram de forma suficiente menus de contexto, pastas, Control Center completo, ordem das animações, timings e várias páginas de Settings. Marcar esses alvos **APROXIMAÇÃO** até receber prova melhor.
- Sem TV/ADB nesta etapa, não dá para certificar cadência de frames, navegação com o comando físico, decoder de vídeo, performance ou integração de sistema no aparelho real.
- Os 10 artworks enviados foram importados. A associação visual por app está registada, mas a disponibilidade dos títulos nos serviços não foi verificada. Outras imagens futuras devem entrar em `assets/artwork/` com proveniência registada.

## 6. Resultado da implementação

### Alterações aplicadas

- Centralizei tempos de foco, transições, carregamento e pausas no `ShellMotion.java`. Foco de ícones manteve escala de trabalho 1,23; esse número continua **APROXIMAÇÃO**, não medição oficial.
- Corrigi o alinhamento e recorte do material translúcido com a imagem de fundo e mantive o desfoque pré-calculado, sem blur em tempo real. `Reduce Transparency` continua a produzir uma superfície opaca.
- A Home pausa a rotação do Top Shelf quando o foco desce para a grelha ou quando Search/overlays tomam a tela; retoma ao regressar. Transições de entrada, arte e rótulos usam a mesma curva de assentamento.
- Ícones externos sem banner horizontal agora recebem um tile 5:3 neutro que mantém o símbolo centrado sem o esticar. Banners declarados pelo próprio app têm prioridade. Miniaturas de pastas continuam em 5:3.
- O seletor de wallpaper e o protetor de ecrã incluem a paisagem enviada “Mountain at Sunset”. O seletor mostra estado atual/oculto, seleciona com OK e mantém Preview/Hide no menu de contexto.
- Settings usa wallpaper desfocado estático nas páginas internas, grupos de General, rótulos/valores de sistema e indicadores de navegação também nas linhas com valor. Os destinos que dependem do Android continuam a abrir as definições reais do aparelho ou identificam indisponibilidade.
- Reduzi a cobertura escura do Search e apliquei a curva comum de movimento aos detalhes, diálogo e transições que já existiam.
- Os placeholders Music, Gallery, FaceTime, Arcade e Fitness não foram alterados.

### Artwork do utilizador

- Os dez ficheiros recebidos estão em `assets/artwork/`; `catalog.json` associa sequências às apps e `sources.json` identifica a origem do arquivo enviado. As imagens são carregadas em resolução adequada à vista, sem criar uma versão de resolução maior.
- A disponibilidade dos títulos em cada serviço e os direitos originais de cada imagem não foram verificados. As associações no catálogo são agrupamentos visuais.
- A credencial TMDB guardada localmente não aparece no DEX nem nos nomes dos ficheiros incluídos no APK.

### Verificação feita neste ambiente

- `./build.sh` concluiu com JDK 17 e Android SDK 34; criou e assinou `build/tvos-home.apk`.
- `apksigner verify --verbose` confirmou assinatura APK v2/v3 com um signatário; `aapt dump badging` confirmou pacote `com.tvappos.launcher`, versão `0.26.0-preview.2`, código `260002` e min SDK 24.
- Não instalei nem executei o launcher. O SDK tem o binário de emulator, mas não há AVD; não há captura real nova da UI nem teste no comando/TV.

### O que continua por verificar

- Geometria final, escala 1,23, curvas/durações, blur, clipping e transições contra screenshots equivalentes de tvOS 26 e contra a TV física.
- Fluxos de menu/pasta, troca rápida de foco, apps externas, permissões, vídeo e desempenho sob memória limitada no hardware alvo.
- Fallbacks dos intents de Android TV em diferentes fabricantes. Restrições e fecho de apps externas permanecem limites do Android.
- Capturas lado a lado e vídeos de interação. Não são apresentados como feitos enquanto o ambiente não conseguir executar a UI.
