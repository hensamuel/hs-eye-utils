# 0.10.1-dev — correções de câmera e zoom

- SDL: Alt esquerdo e tecla não atribuída usam as constantes do Minecraft 26.3. O teste local anterior confirmou que o mundo voltou a abrir.
- Câmera orbital: mantém o rumo de WASD durante a interação, sincroniza vetor e direções de entrada. Câmera fixa: converte movimento em relação à visão ancorada.
- Editor de velocidade do zoom: seleção explícita, arraste, controles de tempo e velocidade, adição/remoção, restauração e prévia de progresso integrado. Preserva uma curva compartilhada, com durações independentes de entrada/saída/scroll.
- Sodium continua opcional; os dois menus usam o mesmo editor e arquivo de configuração.

A compilação e os testes de jogabilidade desta revisão ainda precisam ser confirmados.

## English

Corrective development update: SDL key mappings, camera-relative movement and a revised zoom speed-curve editor. Sodium remains optional. Build and in-game validation pending.

Pré-release experimental / Experimental pre-release. Minecraft Java 26.3 + Fabric, JDK 25 para compilação. Consulte os créditos de terceiros no repositório.
