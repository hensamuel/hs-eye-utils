# 0.10.3-dev — transições do zoom e WASD

- Substitui a edição manual de pontos por cinco controles: duração ao pressionar, soltar e rolar; percentual de aceleração inicial e desaceleração final. O gráfico é apenas uma prévia da velocidade. Sem predefinições.
- A curva interna é gerada pelas duas fases e compartilhada pelas três transições. Mantém as durações existentes. A antiga curva manual é substituída pelas fases de 25% e 35% por padrão.
- Migração de configuração 11 → 12: reativa a orientação WASD se a câmera orbital já estiver ligada. A opção permanece editável; novo nome e descrição esclarecem o efeito. Não força a preferência em migrações posteriores.
- Testes estruturais: remove dependência de versão fixa e atualiza a expectativa do esquema; acrescenta casos matemáticos das rampas.

Compilação e jogabilidade pendentes.

## English

Five zoom transition sliders replace manual curve editing; read-only speed preview, no presets. Existing durations are retained, old manual shape replaced by 25% acceleration and 35% deceleration defaults. Schema migration re-enables camera-relative movement for existing active orbital sessions once. Runtime verification pending.

Pré-release experimental / Experimental pre-release. Minecraft Java 26.3, Fabric, JDK 25.
