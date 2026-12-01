<p align="center">
  <img src="src/main/resources/assets/hs_eye_utils/icon.png" alt="HS Eye Utils" width="128">
</p>

<h1 align="center">HS Eye Utils</h1>
<p align="center">Seu mundo. Seu ângulo. Sua visão.</p>
<p align="center">
  <a href="https://github.com/hensamuel/hs-eye-utils/releases">Releases</a> ·
  <a href="#english">English</a> ·
  <a href="CONTRIBUTING.md">Contribuir</a> ·
  <a href="docs/README.md">Documentação</a>
</p>
<p align="center">
  <img alt="Version 1.0.0" src="https://img.shields.io/badge/Version-1.0.0-6300C2">
  <img alt="Minecraft 26.3" src="https://img.shields.io/badge/Minecraft-26.3-578B35">
  <img alt="Fabric" src="https://img.shields.io/badge/Loader-Fabric-D9C5A5">
  <img alt="Unlicense" src="https://img.shields.io/badge/License-Unlicense-lightgrey">
</p>

**HS Eye Utils** é um mod de utilidades visuais, câmeras e interface para Minecraft Java Edition. Personalize sua experiência sem depender de vários mods para cada função. O menu nativo funciona com ou sem Sodium.

**Versão 1.0.0:** primeira versão estável do projeto, promovida a partir da v0.13.1-dev aprovada pelo autor. Consulte as [notas da versão](docs/CHANGELOG-1.0.0.md).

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

1. Instale Minecraft Java **26.3**, Fabric Loader **0.20.1 ou compatível** e Fabric API para essa versão. O jogo requer Java 25 conforme os metadados do mod.
2. Obtenha o JAR em [Releases](https://github.com/hensamuel/hs-eye-utils/releases), quando o arquivo da versão estiver disponível, ou [compile o código-fonte](docs/DEVELOPMENT.md).
3. Coloque o JAR e o Fabric API na pasta `mods` da sua instância e inicie o perfil Fabric.
4. Pressione **K** para abrir o menu.

O mod funciona no cliente; não é necessário instalá-lo no servidor para as funções visuais. Dados adicionais do Eye Inspect podem exigir instalação no servidor e autorização administrativa. Veja [Eye Inspect](docs/EYE_INSPECT.md).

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
| Sodium | Atalho na interface de vídeo para o menu nativo do HS Eye Utils. Não é obrigatório. |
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
- [Arquitetura e responsabilidades dos módulos](docs/ARCHITECTURE.md)
- [Eye Inspect e protocolo de servidor](docs/EYE_INSPECT.md)
- [Assets do HUD](docs/HUD_ASSETS.md)
- [Testes e checklist de release](docs/TESTING.md)
- [Guia de contribuição](CONTRIBUTING.md)
- [Índice de documentação e histórico](docs/README.md)

JDK 25 e o Gradle Wrapper são necessários para compilar. O resultado fica em `build/libs/`. Python é usado somente para ferramentas de desenvolvimento.

## Licença e créditos

Código sob [The Unlicense](LICENSE). O atlas de saturação do AppleSkin pertence a squeek502 e contribuidores; os créditos e as referências de comportamento estão em [THIRD_PARTY_NOTICES](src/main/resources/THIRD_PARTY_NOTICES.md).

---

## English

**HS Eye Utils** is a visual, camera and HUD utility mod for Minecraft Java Edition 26.3 / Fabric. Version 1.0.0 is the first stable source release, promoted from the author-approved 0.13.1-dev.

Features include night vision, owned-pet highlighting, adjustable zoom up to 128× with a timeline editor, extended FOV, frozen world-space camera, independent third-person camera, cinematic presets and profiles, customizable HUD, food previews and Eye Inspect.

Install Fabric Loader (0.20.1 or compatible), Fabric API and the mod JAR on Java 25. Press **K** to open the native settings menu. Sodium is optional and redirects to the same menu; Jade takes over inspection, Zoomify takes over zoom, AppleSkin takes over food previews, and Camera Utils takes over overlapping zoom/fixed-camera features. Server installation is optional; enhanced inspection requires server support and may require administrator opt-in.

Default controls: K settings, N night vision, P pets, Z zoom, V FOV, C fixed camera, B free camera, G cinema, I inspect, Left Alt + scroll for third-person distance. All are configurable where available.

Build using JDK 25 and `./gradlew clean build` (Windows: `gradlew.bat clean build`). The JAR is generated in `build/libs/`. See the [development guide](docs/DEVELOPMENT.md), [architecture](docs/ARCHITECTURE.md), [testing guide](docs/TESTING.md), [contributing guide](CONTRIBUTING.md) and [release notes](docs/CHANGELOG-1.0.0.md). Developer documentation is primarily in Brazilian Portuguese.

License: [The Unlicense](LICENSE); [third-party notices](src/main/resources/THIRD_PARTY_NOTICES.md).
