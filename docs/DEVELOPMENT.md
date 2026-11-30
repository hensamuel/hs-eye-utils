# Ambiente de desenvolvimento

## Versões da base 1.1.0

| Componente | Versão |
|---|---|
| Minecraft Java | 26.3 |
| Java/JDK | 25 |
| Gradle Wrapper | 9.9.0 |
| Fabric Loom | 1.19-SNAPSHOT |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.166.2+26.3 |
| NeoForge | 26.3.0.118 |
| Forge | 26.3-66.1.8 |
| ForgeGradle | 7.0.41 |
| Sodium para compilação/teste opcional | 0.9.3 + MC 26.3 |

`gradle.properties` e `gradle/wrapper/gradle-wrapper.properties` são as fontes de verdade. O Wrapper resolve a distribuição Gradle; não é necessário instalar Gradle global. A primeira compilação exige acesso aos repositórios de dependências.

## Linux

```bash
git clone https://github.com/hensamuel/hs-eye-utils.git
cd hs-eye-utils
java -version
./gradlew --version
./gradlew clean build
./gradlew runClient
```

Se necessário, selecione seu JDK 25 via JAVA_HOME e PATH. No fish do CachyOS, caso instalado nesse caminho:

```fish
set -gx JAVA_HOME /usr/lib/jvm/java-25-openjdk
fish_add_path --prepend $JAVA_HOME/bin
```

## Windows (PowerShell)

```powershell
git clone https://github.com/hensamuel/hs-eye-utils.git
cd hs-eye-utils
java -version
.\gradlew.bat --version
.\gradlew.bat clean build
.\gradlew.bat runClient
```

Para JDK portátil, defina `$env:JAVA_HOME` com o caminho da pasta do JDK e acrescente `"$env:JAVA_HOME\bin"` ao PATH. No IntelliJ IDEA, importe como Gradle, escolha Wrapper e Gradle JVM JDK 25.

## NeoForge e Forge

```bash
./gradlew -p neoforge clean build
./gradlew -p neoforge runClient
./gradlew -p forge clean build
./gradlew -p forge runClient
```

No Windows use `gradlew.bat`. Mantenha JDK 25 como padrão; o download de assets do NeoForge pode exigir JDK 21 e o Slime Launcher do ForgeGradle 7 exige JDK 8. São toolchains auxiliares do desenvolvimento, não requisitos adicionais do mod para jogadores.

| Loader | JAR de distribuição | Instância de desenvolvimento |
|---|---|---|
| Fabric | `build/libs/hs-eye-utils-1.1.0+mc26.3-fa-dev.jar` | `run/` |
| NeoForge | `neoforge/build/libs/hs-eye-utils-1.1.0+mc26.3-nf-dev.jar` | `neoforge/run/` |
| Forge | `forge/build/libs/hs-eye-utils-1.1.0+mc26.3-fo-dev.jar` | `forge/runs/main/client/` |

## Onde ficam os arquivos

- `build/libs/`: JARs gerados. Use o JAR normal, não o `-sources.jar`.
- `run/`: instância de desenvolvimento, mundos, logs e mods de teste.
- `run/config/hs-eye-utils.json`: preferências HEU da instância de desenvolvimento.
- `run/logs/latest.log`: log para diagnóstico.

## Sodium e outros mods

O build procura Sodium em `libs/sodium-fabric-0.9.3+mc26.3.jar`, depois em `run/mods/`, ou resolve via Maven Modrinth. É compileOnly por padrão. Para testar com Sodium, coloque o JAR em run/mods ou use:

```bash
./gradlew runClient -PtestSodium=true
```

Não duplique a mesma dependência. Para testar sem Sodium, retire-o de run/mods e omita a propriedade. Mods extras compatíveis com Fabric/Minecraft 26.3 podem ficar em run/mods; não inclua mundos, caches ou JARs de terceiros em commits.

## Diagnóstico rápido

- Erro de versão Java: compare `java -version` e `./gradlew --version`; corrija JAVA_HOME e reinicie o daemon com `./gradlew --stop`.
- Erro de download: confira rede e certificados. Não desative a validação TLS. Offline só funciona com todas as dependências já em cache.
- Invalid Timestamp após extrair arquivos no Linux: normalize os timestamps dos arquivos afetados (por exemplo `find src -exec touch -m {} +`) e recompile.
- CompileJava falhou: investigue a primeira mensagem do compilador, não execute runClient antes de corrigir.
- Mixin/NoSuchMethodError: confirme versão do jogo, mapeamentos, alvo da injeção e versões dos mods.

Consulte [testes](TESTING.md) antes de abrir PR. O processo de build não substitui testes em jogo.

## Teste simultâneo dos três loaders

A partir da raiz do repositório, com os JDKs auxiliares já configurados:

```bash
bash scripts/test-all-loaders.sh
```

No Windows (PowerShell):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/test-all-loaders.ps1
```

Os scripts compilam sequencialmente e só abrem os clientes se os três builds passarem. Cada cliente mantém seu diretório de execução. O título da janela recebe o prefixo do loader via `HEU_DEV_LOADER`, sem mudar o título de instalações normais. No Linux os logs de inicialização ficam em `.gradle/hs-dev-logs/`; no Windows cada cliente tem seu próprio terminal. Argumentos Gradle adicionais, como `-Porg.gradle.java.installations.paths=...`, podem ser repassados ao script. Limite FPS e distância de renderização para testar três clientes em máquinas com pouca RAM/VRAM.

A partir de 1.1.0: `hs-eye-utils-<versão>+mc<minecraft>-<fa|nf|fo>[-dev].jar`. A versão interna permanece SemVer, e a versão de Minecraft vem de gradle.properties.
