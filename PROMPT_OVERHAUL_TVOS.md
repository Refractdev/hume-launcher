# Overhaul do launcher: cópia fiel do tvOS

Lê o AGENTS.md antes de tudo. Os prints anexados mandam. Melhora o projeto que já existe, sem o reconstruir.

## Fase 0: auditoria rápida (notas curtas, sem relatório)
1. Lê o repositório e diz qual é a stack atual.
2. Para cada print: nome do ecrã, versão do tvOS (se der para saber) e tudo o que se vê (grelha, número de colunas, medidas relativas à largura, cantos, cores, texto, ícones, estado de foco).
3. Compara com o launcher atual e faz uma tabela: ecrã | o que está no print | o que temos | o que mudar.
4. Lista o que falta nos prints e pesquisa nas fontes permitidas. Dá o link de cada facto.
5. Separa numa lista tudo o que ficou NÃO VERIFICADO.

Guarda os assets de referência como diz o AGENTS.md e passa logo à fase 1.

## Ecrãs a cobrir
- Home Screen: fila de cima, grelha de apps e pré-visualização de conteúdo por trás quando uma app da fila de cima está em foco (swipe para cima abre em ecrã inteiro)
- Menu de contexto de uma app
- Modo de edição (mover apps)
- Pastas: criar, mudar o nome, mover para dentro e para fora; a pasta desaparece quando sai a última app
- Seletor de apps abertas
- Control Center
- Definições e todos os submenus visíveis nos prints
- Pesquisa e teclado
- Protetor de ecrã
- Apps internas que já existem no launcher (FaceTime, Fitness, etc.)

Para cada um, segue os prints. Onde não houver print, pesquisa. Onde não houver fonte, usa o mais próximo dos prints e marca NÃO VERIFICADO.

## Interações (comportamento do tvOS)
| Ação | Resultado |
|---|---|
| Direções | Move o foco; o item focado cresce ligeiramente |
| OK | Abre o item |
| Manter OK numa app | Menu com opções, incluindo Edit Home Screen |
| Edit Home Screen | Arrastar a app com as direções; OK guarda |
| Move to > New Folder | Cria uma pasta |
| Voltar | Ecrã anterior |
| Manter Voltar | Vai para a Home |
| Botão TV duas vezes | Seletor de apps; OK abre, swipe para cima força o fecho, Voltar sai |
| Manter botão TV | Control Center |

Atenção ao Android: o botão Home é reservado pelo sistema. Uma app normal, mesmo sendo o launcher, não consegue captar o "manter Home" de forma fiável. Para os dois gestos do botão TV, escolhe outro botão que o comando tenha, implementa e indica-o no relatório final. No protótipo web, usa teclas do teclado e documenta quais.

## Foco (a parte mais importante)
- Há sempre um e só um elemento em foco.
- O item focado cresce, ganha sombra e um brilho suave; os ícones com camadas têm efeito de parallax.
- A escala, a duração e a curva vêm de vídeo ou documentação. Se não as conseguires confirmar, escolhe a mais próxima do tvOS e marca como NÃO VERIFICADA.
- Ao voltar a um ecrã, o foco regressa ao item onde estava.

## Visual
- Ícones: retângulos horizontais 5:3 com cantos arredondados. Nunca quadrados.
- Fundo: o wallpaper, desfocado onde os prints o mostrarem assim.
- Vidro falso conforme o AGENTS.md.
- Tipografia: a mais parecida que já esteja disponível no projeto. Não faças commit de ficheiros de fontes da Apple.

## Fases (todas seguidas, sem parar)
1. Base: escala 1920x1080, zona segura, cores, vidro falso
2. Home Screen e sistema de foco
3. Menu de contexto, modo de edição e pastas
4. Control Center e seletor de apps
5. Definições e pesquisa
6. Protetor de ecrã e apps internas
7. Passagem final de consistência: procura tudo o que ainda pareça Android

## Verifica em cada fase antes de seguir
- [ ] O resultado bate com o print
- [ ] Todos os itens se usam só com direções, OK e Voltar
- [ ] O foco nunca se perde
- [ ] Não há blur em tempo real
- [ ] Os testes passam e a navegação continua fluida

## Entrega final
Só quando tudo estiver feito: capturas de cada ecrã alterado ao lado do print respetivo, diferenças e lista NÃO VERIFICADO.

Começa já.
