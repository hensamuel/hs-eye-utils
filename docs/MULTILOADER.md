# Suporte multiplataforma — 1.1.0-dev

Minecraft Java 26.3 / Java 25. Fabric é a implementação de referência; os três loaders passaram pela validação inicial relatada pelo autor em 30/11/2026.

| Loader | Build | Situação |
|---|---|---|
| Fabric 0.20.1 | `./gradlew build` | Build aprovado; reteste em jogo pendente |
| NeoForge 26.3.0.118 | `./gradlew -p neoforge build` | Build aprovado; reteste em jogo pendente |
| Forge 26.3-66.1.8 | `./gradlew -p forge build` | Build aprovado; reteste em jogo pendente |

## Arquitetura

Inicialização do cliente, configuração, HUD, mixins e lógica visual são compartilhados. Cada loader registra seus próprios eventos de teclado, tick e HUD. PlatformAccess isola a detecção de mods e o diretório de configuração. Forge usa configuração Mixin 0.8.7 própria (JAVA_21) e metadados de recursos específicos; o bytecode e o runtime permanecem Java 25.

## Paridade funcional — em desenvolvimento

A promoção anterior ocorreu antes da paridade. O núcleo de autorização e leitura do Eye Inspect foi extraído para InspectServerLogic, compartilhado pelos loaders. Os adaptadores de rede opcionais foram adicionados para Forge e NeoForge, com compilação aprovada, aguardando testes de cliente/servidor. Os provedores de capacidades nativas de inventário, energia e fluidos também foram adicionados e aguardam validação em jogo. A integração Sodium ainda precisa ser implementada onde houver versão compatível. Nenhuma nova release será publicada por push de branch.

## Limitações

- Forge e NeoForge possuem adaptadores de transporte e provedores de energia/fluidos em validação. A inspeção local permanece disponível; leituras ausentes não são inventadas.
- O menu nativo está disponível nos três; a integração do menu Sodium é exclusiva do Fabric nesta versão.
- A validação inicial não certifica todas as integrações opcionais ou servidores dedicados. Os novos ports são voltados ao cliente.
- Instale apenas um JAR: `-fa` (Fabric), `-nf` (NeoForge) ou `-fo` (Forge). Não misture loaders na mesma instância.

## Desenvolvimento e distribuição

Consulte [DEVELOPMENT.md](DEVELOPMENT.md). JDK 21 e JDK 8 podem ser necessários às ferramentas auxiliares do NeoForge e Forge, respectivamente. GitHub Actions compila e verifica os três JARs; a publicação exige tag explícita, sucesso dos três builds e validação de paridade. A versão interna é compartilhada, sem sufixo de loader.

Referências: [NeoForge MDK](https://github.com/NeoForgeMDKs/MDK-26.3-ModDevGradle) e [Forge MDK](https://github.com/MinecraftForge/MDKExamples/tree/master/traditional-mdk/fg7).

## Eye Inspect: refinamento da paridade

A camada de HUD usa o mesmo ponto de extração vanilla nos três loaders. A leitura local não depende de conexão com o mod no servidor. Se não houver canal de rede negociado em singleplayer, o servidor integrado pode processar a mesma solicitação em sua própria thread, com as mesmas verificações de alvo, alcance e permissões. Servidores remotos continuam exigindo o canal do mod. A delegação para Jade continua integral.

Referência arquitetural: [Jade 26.3 Fabric — UniversalPlugin](https://github.com/Snownee/Jade/blob/26.3-fabric/src/main/java/snownee/jade/addon/universal/UniversalPlugin.java), que separa armazenamento de itens, fluidos, energia e progresso. HEU utiliza as APIs nativas de transferência de cada loader, sem depender de Jade. Novas prévias de inventários de blocos de mods têm limite de 54 entradas (contagens limitadas pelo protocolo atual), não extraem itens e não serializam NBT. Containers vanilla continuam com as verificações anteriores. Para servidores dedicados, `hs_eye_utils.inspect.modContainers` exige opt-in adicional além de `hs_eye_utils.inspect.containers`: capacidades de automação não garantem autorização de jogador. Mods com APIs privadas ainda exigem adaptadores específicos. Validação em jogo pendente.

## Independência do Sodium

Desde 1.1.0-dev, nenhum loader exige Sodium para compilar ou executar. O Fabric usa um adaptador de entrypoint e reflexão sobre a API pública de configuração apenas se Sodium estiver instalado. O atalho continua direcionando ao menu nativo; versões incompatíveis da API podem perder o atalho sem tornar Sodium uma dependência. A integração opcional precisa de validação em jogo. NeoForge e Forge mantêm o menu nativo.

## Critérios para a primeira publicação externa

A v1.0.0 permanece apenas no GitHub. A v1.1.0 será a primeira publicação no Modrinth e CurseForge, após aprovação explícita do autor. Antes de promover a development: validar inicialização com e sem mods opcionais, Eye Inspect em singleplayer e multiplayer, câmeras (incluindo elytra e montarias), HUD, menus, metadados HS_Artist e os três JARs com a nomenclatura `+mc26.3-<loader>`. A compilação aprovada não substitui testes em jogo.

## Mods de conteúdo: Create Fly e outros

Adaptador opcional de leitura para [Create Fly 26.3](https://github.com/ZurrTum/Create-Fly/tree/26.3), baseado nos métodos públicos `getSpeed`, `isOverStressed`, `ItemInventoryProvider` e `FluidInventoryProvider`. Dados cinéticos são consultados pelo servidor; inventários e fluidos próprios são fallback somente quando a API padrão não fornece a categoria correspondente, sob o opt-in de armazenamento de mods. O protocolo permanece limitado a seis medições/512 caracteres e 54 slots. Não há integração com campos privados, progresso de receitas, contraptions móveis ou stress numérico. Tanques vazios sem capacidade verificável não são inventados. A compatibilidade com o Create original e ports não foi certificada. Testes em jogo pendentes. Voxy: coexistência já testada pelo autor; não há mudança de política gráfica sem uma regressão reproduzida.

### Telemetria de máquinas e redes

Create Fly: medidores de stress exibem SU usados/capacidade; misturadores mostram tempo nominal restante quando há processamento; prensas mostram a fase do ciclo (não a porcentagem da receita). Não são chamados métodos de recálculo da rede cinética. Ala Industrial: progresso pelos canais públicos de GUI (índices 2 e 3) e verificação de proprietário antes de consultar armazenamento e telemetria; energia e fluidos via APIs universais. AE2 v26.3.2-alpha: estado e canais do nó acessível na face consultada; não consulta inventário ME global nem energia da rede inteira. Ambos exigem opt-in de modContainers em servidores dedicados. Energized Power, Arcforge e add-ons de Create continuam com APIs universais quando disponíveis; progresso privado não é lido por NBT ou campos protegidos. Integrações ainda aguardam testes em jogo.

Fontes: [Ala Industrial](https://github.com/AlaVatra/AlaIndustrial), [AE2 26.3.2-alpha](https://github.com/AppliedEnergistics/Applied-Energistics-2/tree/v26.3.2-alpha), [Energized Power 26.3 Fabric](https://github.com/JDDev0/EnergizedPower/tree/26.3.x-fabric).

### Robustez de integrações opcionais (06/12/2026)

A leitura cinética reconhece a classe-base do Create Fly (`com.zurrtum.create`) e a classe-base do Create original/ports (`com.simibubi.create`) pela hierarquia real do bloco. RPM e sobrecarga são consultados independentemente; medidores de stress, misturadores, prensas e armazenamento específico continuam limitados ao contrato do Fly. A detecção não certifica versões do Create original para Minecraft 26.3. As APIs universais dos loaders continuam responsáveis por outros recursos.

Falhas de ligação ou execução em provedores de recursos são isoladas por categoria (bloco, item, inventário), com aviso único por provedor/categoria. Uma API ausente não produz dados fictícios. Falhas do transporte opcional do Inspect não impedem o fallback no servidor integrado; em multiplayer remoto sem canal válido, permanecem somente as leituras locais. Jade mantém prioridade integral, e a política de renderização do Voxy não mudou sem regressão reproduzida.

Reteste recomendado: os três loaders sem mods; Fabric com Create Fly 26.3 (RPM, sobrecarga, medidores, fluidos e inventários); AE2 e Ala Industrial quando compatíveis; servidor remoto sem HEU e servidor com HEU; Sodium/Jade/Voxy em combinações disponíveis. Confirmar que não há duplicação de HUD nem dependência obrigatória de mods opcionais. Compilação e execução ainda precisam de confirmação.
