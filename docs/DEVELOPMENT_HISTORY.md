# Arquivo histórico — README anterior à 1.0.0

> Conteúdo preservado da v0.13.1-dev. Não use instruções históricas como referência atual.

# HS Eye Utils

[English](#english) | [Releases](https://github.com/hensamuel/hs-eye-utils/releases)

Mod de utilidades visuais, câmera e HUD para Minecraft Java 26.3 com Fabric. Sodium é opcional. A versão atual é **0.13.1-dev**, experimental.

Alterações desta versão: [0.13.1-dev](docs/CHANGELOG-0.13.1-dev.md).

## Funcionalidades

- Visão noturna, zoom configurável e FOV.
- Pet ESP para pets próprios, câmeras independentes e cinematográficas.
- HUD, prévias de alimentação e Eye Inspect.
- Menu nativo único, rolável, com atalho na página do Sodium quando instalado.
- Idiomas: português brasileiro, inglês e espanhol.

## Instalação e compilação

Use Minecraft Java 26.3, Fabric Loader e Fabric API. Para compilar o código, use JDK 25 e o Gradle Wrapper: `bash gradlew clean build`. O JAR fica em `build/libs/`. Python é apenas uma ferramenta auxiliar de desenvolvimento.

A versão ainda requer validação no jogo. A consulta de inventários em servidores dedicados depende da autorização do administrador; veja o changelog.

## Compartilhar configurações

No menu próprio (K → Visão ou Controles → Configurações JSON) ou pelo atalho HS Eye Utils no Sodium, copie/cole o texto JSON ou exporte o arquivo `config/hs-eye-utils-share.json`. Para importar, substitua esse arquivo, selecione **Ler arquivo** e depois **Aplicar texto**. Um backup é salvo em `config/hs-eye-utils-before-import.json`. O editor usa JSON compacto; o arquivo exportado é formatado para editores externos. As preferências de atalhos do Minecraft em `options.txt` não fazem parte do perfil. Câmeras ativas são desligadas ao importar. Para evitar estados antigos do Sodium após a troca, o menu próprio abre ao concluir uma importação.

## English

HS Eye Utils is an experimental visual, camera and HUD utility mod for Minecraft Java 26.3 / Fabric. Sodium is optional. Features include night vision, configurable zoom, FOV, owned-pet highlighting, camera modes, food previews and Eye Inspect. Build with JDK 25 and the Gradle Wrapper. Python is used only for development tools. In-game validation is pending. See the changelog for server-side inventory inspection restrictions.

License: The Unlicense; third-party credits are preserved in [THIRD_PARTY_NOTICES](src/main/resources/THIRD_PARTY_NOTICES.md).

---

## Histórico de desenvolvimento (português)

# HS Eye Utils 0.10.0-dev — experimental

Minecraft Java 26.3 / Fabric / JDK 25. Código-fonte sob The Unlicense; créditos de terceiros em [THIRD_PARTY_NOTICES](src/main/resources/THIRD_PARTY_NOTICES.md).

Novidades e limitações: [CHANGELOG 0.10.0-dev](docs/CHANGELOG-0.10.0-dev.md).

# Novidades 0.9.0-dev — compatibilidade modular

- Zoomify, AppleSkin, Camera Utils e Jade assumem as funções sobrepostas automaticamente. Os outros módulos permanecem disponíveis no menu nativo.
- Câmera orbital refinada e sprites de saturação originais do AppleSkin, com créditos a squeek502.
- Consulte [mudanças e matriz de testes](docs/CHANGELOG-0.9.0-dev.md) e [créditos](src/main/resources/THIRD_PARTY_NOTICES.md).

# Novidades 0.8.2 — dois menus e ícones HUD

- K (reconfigurável) abre sempre o menu próprio, com ou sem Sodium. Com Sodium instalado, a aba Visão tem o botão Abrir no Sodium; as páginas integradas continuam disponíveis nas opções de vídeo. Ambos usam `ConfigManager` e o mesmo JSON. O menu próprio não exige que o bridge do Sodium funcione.
- Cinco novos sprites 16×16, Pet ESP original preservado e zoom usando diretamente `minecraft:textures/item/spyglass.png`, sem cópia do asset vanilla.
- Preferências existentes do HUD preservadas; tamanho 16 e tintura desativada exibem as cores originais. Veja [changelog 0.8.2](docs/CHANGELOG-0.8.2.md).

# Novidades 0.8.1 — sprite Pet ESP e compatibilidade

- PNG 16×16 original do Pet ESP incluído; HUD em modo Ícones utiliza o sprite. Configurações existentes são preservadas.
- Eye Inspect: fallback sem face para fluidos e energia e isolamento de falhas de provedores locais.
- Veja [changelog 0.8.1](docs/CHANGELOG-0.8.1.md) e [assets HUD](docs/HUD_ASSETS.md).

# Novidades 0.7.1 — idiomas, câmera e Eye Inspect

- Idioma acompanha o Minecraft (pt_br, en_us, es_es e es_mx); inglês é o fallback padrão. Menus vanilla e Sodium, mensagens, estados e nomes de presets traduzidos. IDs de máquinas são estáveis no protocolo, com suporte aos rótulos antigos.
- Eye Inspect: adequação da ferramenta sem exemplos, propriedades técnicas genéricas removidas, dono do pet pelo nome disponível no cliente. Se o nome não estiver disponível, mostra desconhecido. Não adiciona tooltips ao inventário; recursos de itens continuam no HUD de itens caídos.
- Câmera cinematográfica: enquadramento com resposta vertical limitada, preservando a visibilidade do personagem; preset custom mantém seus controles.
- Zoom: entrada padrão de 0,08 s, memorização do último nível ativada. Migração preserva tempos personalizados; salva após 0,5 s sem scroll ou ao desativar/sair.
- Atualização sobre a pasta existente: sem alterar o Sodium ou os assets. Requer compilação JDK 25 e testes no jogo.

# Novidades 0.7.0 — Eye Inspect modular (prévia)

- Provedores locais independentes de ferramentas, crescimento, redstone, estados de blocos e dados de entidades; detalhes ao agachar, opção para inspecionar fluidos no mundo e nome do mod nas tooltips de itens.
- Medidores de energia, fluido, fundição, redstone e crescimento; corações, armadura e barra inferior de mineração preservados. Prévia de entrada, combustível e saída de fornalhas desbloqueadas nos detalhes, por padrão apenas em servidor integrado.
- Protocolo próprio v2, limitado e incompatível com o canal de máquinas v1 (funções locais continuam). Não há suporte ao protocolo Jade. Não há cópia de código ou assets do Jade nesta alteração.
- Sodium: `libs/` para compilação opcional local, fallback `run/mods/` e Maven. `-PtestSodium=true` inclui Sodium em execução quando não estiver em `run/mods`.
- Licença histórica MIT (até 0.9.0-dev); versão atual sob Unlicense.
- Consulte [arquitetura, limites e testes](docs/EYE_INSPECT_V07.md). Não compilado com as dependências reais de Minecraft neste ambiente.

# Novidades 0.6.1

- Eye Inspect: corações e armadura vanilla (meios ícones; números com ícone para valores altos), fundo a 50%, borda roxa #6300C2, progresso real de mineração na base.
- Dados opcionais de máquinas: progresso de fornalha, capacidades de fluidos Fabric e energia Team Reborn quando disponível. Item tooltip usa somente dados acessíveis localmente.
- A instalação no servidor continua opcional. Sem servidor HEU, não são feitas consultas e os dados não sincronizados ficam ocultos. Veja [limites e testes](docs/TESTE_V061.md).
- Build/Sodium mantidos exatamente como na 0.6.0; sem novos downloads obrigatórios além das dependências existentes.

# Novidades 0.6.0

Eye Inspect: informações do alvo, painel configurável, desativado automaticamente com Jade. Veja [documentação](docs/EYE_INSPECT.md) e [importação de sprites HEU](docs/HUD_ASSETS.md).

# HS Eye Utils v0.5.0 — óptica, zoom e cinema

## Atualização v0.5.0

- Zoom: ampliação óptica proporcional à tangente do meio ângulo; passos multiplicativos; duração real de entrada, saída e scroll. Reinicia no nível inicial por padrão, com opção de lembrar o scroll. Sensibilidade relativa à ampliação antes da rotação vanilla, filtro dependente do tempo, opção de mão e de estabilizar caminhada. Luneta vanilla tem prioridade.
- Super FOV: somente projeção visual (ângulo absoluto configurado); sem modificar atributos, velocidade, input de caminhada ou efeitos. Um ângulo grande ainda causa sensação de velocidade pelo fluxo óptico.
- Cinema: posicionamento lateral corrigido, enquadramento automático do avatar nos presets frontal/laterais/alto/baixo, suavização de posição e rotação, colisão após suavização, opções de enquadramento custom e visão estável. Ombros continuam olhando para frente.
- Menu v0.4 mantido; novas opções em Mais opções nas abas Zoom e Cinema, e controles nativos no Sodium. Configuração JSON migra para schema 5; passo de scroll legado convertido de aditivo para relativo à ampliação inicial. HUD, Pet Vision, assets e alimentação não foram alterados.
- Referência de comportamento (implementação própria): https://modrinth.com/mod/zoomify e https://github.com/isXander/Zoomify (LGPL-3.0-or-later). Nenhum código/assets de Zoomify copiados.

Validação: testes estruturais e testes executáveis do núcleo matemático em Java 21, mais análise sintática. A compilação completa requer JDK 25 e o ambiente Fabric 26.3; ainda não executada neste ambiente. Veja `docs/TESTE_V05.md`.

---

# HS Eye Utils v0.4.0 — interface e HUD

## Atualização v0.4.0

- K: sem Sodium, abre diretamente a tela vanilla com abas clicáveis; com Sodium 0.9.3, tenta abrir diretamente a primeira página do HS Eye Utils. O bridge usa a API interna dessa versão isoladamente; se indisponível, registra erro e abre o menu vanilla.
- Sodium: grupos menores, nomes legíveis, limites de sliders revisados e telas auxiliares dedicadas para cores, pets, posição do HUD e atalhos. Não há dependência obrigatória em execução.
- HUD: bolinhas pequenas no canto inferior esquerdo por padrão, tamanho 4–16 px, cores individuais ou única, posição editável, sprites opcionais. O editor usa os mesmos indicadores da gameplay. Valores de posições anteriores são preservados, exceto a posição padrão antiga de 18% da altura, migrada para o canto inferior esquerdo.
- Alimentação: prévia pulsante diretamente nos ícones da fome, com contornos dourados para saturação atual e prevista; mão principal e secundária, limites de fome e saturação. Se AppleSkin estiver instalado, o overlay próprio não é desenhado. Saturação em multiplayer pode estar desatualizada sem sincronização do servidor.
- Código próprio, sem copiar código ou assets de Female Gender Mod ou AppleSkin. Referências: https://github.com/FemaleGenderMod/FemaleGenderMod e https://modrinth.com/mod/appleskin (Unlicense).

### Testar

Preserve `run/`, `gradle/`, `gradlew`, `gradlew.bat` e sua configuração. Execute `find src -exec touch -m {} +` se necessário, depois `./gradlew clean build` e `./gradlew runClient`. Para testar sem Sodium, retire seu JAR de `run/mods` e não passe `-PtestSodium=true`. Com o JAR local `run/mods/sodium-fabric-0.9.3+mc26.3.jar`, use `./gradlew runClient`; caso contrário `-PtestSodium=true` adiciona a dependência de execução de teste. Não duplique a mesma dependência. O build compila contra Sodium local quando disponível ou tenta resolver a versão 0.9.3 pelo Maven Modrinth.

Veja `docs/HUD_ASSETS.md` para os seus ícones e `docs/TESTE_V04.md` para validar as mudanças. As seções abaixo descrevem o histórico da v0.3.0, não a versão atual.

---

# HS Eye Utils — 0.3.0 (Minecraft Java 26.3 / Fabric)

**Fonte de desenvolvimento / prévia experimental.** O código desta versão passou apenas pelos testes estruturais de `tests/verify_source.py`. **Ainda é necessário compilar no JDK 25 e testar in-game** as APIs, mixins e a experiência com Sodium. Não há um `.jar` validado incluído.

O HS Eye Utils funciona no cliente sem instalação obrigatória no servidor. A camada visual nunca marca pets como glowing no servidor e confere UUID do dono antes de renderizar o outline. A partir da v0.6.1, somente Eye Inspect usa um canal opcional para consultar dados de máquinas no servidor integrado ou em servidor com HEU. A cor inicial é **#6300C2** (roxo).

## Alterações desta versão

- **C (câmera fixa)** — captura a pose da câmera que estava efetivamente renderizada quando o atalho foi acionado, antes de alternar a terceira pessoa. Guarda coordenadas e yaw/pitch somente em memória, suprime bob de caminhada/dano (opcional). Ao desativar, restaura perspectiva anterior. A câmera não acompanha o jogador. WASD e mouse mantêm os controles vanilla; somente a câmera livre altera a direção do movimento.
- **B (câmera em terceira pessoa independente)** — orbita 360° sem mover a orientação do avatar quando somente o mouse gira, com distâncias, sensibilidade e suavização. A opção de WASD relativo à câmera aproxima parte do comportamento do Better Third Person; **o controle de caminhada em oito direções ainda precisa de validação e refinamento**, não é uma reprodução integral desse mod.
- **G (câmera cinematográfica)** — presets nos ombros, laterais, alto, baixo, frente e posição personalizada. Ajustes de distância, deslocamentos, ângulos, suavização e colisão. Exclusiva em relação a B e C.
- **Z (zoom)** — scroll para ampliação, limites mínimo/máximo, fade-in e fade-out independentes, velocidade e suavidade de giro do mouse, segurando/alternando.
- **Pet Vision** — filtro `Somente escolhidos`, tela para selecionar **UUIDs de pets próprios atualmente carregados**, persistência após descarregar o pet e opção para **não tratar vidro como parede** nos modos condicionais. O modo `ALWAYS` continua sempre visível, inclusive através do vidro.
- **HUD** — painel de recursos ligados e prévia de alimentação (`+nutrição` e `+saturação` do componente FOOD do item na mão principal), opções de exibição, fundo e tela para arrastar suas posições.
- **Menu sem Sodium** — categorias e sliders usando controles nativos do Minecraft. Teclas configuráveis pelo menu nativo de controles.
- **Menu com Sodium** — páginas de configuração via **API pública opcional** do Sodium. Seleção dinâmica de pets, cor HEX e posicionamento do HUD ficam em três páginas auxiliares lançadas *dentro* da lista de páginas do Sodium. Não exige Sodium instalado em produção.

## Compilar e executar no CachyOS/IntelliJ

Pré-requisitos: **JDK 25**, **Gradle 9.8+** e conectividade para Maven. O projeto usa Fabric Loom 1.19.x, Minecraft 26.3 e Fabric API. Não troque o JDK 25 pelo Java 21 do sistema ao iniciar o Gradle.

```fish
cd ~/Projetos/HS-Eye-Utils
set -gx JAVA_HOME /usr/lib/jvm/java-25-openjdk
fish_add_path --prepend $JAVA_HOME/bin
./gradlew clean build
./gradlew runClient
```

Para testar **com Sodium** na instância de desenvolvimento (apenas se o artifact continuar disponível):

```fish
./gradlew runClient -PtestSodium=true
```

No IntelliJ: *Settings → Build Tools → Gradle → Distribution = Wrapper; Gradle JVM = JDK 25*.

O arquivo final do build bem-sucedido fica em `build/libs/`. A instância de desenvolvimento fica em `run/`. Configuração: `run/config/hs-eye-utils.json` na instância Loom, ou `config/hs-eye-utils.json` na instalação padrão.

> **Atualização do ZIP anterior**: copie `src`, `docs`, `tests`, `build.gradle`, `gradle.properties`, `README.md` para a pasta do seu projeto. **Preserve as pastas `gradle/`, `run/`, `.gradle/`, `gradlew`, mundos e dados locais**, pois não fazem parte deste ZIP. Para evitar erros de timestamps legados ao extrair, execute `find src -exec touch -m {} +` se o Gradle reclamar de datas inválidas.

## Testes sugeridos no jogo

1. `K`: menu próprio sempre; com Sodium, abra também as páginas integradas pelo botão Abrir no Sodium ou pelo menu de vídeo.
2. `C`: em primeira pessoa, em terceira pessoa e andando para longe; a pose inicial deve permanecer estática e sem bob; alternar de volta deve restaurar a perspectiva.
3. `B`: orbitar sem mover avatar, mover-se com WASD com a opção relativa ativada/desativada, testar colisão da câmera perto das paredes.
4. `G`: percorrer presets, testar posição CUSTOM, ativação tipo HOLD e TOGGLE, confirmar exclusão mútua com C e B.
5. `Z`: scroll, fade-in/out separados, limites de zoom, velocidade e suavização do mouse.
6. `P`: lobo/gato próprios vs de outros, escolher somente um pet, testar vidro vs pedra em OCCLUDED_ONLY, ALWAYS e VISIBLE_ONLY; preservar roxo padrão e testar HEX.
7. HUD: arrastar os dois cartões, ocultar cada indicador e segurar itens com FOOD para verificar nutrição e saturação. Esses valores são os dados do alimento, não a saturação efetivamente recebida após limites da barra do jogador.

## Limitações atuais

- A câmera orbital (B) é uma **primeira implementação**, não igual à movimentação completa de Better Third Person: especialmente as orientações de avatar, movimento relativo e compatibilidade com outros mods de câmera ainda exigem testes e refinamento.
- Efeitos puramente visuais são limitados a entidades **carregadas no cliente**, dentro do alcance configurado. A tela de seleção lista pets próprios carregados nas redondezas; IDs escolhidos persistem, porém pets fora do mundo carregado não podem ser exibidos ou encontrados.
- O Sodium pode mudar o contrato da API entre versões. A entrada é opcional, não há garantia de funcionamento sem conferir a versão instalada e a compilação.
- Esta prévia não foi compilada nem jogada neste ambiente de geração. O usuário precisa enviar qualquer erro de Gradle ou trecho de `run/logs/latest.log` para correção guiada.

## Créditos

Implementação própria, com referências **conceituais de experiência de uso** (sem copiar código) dos mods Better Third Person, Camera Utils, SmoothCamera e Female Gender. API de opções do Sodium consultada como referência de integração. Licença do projeto: veja `LICENSE`.
