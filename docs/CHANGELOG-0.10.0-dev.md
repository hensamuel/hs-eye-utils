# 0.10.0-dev — experimental

- Câmera B: restaurado o caminho de movimentação relativo à câmera da 0.8.2; mira ao interagir somente quando parado, mantendo filtro de mouse e colisão. Regressão ainda precisa de teste no jogo.
- HUD: ícones padrão 16 px; visão noturna usa sprite vanilla `mob_effect/night_vision`; zoom usa luneta vanilla; Pet ESP preservado. Preferências DOTS explícitas permanecem.
- Tooltip de alimentos: fome e saturação visual, desligável; usa atlas AppleSkin (squeek502, Unlicense), suprimido se AppleSkin instalado. Componentes FOOD padrão, sem garantir integração com APIs alimentares de outros mods.
- Zoom: curva única de velocidade em pontos ordenados; clique adiciona, arraste modifica, clique direito remove pontos internos. A integral normalizada produz progresso monotônico; curva nula usa avanço linear. Até 30 pontos no editor, tempos separados. Configs antigas preservam tempos e substituem curvas Bézier pelo padrão.
- Câmeras: Alt esquerdo + scroll ajusta a distância de terceira pessoa/órbita até 100 blocos; atalho de recuperar câmera fixa precisa ser atribuído em Controles; a posição é válida apenas no mesmo mundo. Quatro perfis personalizados com geometria, FOV (0–29 = herdado), suavização, colisão e enquadramento; acessíveis via Mais opções na aba Cinema e página externa Sodium. Camera Utils delega distância vanilla, zoom e câmera fixa; não desativa a órbita ou o cinema exclusivo do HEU. Implementação própria, sem copiar código ARR.
- Inspect v3: consulta de conteúdo somente leitura, até 54 slots, IDs e quantidades (não NBT). Baús simples/duplos, barris, shulkers, funis, dispensadores/ejetores, fornalhas. Servidor dedicado requer `-Dhs_eye_utils.inspect.containers=true`, somente se administrador autorizar a visualização. Não usar em servidor com proteção de baús de plugins sem integração específica. Servidor integrado por padrão. Sem acesso em servidor vanilla ou HEU v2; containers desconhecidos de mods não são consultados por segurança. Exige alcance, alvo direto, chunk carregado e ausência de trava/loot pendente. Preview configurável e ao agachar por padrão.
- Licença The Unlicense, créditos de terceiros preservados.

## Validação pendente no jogo
Compilar com JDK 25 e Gradle da máquina do usuário; testar menus com e sem Sodium 0.9.2/0.9.3, Iris compatível, AppleSkin, Zoomify, Camera Utils, Jade. Testar W/A/S/D/diagonais, mouse + ataque, F5, montaria, elytra; curvas interrompidas e scroll; GUI pequena; tooltip com alimentos vanilla/modded; inventários vazios, cheios, duplos, trancados, loot pendente, servidores sem suporte. Esta é uma versão de desenvolvimento, não uma release validada.

## Testes locais
- 15 verificações estruturais, 6 executáveis de testes Java independentes do Minecraft e análise sintática dos 50 arquivos Java. JDK 21 disponível no ambiente, sem Gradle/JDK 25/dependências Minecraft. Não equivale a build funcional.
