# Assets HEU

O ícone principal é `src/main/resources/assets/hs_eye_utils/icon.png` (1024×1024), já referenciado em fabric.mod.json.

Indicadores: PNG 16×16 com transparência, sem redimensionamento. Nomes de criação e destinos:

| Arquivo original | Nome final |
|---|---|
| HEUNightVisionIcon.png | night_vision.png |
| HEUPetIcon.png | pet_vision.png |
| Zoom (luneta vanilla) | `minecraft:textures/item/spyglass.png` — recurso do jogo, sem cópia |
| HEUFOVIcon.png | fov.png |
| HEUFixedCameraIcon.png | free_camera.png |
| HEUOrbitCameraIcon.png | orbit_camera.png |
| HEUCinematicIcon.png | cinematic_camera.png |

Minecraft exige identificadores em minúsculas. Copie/renomeie para `src/main/resources/assets/hs_eye_utils/textures/gui/sprites/hud/indicators/` ou execute `python tools/import_indicators.py <pasta>` (Windows: `py tools/import_indicators.py <pasta>`). O importador valida dimensões no cabeçalho, aceita maiúsculas/minúsculas nos nomes originais, não sobrescreve sem `--replace` e não modifica os PNGs. Não é necessário Python se fizer manualmente. Em HUD → Estilo: Ícones; se um sprite faltar, usa a bolinha correspondente. Ative Colorir ícones para aplicar a cor configurada; desativado mantém as cores do arquivo. O tamanho é ajustável de 4 a 16 pixels de GUI. Use 16 para renderização sem redução no espaço lógico da GUI.

Na v0.8.1, `HEUPetIcon-frame0.png` é incluído diretamente como `HEU_Pet_ESP_Icon.png`, sem alterar pixels. Novas configurações usam Ícones; configurações existentes conservam o estilo e tamanho escolhidos. Para visualizar o sprite original, selecione HUD → Estilo dos indicadores → Ícones, tamanho 16 e desative Colorir ícones. Os demais sprites ausentes continuam usando bolinhas.

Na v0.8.2, os cinco novos PNGs personalizados são incluídos sem transformação. O Pet ESP permanece idêntico à v0.8.1. O zoom usa a textura do item de luneta diretamente do Minecraft; resource packs que substituem essa textura também alteram o indicador. Um `zoom.png` antigo do HEU é ignorado. O importador não importa mais ícones personalizados de zoom. Estilo, tamanho, tintura e posições existentes são preservados.
