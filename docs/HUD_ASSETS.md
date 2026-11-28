# Assets HEU

O ícone principal permanece em `src/main/resources/assets/hs_eye_utils/icon.png` (1024×1024).

Os cinco indicadores PNG 16×16 mantêm exatamente os nomes fornecidos pelo autor no diretório `src/main/resources/assets/hs_eye_utils/textures/gui/sprites/hud/indicators/`.

| Nome original no repositório | Nome no recurso compilado |
|---|---|
| `HEU_Super_FOV_Icon.png` | `fov.png` |
| `HEU_Pet_ESP_Icon.png` | `pet_vision.png` |
| `HEU_Unlocked_Camera_Icon.png` | `unlocked_camera.png` |
| `HEU_Cinematic_Camera_Icon.png` | `cinematic_camera.png` |
| `HEU_Fixed_Camera_Icon.png` | `fixed_camera.png` |

O Minecraft exige identificadores de recursos em minúsculas. A tarefa Gradle `processResources` faz o mapeamento automaticamente na saída de compilação, sem modificar os arquivos-fonte nem os pixels. Os nomes internos das configurações e os identificadores usados pelo HUD permanecem compatíveis.

Para importar novas versões dos sprites, substitua diretamente os PNGs originais ou use `python tools/import_indicators.py <pasta> --replace`. O importador valida o tamanho de 16×16 e copia os arquivos sem transformação.

Visão noturna e zoom continuam utilizando os recursos vanilla. Em HUD → Estilo, selecione Ícones para visualizar os sprites; a tintura é opcional e o tamanho lógico pode variar de 4 a 16 pixels.
