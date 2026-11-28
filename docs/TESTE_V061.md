# 0.6.1 — estabilização e interoperabilidade

## Mudanças

- Fundo de Eye Inspect com 50% de opacidade, cor padrão #6300C2, contorno de 1 px e faixa inferior de mineração de 2 px. Texto mantém contraste. Migração da configuração: 85% e #AA66FF (valores antigos de fábrica) são trocados; outros valores permanecem.
- Vida e armadura usam sprites vanilla, incluindo meios ícones. Para valores altos ou espaço reduzido, usa ícone + número para não ocupar a tela. Vida e armadura são os valores disponíveis localmente; absorção remota não é inventada.
- O progresso de mineração consulta o alvo e o progresso do MultiPlayerGameMode; não exibe barra quando para de quebrar ou muda de alvo. Interpolação do tick somente para visualização.
- No sub-menu Aparência do Inspect (vanilla/Sodium), toggles de mineração, máquinas, recursos de itens e retorno à opacidade padrão.
- Sem alteração em build.gradle, dependência Sodium, ícone de 1024 px e caminhos dos indicadores.

## Máquinas e dados sincronizados

Eye Inspect mantém uso exclusivamente no cliente possível. A v0.6.1 acrescenta entrypoint comum opcional para o servidor integrado e servidores dedicados Fabric com HEU instalado. Sem o canal remoto, nenhuma solicitação é enviada. O cliente mostra dados de bloco comuns, mas não inventa o conteúdo/progresso de máquinas. Não há leitura de inventário de terceiros.

O servidor limita consultas por jogador (5/s no máximo), confere chunk carregado, alcance e raio de mira, aceita apenas o bloco que o jogador está mirando, e retorna somente texto limitado a 512 caracteres com progresso de fundição/fluido/energia. O cliente solicita a cada 300 ms, rejeita respostas fora da sequência/alvo e expira dados após 1 s. Não há inserção, extração nem mutação de recursos, NBT arbitrário ou requisição de chunks remotos. Administradores podem simplesmente não instalar HEU no servidor. O protocolo é novo e ainda precisa de teste em jogo.

| Fonte | Suporte no código | Limites |
|---|---|---|
| Vanilla furnace / smoker / blast furnace | AbstractFurnaceBlockEntity, progresso de receita | Somente servidor com HEU; não expõe slots ou combustível |
| Fabric Transfer API | FluidStorage.SIDED para bloco (face mirada); FluidStorage.ITEM para item | Até 3 tanques, até 16 views percorridas; nomes de fluidos por ID; itens dependem de dados acessíveis ao cliente |
| Team Reborn Energy | EnergyStorage.SIDED e ITEM, reflexão isolada | API opcional; sem inclusão/download extra; unidade E, sem presumir FE/J |
| Create Fabric ou port compatível | Leitura genérica quando publica FluidStorage / EnergyStorage | RPM, stress, correias, contraptions e capacidades específicas não implementadas; validar port/versão |
| Mekanism e Draconic Evolution oficiais | Não suportados diretamente pela build Fabric | Forge/NeoForge; exigem versões/loader compatíveis e adaptadores específicos (químicos, energia especial, etc.) |
| Jade / AppleSkin | Suprimem overlay concorrente conforme configuração existente | Não são dependências; Jade não é fonte de dados para HEU |

## Matriz de testes no Minecraft 26.3

1. Compilar com JDK 25 e testar vanilla e Sodium; validar abertura K e aba Inspect.
2. Minerar pedra com picareta, trocar de alvo, soltar botão, quebrar bloco e minerar instantaneamente no criativo. Sem barra residual e sem alterar velocidade.
3. Mirar animal/player ferido, saúde ímpar, armadura ímpar, mob de vida muito alta; verificar ícones e ausência de overflow.
4. Abrir menu de aparência, mover painel e testar GUI scale, 50% e 100%; ligar/desligar cada opção.
5. Mundo singleplayer: fornalha comum, defumador e alto-forno com receita ativa; parar combustível e trocar alvo. Verificar que progresso não aparece em blocos incorretos.
6. Servidor Fabric sem HEU: HUD básico continua funcionando, sem desconexão nem custom payload enviado. Servidor Fabric com HEU: validar atraso, mudança de dimensão, alcance, permissões e troca rápida de alvo.
7. Instalar mod Fabric 26.3 com Transfer API e/ou EnergyStorage compatível. Testar tanque cheio/vazio, item com fluido/energia no inventário e item dropado; conferir unidade e valor com a interface do próprio mod. Ausência de API não gera zero falso.
8. Sem Sodium e Jade / com Sodium / com Jade; conferir conflitos, zoom, FOV, night vision, pet outline, alimentação, câmera fixa/orbital/cinema e ícones existentes.

## Referências consultadas

- Jade 26.3-fabric: https://github.com/Snownee/Jade/tree/26.3-fabric — arquitetura de progresso, dados do servidor e render de ícones; implementação HEU independente.
- Fabric networking: https://docs.fabricmc.net/develop/networking
- Fabric fluid item context: https://wiki.fabricmc.net/tutorial:transfer-api_fluid-containing-items
- Fabric Transfer API: https://wiki.fabricmc.net/tutorial:transfer-api
- Team Reborn Energy: https://github.com/TechReborn/Energy
- Plataformas oficiais: https://modrinth.com/mod/mekanism ; https://modrinth.com/mod/draconic-evolution ; https://modrinth.com/mod/create

## Validação neste ambiente

Verificações estruturais, parser Java e testes puros de matemática. O ambiente possui JDK 21, sem Gradle/Minecraft 26.3 ou conexão ao repositório de dependências; compilação JDK 25, aplicação dos mixins, negociação de rede e compatibilidade real dos mods continuam pendentes. Não é um JAR pronto nem uma garantia de compatibilidade.
