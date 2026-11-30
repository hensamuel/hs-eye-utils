# Multi-loader development — 1.1.0-dev

Experimental client ports for Minecraft 26.3 / Java 25. Fabric is the reference; no stable release until independent gameplay tests pass.

| Target | Build | Status |
| --- | --- | --- |
| Fabric | ./gradlew build | Functional — initial gameplay tests passed |
| NeoForge 26.3.0.118 | ./gradlew -p neoforge build | Functional — initial gameplay tests passed |
| Forge 26.3-66.1.8 | ./gradlew -p forge build | Build passed locally; runtime validation pending |

## Validação inicial — 30/11/2026
Fabric e NeoForge executados em jogo e testados pelo autor e colegas, com resultado positivo relatado pelo autor. A compilação local do NeoForge também foi concluída no Windows com JDK 25; a tarefa downloadAssets requer JDK 21. Forge compilou localmente após a correção da API estática de ModList; a inicialização ainda está em validação. O Mixin 0.8.7 do Forge usa um JSON exclusivo com JAVA_21; o bytecode e o runtime continuam em Java 25. A validação inicial não certifica todos os recursos, integrações opcionais ou servidores dedicados.

## Architecture
Shared client initialization, key mappings, tick processing, feature logic, configuration, HUD drawing, mixins and resources are compiled from src/main. Each loader binds its own key, tick and HUD events. PlatformAccess isolates configuration and mod detection. Fabric-only networking, fluid/energy lookups and Sodium bridge are excluded from the two new JARs. No duplicated feature logic.

## Important limitations
- Forge and NeoForge ports currently have no Eye Inspect server transport or fluid/energy capability providers. Local readings still work; missing remote readings are omitted, not fabricated.
- The native settings menu remains available. Sodium settings bridge is Fabric-only until independently implemented.
- The builds are experimental and client-oriented, not a claim of dedicated-server compatibility. Mixin runtime targets and input timing must be tested on each loader.
- Do not install the three JARs together. Install only the matching artifact in a separate 26.3 instance.
- GitHub Actions builds Fabric and runs separate Forge/NeoForge build jobs on development. No automatic release from branch pushes.

## Testing order
1. Confirm all three builds and artifact metadata.
2. Start separate clean clients; verify logs, settings K, each keybind and HUD, camera/zoom, food overlays, local Eye Inspect, resource names and config persistence.
3. Join a vanilla server; verify graceful degradation. Test optional mods separately.
4. Port optional read-only networking and fluid/energy capabilities on each loader, retaining original authorization, rate limits and bounds.
5. Test dedicated servers and supported integrations, then update release workflow for all three verified artifacts.

References: https://github.com/NeoForgeMDKs/MDK-26.3-ModDevGradle and https://github.com/MinecraftForge/MDKExamples/tree/master/traditional-mdk/fg7
