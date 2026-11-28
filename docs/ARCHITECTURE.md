# Arquitetura — HS Eye Utils 1.0.0

O projeto usa Java 25, Fabric API, Loom e Mixins. O núcleo é client-side; Eye Inspect possui um entrypoint comum opcional, sem dependências de classes do cliente no código de servidor.

## Árvore do projeto

```text
src/main/
  java/dev/hs/eyeutils/
    HsEyeUtilsClient.java   # inicialização e teclas
    compat/                # detecção de mods e política de delegação
    config/                # modelo, migração e persistência JSON
    features/              # câmeras, zoom, FOV, pets e matemática
    hud/                   # renderização de indicadores e Inspect
    i18n/                  # resolução de traduções
    inspect/               # provedores, leitura, protocolo cliente/servidor
    mixin/                 # integração com métodos vanilla
    sodium/                # rota opcional para o menu
    ui/                    # telas e editores nativos
  resources/
    fabric.mod.json
    hs_eye_utils.mixins.json
    assets/hs_eye_utils/   # idiomas, ícone e texturas
tests/                    # testes Java independentes e verificações Python
docs/                     # guias, JSON de exemplo e changelogs
```

## Ciclo de vida

`HsEyeUtilsClient.onInitializeClient` carrega a configuração, limpa poses de câmera persistidas indevidamente, registra atalhos, callbacks de tick, HUD e receptores Inspect. O tick processa teclas, alternância/hold e estados de câmera e zoom. A perda de mundo limpa os estados transitórios relevantes. Não introduza dependências Sodium no caminho vanilla.

## Módulos visuais

| Classe | Responsabilidade |
|---|---|
| FreeCameraFeature | Snapshot da pose renderizada anterior à mudança de perspectiva; mantém âncora, yaw e pitch e permite recuperar pose no mesmo mundo. |
| OrbitCameraFeature | Rotação independente, distância, colisão, WASD relativo opcional e mira para interação. |
| CinematicCameraFeature | Presets e custom, suavização temporal de alvo/posição/ângulos, antecipação por velocidade, colisão. |
| ZoomFeature | Ativação, ampliação, scroll, transições e compensação de sensibilidade; memória da última ampliação. |
| FovFeature | Projeção visual e composição com zoom, sem modificar atributos do jogador. |
| PetVisionFeature | Ownership e seleção UUID; visibilidade e cor local de pets carregados. |
| Optics, SpeedCurve, ZoomTimeline, ZoomSections | Matemática de projeção, interpolação, movimento, faders e tempos por trecho. |

As câmeras fixa, livre e cinema são mutuamente exclusivas. A câmera fixa nunca remapeia movimento nem força rotação do avatar. KeyboardInputMixin só delega remapeamento à câmera orbital; MouseHandlerMixin só captura rotação para esse modo. Na câmera cinematográfica, a posição candidata suavizada é separada da posição final limitada por colisão. Não misture essas responsabilidades.

O zoom calcula a projeção pela tangente do meio ângulo; `ZoomSections.Plan` associa duração ao trecho anterior a cada divisor, com um trecho final separado. Os faders alteram a suavização e o plano compila para `ZoomTimeline`. Preserve curvas legadas quando não editadas.

## Mixins

- CameraMixin: FOV, FOV da mão e pose depois do alinhamento vanilla.
- MouseHandlerMixin: scroll de zoom/distância, compensação e captura orbital.
- KeyboardInputMixin: movimento orbital e flags digitais coerentes.
- EntityGlowMixin e LightmapMixin: contorno local e iluminação.
- GameRendererMixin: estabilização visual (bob/hurt conforme modo).
- HungerHudMixin, FoodTooltipMixin e FoodTooltipComponentMixin: prévias de alimento.
- MiningProgressAccessor e FurnaceProgressAccessor: leitura de valores vanilla.

Os alvos e assinaturas dependem da versão Minecraft; confira hs_eye_utils.mixins.json e as fontes mapeadas antes de mudar. Não altere o estado de glowing real no servidor nem aplique poções para implementar efeitos visuais.

## Configuração

`EyeConfig` é o modelo único (schema 15). `normalize()` verifica limites, defaults, cores HEX e migrações. `ConfigManager` usa Gson, grava por arquivo temporário e move atômico quando suportado. Importação valida o JSON antes de substituir, guarda backup e desativa câmeras ativas. Estados de pose não devem ser serializados. Versões futuras de schema são rejeitadas; preserve valores personalizados em migrações.

Fluxo para adicionar uma opção: campo e default em EyeConfig → normalização/migração → consumo pelo módulo → controle nativo e tooltip → traduções nos quatro idiomas → JSON de exemplo e teste.

## Interface e compatibilidade

`SettingsRouter.open` abre `EyeSettingsScreen`, com categorias e rolagem. Editores especializados (timeline, perfis, pets, HUD, Inspect, transferência JSON) operam a mesma configuração. `SodiumIntegration` implementa um único external page que abre o menu nativo. Sodium é opcional em runtime e compileOnly no build. Não crie menus duplicados.

`CompatibilityPolicy` define delegação Zoomify/AppleSkin/Camera Utils a partir de mod IDs; Jade é detectado no pipeline e na tela de Inspect. O módulo de Inspect deixa de renderizar e enviar pedidos com Jade presente. Preferências são preservadas para uma futura desinstalação; o atalho Inspect ainda existe na base 1.0.0.

## Eye Inspect

`TargetInspector` constrói e renderiza o painel com dados locais e snapshots de rede válidos. `LocalInspectProviders` e `ResourceInspection` separam a leitura dos dados; `InspectClient`, `InspectProtocol` e `InspectServer` cuidam do canal opcional. Consulte [Eye Inspect](EYE_INSPECT.md) para regras de alcance, permissões e versões de protocolo.

## Recursos e idiomas

`Lang.tr` e Component.translatable usam os arquivos lang/ (pt_br, en_us, es_es, es_mx). Preserve a paridade de chaves e placeholders. O fallback é inglês. O Gradle expande a versão de fabric.mod.json e renomeia sprites para IDs minúsculos somente na saída. Veja [HUD_ASSETS](HUD_ASSETS.md).

A versão é definida em gradle.properties. Para alterações, siga [CONTRIBUTING](../CONTRIBUTING.md) e [TESTING](TESTING.md).
