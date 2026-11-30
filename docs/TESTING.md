# Testes e validação de versões

## Verificação estática

Na raiz:

```bash
python3 tests/verify_source.py
```

No Windows, use `py -3 tests/verify_source.py`. O script verifica estrutura, recursos, chaves de idioma e invariantes do código. Não é compilador Java e não substitui um teste no Minecraft.

## Testes Java independentes

Os arquivos em tests/ são programas com main, não testes JUnit descobertos pelo Gradle. Para executá-los sem carregar Minecraft, use JDK 25. Exemplo Bash:

```bash
J=src/main/java/dev/hs/eyeutils
mkdir -p build/unit
javac -d build/unit \
  "$J"/features/{Optics,SpeedCurve,ZoomTimeline,ZoomSections}.java \
  "$J"/compat/CompatibilityPolicy.java \
  "$J"/inspect/{InspectMath,MachineReading,ContainerReading}.java \
  tests/*Test.java
for t in tests/*Test.java; do
  java -cp build/unit "$(basename "$t" .java)" || exit 1
done
```

Os testes cobrem projeção e transições, curvas e divisores/faders, política de mods, matemática de inspeção e formatos de snapshots. O teste estrutural da v0.13.1-dev verifica que a câmera fixa não controla WASD nem a rotação do jogador.

## Build e execução

```bash
./gradlew clean build && ./gradlew runClient
```

Windows: use gradlew.bat. Confira o [guia de desenvolvimento](DEVELOPMENT.md) para Java e dependências.

## Matriz de regressão manual

| Área | O que verificar |
|---|---|
| Câmera fixa | Pose permanece congelada; W/S, A/D, diagonal, mouse enquanto caminha, salto, sprint, agachar; recuperação de pose e perspectiva anterior. |
| Câmera livre | Rotação independente, movimento relativo ligado/desligado, colisão, uso/ataque, transições de montaria/elytra. |
| Cinema | Presets, custom, perfis, voo e montarias, mudanças de direção, paredes e F5. |
| Modos | Alternar C/B/G, ativação hold/toggle, troca de mundo e desconexão. |
| Zoom | Limites 6–64 padrão, máximo configurável 128, memória, scroll, timeline, luneta e FOV. |
| Pets | Próprios vs de outros, vidro, pedra, modos, seleção individual, cor. |
| HUD | Posição, tamanho, tintura, fundo e alimentação; diferentes escalas de GUI. |
| Inspect | Vida, armadura, mineração, montarias, inventários, cores, largura, posição, Shift, F1, alvo inacessível. |
| Menu | Rolagem, tooltip, persistência, quatro idiomas e importação/exportação com backup. |
| Sodium | Menu nativo funciona sem Sodium; entrada no Sodium abre a mesma tela. |
| Compatibilidade | Jade, Zoomify, AppleSkin e Camera Utils delegam os recursos sobrepostos. |
| Servidor | Sem HEU, integrado, dedicado com/sem opt-in; snapshots expiram e não vazam entre alvos. |

Registre sistema, Java, Fabric, mods, commit e resultados reais; não marque testes não executados como aprovados.

## Checklist de distribuição

1. Confirme versão em gradle.properties e documentação, com schema preservado quando compatível.
2. Execute verificações, build limpo e testes em jogo relevantes. Resolva falhas antes de publicar.
3. Compile os três loaders; verifique os JARs `-fa`, `-nf`, `-fo`, os metadados específicos e os recursos.
4. Promova o commit validado para main; o workflow publica a tag e a release somente após os três builds e verificações.
5. Publique SHA-256 dos três JARs para integridade. Não distribua JAR de fontes como mod.

A v1.0.0 foi promovida a partir da candidata aprovada pelo autor; a compilação do commit de promoção e os artefatos de distribuição devem ser confirmados no ambiente de desenvolvimento.
