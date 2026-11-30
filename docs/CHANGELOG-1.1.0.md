# HS Eye Utils v1.1.0

Primeira versão estável multiplataforma para Minecraft Java 26.3, validada inicialmente em jogo pelo autor e, no caso de Fabric e NeoForge, também por colegas.

## Downloads

| Modloader | Arquivo |
|---|---|
| Fabric | `hs-eye-utils-1.1.0-fa.jar` |
| NeoForge | `hs-eye-utils-1.1.0-nf.jar` |
| Forge | `hs-eye-utils-1.1.0-fo.jar` |

Use somente o arquivo do seu loader. Java 25; Fabric requer Fabric API. Consulte [instalação](https://github.com/hensamuel/hs-eye-utils#instalação).

## Novidades

- Suporte inicial a NeoForge 26.3.0.118 e Forge 26.3-66.1.8, além do Fabric.
- Núcleo visual compartilhado, adaptadores de eventos e detecção de mods por plataforma.
- Correções de descoberta do mod, configuração Mixin e metadados de recursos no Forge.
- Builds independentes e distribuição com sufixos por loader e SHA-256.
- Configuração compartilhada com schema 15 preservado.

## Limitações conhecidas

O menu nativo e as funções visuais estão disponíveis nos três loaders. O transporte remoto do Eye Inspect, os provedores de energia/fluidos e a integração de menu Sodium permanecem exclusivos do Fabric. A inspeção local está disponível nos novos loaders; servidores dedicados e todas as combinações de mods opcionais ainda não foram certificados.

[Documentação de suporte multiplataforma](https://github.com/hensamuel/hs-eye-utils/blob/main/docs/MULTILOADER.md).
