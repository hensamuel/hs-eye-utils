# Checklist v0.5.0

## Atualização
Preserve `run/`, `gradle/`, `gradlew`, `gradlew.bat`, `.git/`, `.idea/` e assets próprios que já colocou em `src`. Faça backup do JSON de configuração em `run/config/hs-eye-utils.json` antes de migrar. A versão 5 transforma o passo aditivo anterior em incremento relativo (passo anterior / ampliação inicial). O padrão de uma instalação nova é 25% por notch. A configuração antiga é preservada nas demais opções.

```fish
cd ~/Projetos/HS-Eye-Utils
find src -exec touch -m {} +
./gradlew clean build
./gradlew runClient
```

Teste com e sem Sodium (remova o jar de `run/mods` para o teste sem Sodium; não duplique a dependência). Não é necessário instalar Zoomify. Não use os dois mods de zoom juntos durante a avaliação.

## Zoom
- Z com FOV vanilla, parado, caminhando e correndo. Soltar durante a entrada e reativar durante a saída; transição deve partir do estado corrente.
- Scroll para cima e para baixo: a barra de itens não deve mudar enquanto o zoom está ativo. Os limites devem ser respeitados. Sem zoom o scroll funciona normalmente.
- Ajuste a entrada/saída/scroll para zero e depois para 0,5 s; verificar tempos aproximados. Verifique os limites mínimos/máximos, e que a mão mantém FOV vanilla por padrão.
- Mova mouse durante zoom, compare em 30/60/144 FPS, teste perto dos extremos de pitch. Não deve dar saltos ao soltar. Suavidade zero desativa filtro próprio. Teste abrir inventário, voltar ao jogo e usar luneta.
- Lembrar scroll OFF: recomeça na ampliação inicial. ON: guarda novo nível; feche/reabra o jogo após sair do zoom.

## Cinema
- G e presets laterais: jogador enquadrado; esquerda/direita correspondem ao lado real do jogador. Ombro mostra campo à frente. Frente, alto e baixo devem apontar para o avatar. Teste custom com enquadramento ligado/desligado.
- Girar em torno da fronteira yaw 180°/-180°, andar, correr e pular. Testar paredes, corredores e cantos; posição resolvida após suavização. F5 até primeira pessoa deve desativar G; C/B devem ser mutuamente exclusivos.
- Alterne visão estável e suavidade; teste troca de mundo/respawn. Interação continua com direção real do avatar, não com a câmera deslocada (não foi implementado novo sistema de mira).

## Super FOV
- Em mundo criativo com comandos habilitados, compare `/attribute @s minecraft:movement_speed get` com V ligado/desligado. Caminhe durante o mesmo intervalo numa linha reta e compare coordenadas F3. O atributo e a distância física não devem mudar.
- Teste 80°, 100°, 110° e 130°. FOV extremo naturalmente parece mais rápido e pode distorcer bordas; não é possível eliminar completamente essa percepção sem reduzir o ângulo. Verifique conflitos de atalhos em Controles se houver velocidade real diferente.

## Testes executados fora do jogo
```sh
python3 tests/verify_source.py
mkdir -p /tmp/hs-eye-math
javac -d /tmp/hs-eye-math src/main/java/dev/hs/eyeutils/features/Optics.java tests/OpticsTest.java
java -cp /tmp/hs-eye-math OpticsTest
```
Não são testes dos mixins carregados no Minecraft. A compilação Java 25 e a renderização em jogo continuam necessárias.
