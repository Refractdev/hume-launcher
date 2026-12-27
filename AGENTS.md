# AGENTS.md: regras do launcher (obrigatórias)

## Objetivo
Copiar o tvOS que aparece nos prints. Não estás a desenhar um launcher teu. Estás a reproduzir um que já existe.

## Ordem das fontes (a de cima ganha sempre)
1. Os prints que o utilizador anexou.
2. Documentação oficial da Apple: Human Interface Guidelines (developer.apple.com) e Apple TV User Guide (support.apple.com).
3. Vídeos ou capturas de um tvOS real, da mesma versão dos prints. Identifica sempre a fonte.
4. Sem fonte: usa a solução mais próxima dos prints, marca "NÃO VERIFICADO" e lista no relatório final. Não pares para perguntar.

## Proibido
- Ícones quadrados. No tvOS os ícones de apps são retângulos horizontais de cantos arredondados (proporção 5:3, por exemplo 400x240).
- Padrões Android ou Material Design: ripple, FAB, snackbar, toast, elevação Material, barra de navegação.
- Acrescentar funcionalidades, botões, textos, gradientes, cores ou animações que não estejam nas fontes.
- "Melhorar", simplificar ou reinterpretar o design.
- Reconstruir o projeto do zero ou trocar de stack ou de framework sem autorização.
- Dizer que algo está pronto sem o comparar com o print.
- Fazer commit ou publicar os assets de referência da Apple.

## Assets de referência
- Pesquisa os assets de que precisas (ícones, wallpapers, ecrãs, ícones de sistema) e guarda-os em `referencias/`, com a fonte de cada um em `referencias/FONTES.md`.
- Usa-os como inspiração para criar os assets do projeto.
- Acrescenta `referencias/` ao `.gitignore`.

## Desempenho (a TV é fraca, assume isso)
- Liquid Glass só na aparência. Nada de blur em tempo real, backdrop-filter, refração ou shaders pesados.
- Vidro falso: wallpaper desfocado previamente (imagem estática) e alinhado por trás do painel, camada translúcida, borda fina com brilho, sombra suave.
- Anima apenas transform e opacity.
- Meta: 60 fps. Se um efeito fizer perder fluidez, simplifica o efeito e avisa.

## Layout
- Referência: 1920x1080. Tudo escala proporcionalmente.
- Zona segura: conteúdo principal a 60 do topo e do fundo e a 80 das laterais.

## Forma de trabalhar
- Lê o código existente antes de mudar.
- Sê rápido e poupa tokens: faz todo o pedido de seguida, sem esperar aprovação, e não escrevas relatórios a meio.
- No fim de cada fase, compara com os prints, corrige, faz um commit e segue.
- Só paras se algo bloquear o trabalho ou puder apagar trabalho existente.
- Quando tudo estiver feito, envia capturas de todos os ecrãs alterados, a lista do que ficou diferente e o que está NÃO VERIFICADO.
- Se discordares de uma regra, diz no relatório final. Não a contornes.
