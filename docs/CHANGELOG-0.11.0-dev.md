# 0.11.0-dev

- Novos padrões de zoom: 6× inicial/mínimo, 64× máximo, scroll 30%, mouse 1,30, suavidade 0,25, entrada 250 ms, saída 500 ms. Perfis existentes não são redefinidos.
- Transição sem gráfico editável ou visualização: duração e fases em controles simples.
- Configurações JSON: editar texto compacto no jogo, copiar/colar, exportar JSON formatado para config/hs-eye-utils-share.json, ler arquivo e aplicar explicitamente. Backup em config/hs-eye-utils-before-import.json. Importação valida objeto, versão e tamanho; usa normalização existente. Versões futuras de esquema são recusadas. Estados ativos de câmera e zoom não são compartilhados. Atalhos vanilla permanecem em options.txt.
- Câmera orbital: preserva orientação de cabeça/corpo durante captura do mouse; reinicia rumo transitório ao sair. WASD relativo continua configurável.
- Removido workflow automático do GitHub; compilação manual com JDK 25 e Gradle.

Compilação e teste no jogo pendentes.

## English

New zoom defaults, simplified transition settings, portable JSON text/file import and export with backup, orbital camera rotation refinements, manual builds. Existing settings preserved. Runtime verification pending.
