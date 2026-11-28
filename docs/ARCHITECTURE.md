> Atualização v0.6.1: a camada visual permanece client-side; o novo entrypoint comum InspectServer fornece dados opcionais de máquinas. Consulte TESTE_V061.md.

# HS Eye Utils v0.3.0 — Arquitetura

## Organização

- `config/EyeConfig` é a única fonte da configuração; `ConfigManager` normaliza e salva JSON de forma transacional. Schema 3 migra `Zoom.transitionSeconds` do schema 2 para fade-in/out.
- `features` separa sistemas C/B/G, FOV, zoom, visão de pets. Somente dados de pose temporários são mantidos em memória; âncora C é limpa ao trocar de mundo.
- `mixin/CameraMixin` injeta pose das três câmeras depois de `Camera.alignWithEntity` e FOV após `calculateFov`. Bob/hurt cancelados somente com C ligado; `MouseHandlerMixin` altera scroll/rotação do zoom e B.
- `ui/EyeSettingsScreen` usa componentes nativos; `PetSelectionScreen` persiste UUID de pets próprios; `HudLayoutScreen` edita posições normalizadas para não depender da resolução.
- `hud/EyeHud` desenha indicadores e os dados `FoodProperties` do item da mão principal pela API Fabric HUD.
- `sodium/SodiumIntegration` implementa `ConfigEntryPoint`; **nenhuma referência a classe do Sodium é feita durante a inicialização vanilla**. Com Sodium presente, páginas nativas são exibidas pela interface de vídeo do Sodium. Listas dinâmicas/posicionamento e HEX são telas auxiliares abertas a partir das páginas da integração.

## Limites e decisões

- Outline: `Entity.isCurrentlyGlowing()` e `getTeamColor()` alterados **somente no cliente**, não o efeito real da entidade. UUID de dono deve corresponder à do jogador; pets de outros jogadores não são destacados.
- Vidro: filtro de obstrução local ignora IDs de blocos contendo `glass` quando `ignoreGlass=true`, nos modos condicionais, sem transformar vidro em parede. O modo sempre ativo continua ativo em qualquer circunstância.
- O zoom funciona modificando apenas FOV e compensação de mouse; retorno suavizado continua depois de soltar tecla.
- O movimento B está implementado de forma inicial usando yaw da câmera no giro do avatar quando WASD é pressionado, e não como física separada. Compatibilidade com animações e outros mods deve ser testada.
- A câmera cinematográfica não altera posição de rede ou da entidade; somente a transformação local.
- O preview de comida exibe nutrição e saturação *teóricas do item*; não leva em conta comida consumida, saturação atual, limites ou efeitos extras.
- Não há suporte a rastrear pets que não estejam carregados ou a sincronizar a lista com servidores.

## Validação

`python tests/verify_source.py` verifica recursos estáticos, JSON, mixins e ausência de mutação de glowing no servidor. Não é teste compilado. Use `./gradlew clean build` e `./gradlew runClient` no JDK 25; repetir com `-PtestSodium=true`.

Na v0.8.2, `SettingsRouter.open` sempre abre `EyeSettingsScreen`. `openSodium` é uma rota explícita e protegida por detecção do mod, usada pelo botão da aba Visão; a integração de vídeo permanece opcional. Os dois menus usam a mesma instância de configuração e arquivo JSON. A luneta é renderizada com `GuiGraphicsExtractor.blit`, enquanto os demais indicadores usam o atlas de sprites de GUI.
