# 0.12.0-dev

- Câmera Livre (Unlocked Camera, B) e Câmera Fixa (Fixed Camera, C): nomes de exibição novos; IDs antigos preservados para configurações/atalhos. Durante WASD o jogador mantém a orientação de deslocamento mesmo clicando ou segurando ataque/uso; mira livre quando parado.
- Linha do tempo do zoom: entrada, saída e scroll independentes; cada ponto indica tempo e progresso relativo da transição. Fade de 0% a 100% de cada segmento, entre linear e smoothstep. Inserir/remover pontos, duração em ms. Interrupções partem do zoom atual. O esquema 13 migra a curva de velocidade anterior por amostragem (aproximação).
- Menu próprio com painel compacto, molduras e navegação lateral quando há espaço, sem preview de skin.
- Cinco ícones 16×16 novos fornecidos pelo autor, renomeados para recursos válidos. Ícones vanilla de zoom e visão noturna mantidos.
- Preserva JSON portátil e padrões de zoom da 0.11.0-dev.

Compilação JDK 25 e validação visual/jogabilidade pendentes.

## English

Unlocked/Fixed Camera names, stable movement facing during attack/use, independent zoom keyframe timelines, framed native menu, new author-provided HUD icons. Configuration schema 13 migrates previous curves approximately.
