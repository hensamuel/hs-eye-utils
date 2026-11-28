# 0.9.0-dev — compatibilidade modular e câmera livre

Pré-release de desenvolvimento (SemVer). Base: 0.8.2. Minecraft 26.3/Fabric e JDK 25. Nenhuma nova dependência obrigatória.

## Política automática de compatibilidade

| ID Fabric | Funções HEU delegadas |
|---|---|
| `zoomify` | Zoom (atalho, scroll, projeção, sensibilidade, balanço, HUD e opções) |
| `appleskin` | Prévia de fome/saturação e saturação atual |
| `camerautils` | Câmera fixa e zoom (o Camera Utils também fornece zoom) |

A detecção é feita na inicialização por `FabricLoader.isModLoaded`, não pelo nome do arquivo JAR. Zoomify tem prioridade no rótulo se Camera Utils também estiver presente; o HEU não arbitra conflitos entre dois mods externos. As opções delegadas são omitidas dos menus editáveis e exibidas como gerenciadas pelo mod externo. Os dois menus permanecem disponíveis. Configuração JSON e seus parâmetros não são apagados; câmeras fixas são estados transitórios como antes. Atalhos delegados não são registrados; o Minecraft pode não conservar o remapeamento desses atalhos em options.txt quando o mod externo for retirado.

A configuração FOV+ permanece disponível. Com zoom externo, a projeção é reescalada a partir do FOV vanilla para tentar preservar o fator do zoom aplicado por outro mod; testar com FOV+ e Zoomify ativos ao mesmo tempo. O Pet ESP, visão noturna, câmera livre, presets cinematográficos e Eye Inspect continuam disponíveis. Jade mantém sua regra de ocultação configurável existente. Camera Utils também possui controles cinematográficos de suavização, mas não equivalem aos presets do HEU; não desativamos cinema/orbital automaticamente. Evite ativar os dois sistemas de câmera concorrentes simultaneamente até testar.

## Câmera livre (B)

- Câmera orbital independente em terceira pessoa, com giro de 360 graus e oito direções de movimento.
- Mantém a opção de travar a direção enquanto a mesma combinação WASD permanece pressionada.
- Filtro de mouse baseado no tempo e conservação de movimento; yaw normalizado; sete raios de colisão para reduzir recortes em cantos.
- Ataque/uso: enquanto o comando vanilla estiver pressionado, orienta o jogador para a câmera e transforma o vetor WASD para preservar o rumo. Não altera o alcance nem envia pacotes de interação próprios. O alvo continua sendo calculado pelo Minecraft a partir do jogador; validar clique inicial, mineração e uso de itens no jogo.
- Natação: pitch acompanha a câmera durante deslocamento. Montarias, elytra e luneta usam controles vanilla enquanto a órbita está suspensa e a retomam com os ângulos do jogador. F5 para primeira pessoa encerra a órbita. Não é reprodução do código de Better Third Person (ARR).

## Alimentação

Atlas original do AppleSkin 26.3-fabric incorporado e creditado em `src/main/resources/THIRD_PARTY_NOTICES.md` (incluído no JAR). Quatro estágios de preenchimento de saturação, com ganho futuro pulsante e nível atual sólido. Ícones de fome continuam vanilla. O cálculo usa o estado conhecido no cliente, que pode ser impreciso em servidores. O deslocamento de animação vanilla da barra de fome ainda não é sincronizado pela implementação HEU.

## Testes manuais obrigatórios

- Sem Sodium: menu K, B e demais atalhos, fome/saturação, zoom e HUD; testar F5 e colisão.
- Sodium 0.9.2 com Iris: menu nativo K e páginas Sodium; depois repetir com Sodium 0.9.3 sem Iris (combinação relatada funcional na 0.8.2, não testada nesta build).
- Zoomify: nenhum atalho HEU de zoom, nenhum scroll interceptado, nenhum indicador de zoom HEU; FOV+ desligado e ligado; retirar Zoomify e verificar retorno da configuração.
- AppleSkin: somente o HUD de alimentação externo; retirar e conferir a textura HEU, fome cheia/parcial, saturação fracionária e animações.
- Camera Utils: zoom/fixa externos, câmera livre/cinema HEU disponíveis; testar separadamente. Zoomify + Camera Utils: conflitos entre externos não são responsabilidade do HEU.
- Todos os mods juntos: Pet ESP original, visão noturna, Eye Inspect e configurações devem continuar ativos conforme suas preferências.
- B: oito direções, giro independente em movimento/parado, direção travada/destravada, combate, blocos, arco, natação, elytra, montaria e mudança de mundo.

A validação de código puro e verificações estruturais não substituem build Gradle/JDK 25 ou teste no Minecraft.
