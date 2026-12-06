<p align="center">
  <img src="src/main/resources/assets/hs_eye_utils/icon.png" alt="HS Eye Utils" width="128">
</p>

<h1 align="center">HS Eye Utils</h1>
<p align="center">Seu mundo. Seu ângulo. Sua visão.</p>
<p align="center">by HS_Artist</p>
<p align="center">
  <a href="https://github.com/hensamuel/hs-eye-utils/releases">Releases</a> ·
  <a href="#english">English</a> ·
  <a href="CONTRIBUTING.md">Contribuir</a> ·
  <a href="docs/README.md">Documentação</a>
</p>
<p align="center">
  <img alt="Version 1.1.0-dev" src="https://img.shields.io/badge/Version-1.1.0--dev-6300C2">
  <img alt="Minecraft 26.3" src="https://img.shields.io/badge/Minecraft-26.3-578B35">
  <img alt="Fabric, NeoForge e Forge" src="https://img.shields.io/badge/Loaders-Fabric%20%7C%20NeoForge%20%7C%20Forge-D9C5A5">
  <img alt="Unlicense" src="https://img.shields.io/badge/License-Unlicense-lightgrey">
</p>

**HS Eye Utils** é um mod de utilidades visuais, câmeras e interface para Minecraft Java Edition. Personalize sua experiência sem depender de vários mods para cada função. O menu nativo funciona com ou sem Sodium. Nenhum build depende do Sodium ou do Maven Modrinth.

**Versão 1.1.0-dev:** em desenvolvimento para Fabric, NeoForge e Forge. A primeira publicação no Modrinth e CurseForge será a 1.1.0 estável, após validação de paridade. A 1.0.0 permanece disponível apenas no GitHub. Consulte as [notas da versão](docs/CHANGELOG-1.1.0.md).

## Funcionalidades

| Recurso | O que oferece |
|---|---|
| Visão noturna | Melhor visibilidade no escuro, sem aplicar efeito de poção. |
| Pet Vision | Contorno dos seus próprios pets carregados, filtro individual, alcance, cor e modos de visibilidade. |
| Zoom | Ampliação de até 128×, scroll, memória da última ampliação, sensibilidade e timeline de entrada/saída com divisores e faders. |
| Super FOV | Campo de visão ampliado sem alterar velocidade ou atributos do jogador. |
| Câmera fixa | Congela posição e ângulo no mundo; o jogador continua usando WASD e mouse vanilla. |
| Câmera livre | Terceira pessoa independente com movimento relativo à câmera e distância configurável. |
| Cinema | Presets, perfis personalizados, colisão e suavização adaptativa para movimento, elytra e montarias. |
| HUD | Indicadores editáveis, ícones, cores, posição e prévias de alimentação/saturação. |
| Eye Inspect | Informações de blocos, entidades, vida, armadura, mineração, máquinas e inventários quando disponíveis. |

## Instalação

Instale Minecraft Java **26.3** com Java 25 e escolha apenas um modloader. Após o lançamento da 1.1.0, baixe o JAR correspondente em [Releases](https://github.com/hensamuel/hs-eye-utils/releases).

| Modloader | Arquivo | Dependências |
|---|---|---|
| Fabric | `hs-eye-utils-1.1.0+mc26.3-fa.jar` | Fabric Loader 0.20.1 e Fabric API |
| NeoForge | `hs-eye-utils-1.1.0+mc26.3-nf.jar` | NeoForge 26.3.0.118 |
| Forge | `hs-eye-utils-1.1.0+mc26.3-fo.jar` | Forge 26.3-66.1.8 |

Coloque somente o JAR do seu modloader na pasta `mods` (e Fabric API no Fabric). Inicie o jogo e pressione **K** para abrir o menu.

O mod funciona no cliente. A integração do menu Sodium está implementada no Fabric; os adaptadores de rede e provedores de inventário, energia e fluidos do Eye Inspect estão implementados nos três loaders e aguardam validação em jogo. Não há garantia de compatibilidade com servidores dedicados nos novos loaders. Veja [suporte multiplataforma](docs/MULTILOADER.md) e [Eye Inspect](docs/EYE_INSPECT.md).

## Atalhos padrão

Todos podem ser remapeados nas configurações de controles do Minecraft.

| Tecla | Função |
|---|---|
| K | Menu HS Eye Utils |
| N | Visão noturna |
| P | Pet Vision |
| Z | Zoom (segurar por padrão; roda para ampliar/reduzir) |
| V | Super FOV |
| C | Câmera fixa |
| B | Câmera livre |
| G | Cinema |
| I | Eye Inspect |
| Alt esquerdo + roda | Distância da terceira pessoa/câmera livre |
| Sem tecla atribuída | Recuperar última pose fixa (no mesmo mundo) |

Alguns atalhos são omitidos quando a função é delegada a outro mod.

## Compatibilidade

| Mod opcional | Integração |
|---|---|
| Sodium | Atalho opcional na interface de vídeo no Fabric, resolvido em execução. O menu nativo e a compilação são independentes do Sodium nos três loaders. |
| Jade | Eye Inspect deixa de renderizar e consultar dados; Jade assume a inspeção. |
| Zoomify | Assume o zoom. |
| AppleSkin | Assume a prévia de alimentação e saturação. |
| Camera Utils | Assume zoom (quando Zoomify não estiver presente) e câmera fixa. |

Os demais módulos continuam independentes. A compatibilidade com qualquer combinação de mods e versões não é garantida.

## Configuração e idiomas

O menu usa categorias, rolagem, sliders, tooltips e telas de personalização. As preferências ficam em `config/hs-eye-utils.json` (schema 15). A exportação/importação JSON está disponível no menu, com backup antes da importação; os atalhos vanilla não são incluídos. Consulte o [exemplo de configuração](docs/hs-eye-utils.example.json).

Idiomas: português brasileiro (`pt_br`), inglês (`en_us`), espanhol da Espanha (`es_es`) e espanhol do México (`es_mx`).

## Desenvolvimento

- [Preparar ambiente, compilar e executar](docs/DEVELOPMENT.md)
- [Suporte multiplataforma](docs/MULTILOADER.md)
- [Arquitetura e responsabilidades dos módulos](docs/ARCHITECTURE.md)
- [Eye Inspect e protocolo de servidor](docs/EYE_INSPECT.md)
- [Assets do HUD](docs/HUD_ASSETS.md)
- [Testes e checklist de release](docs/TESTING.md)
- [Guia de contribuição](CONTRIBUTING.md)
- [Índice de documentação e histórico](docs/README.md)

JDK 25 e o Gradle Wrapper são necessários para compilar. Os resultados ficam em `build/libs/`, `neoforge/build/libs/` e `forge/build/libs/`. Python é usado somente para ferramentas de desenvolvimento.

## Licença e créditos

Código sob [The Unlicense](LICENSE). O atlas de saturação do AppleSkin pertence a squeek502 e contribuidores; os créditos e as referências de comportamento estão em [THIRD_PARTY_NOTICES](src/main/resources/THIRD_PARTY_NOTICES.md).

---

## English

**HS Eye Utils** is a visual, camera and HUD utility mod for Minecraft Java Edition 26.3 for Fabric, NeoForge and Forge. Version 1.1.0-dev is under development; the stable 1.1.0 is planned as the first Modrinth and CurseForge release.

Features include night vision, owned-pet highlighting, adjustable zoom up to 128× with a timeline editor, extended FOV, frozen world-space camera, independent third-person camera, cinematic presets and profiles, customizable HUD, food previews and Eye Inspect.

Install the matching `-fa`, `-nf` or `-fo` JAR on Java 25. Fabric also requires Fabric API. Press **K** to open the native settings menu. Sodium menu integration is implemented on Fabric; remote Eye Inspect and inventory/fluid/energy providers are implemented across all three loaders, pending runtime validation. Dedicated-server compatibility on the new loaders is not established.

Default controls: K settings, N night vision, P pets, Z zoom, V FOV, C fixed camera, B free camera, G cinema, I inspect, Left Alt + scroll for third-person distance. All are configurable where available.

Build using JDK 25 and `./gradlew clean build` (Windows: `gradlew.bat clean build`). Use `./gradlew -p neoforge build` or `./gradlew -p forge build` for the other loaders. See [multi-loader support](docs/MULTILOADER.md). See the [development guide](docs/DEVELOPMENT.md), [architecture](docs/ARCHITECTURE.md), [testing guide](docs/TESTING.md), [contributing guide](CONTRIBUTING.md) and [release notes](docs/CHANGELOG-1.1.0.md). Developer documentation is primarily in Brazilian Portuguese.

License: [The Unlicense](LICENSE); [third-party notices](src/main/resources/THIRD_PARTY_NOTICES.md).
