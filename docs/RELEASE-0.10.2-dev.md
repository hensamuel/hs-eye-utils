# 0.10.2-dev — orientação do jogador e usabilidade do zoom

- Câmera fixa (C): o jogador passa a olhar na direção de WASD em relação à câmera ancorada, sem alterar sua posição ou rotação. Mouse-look não sobrescreve a orientação durante deslocamento; atacar e usar continuam permitindo mirar.
- Câmera orbital (B): atualiza a orientação do corpo e da cabeça junto com o yaw do jogador, preservando direção de deslocamento e independência da câmera.
- Editor de curva: sem predefinições; início, meio e fim identificados; durações reais de entrada, saída e scroll; ponto e segmentos afetados destacados, com indicações de aceleração, desaceleração e velocidade constante. Mantém os pontos, controles de tempo/velocidade e o cálculo de progresso integrado já funcionais na v0.10.1-dev.
- Sem alterações nas dependências ou no formato de configuração.

Compilação e teste no jogo desta revisão pendentes.

## English

Fixed and orbital camera: explicit player body/head facing while moving. Zoom speed editor labels phases, actual transition durations and affected segments, indicating acceleration, deceleration or constant speed; no presets. No dependency or configuration format changes. Build and runtime verification pending.

Pré-release experimental / Experimental pre-release. Minecraft Java 26.3, Fabric, JDK 25.
