# HS Eye Utils 1.0.0

Primeira versão estável do projeto. Base: v0.13.1-dev, aprovada pelo autor para promoção. Minecraft Java 26.3 / Fabric / JDK 25.

## Destaques

- Visão noturna local, Pet Vision com seleção de pets próprios e Super FOV sem alterar atributos.
- Zoom configurável até 128×, memória, sensibilidade e editor de timeline.
- Câmera fixa com controles vanilla, câmera livre independente e cinema com presets, perfis, suavização e colisão.
- HUD personalizável e prévias de alimentação/saturação.
- Eye Inspect local e suporte opcional read-only no servidor para dados adicionais de máquinas e inventários.
- Menu nativo rolável, tooltips, quatro idiomas e integração Sodium de redirecionamento.
- Delegação automática de recursos sobrepostos a Jade, Zoomify, AppleSkin e Camera Utils.

## Alterações desde a candidata

- Versão de build promovida de 0.13.1-dev para 1.0.0.
- README atualizado para usuários e contribuidores.
- Guias de arquitetura, desenvolvimento, testes e Eye Inspect atualizados.
- Histórico anterior arquivado, mantendo changelogs existentes.
- Nenhuma alteração funcional em Java, assets, dependências ou protocolo. Schema 15 preservado.

## Compatibilidade

Servidor opcional; prévias de inventário no dedicado dependem de opt-in administrativo. Mods adicionais precisam ser compatíveis com Minecraft/Fabric usados. Dados não sincronizados podem ficar indisponíveis. O limite de zoom é 128×, máximo padrão 64×. A largura do Inspect é ajustável, mas não há escala integral independente de textos/ícones.

A versão fonte está pronta para compilar; a publicação do JAR deve ocorrer após o build limpo. Consulte [TESTING.md](TESTING.md) e [README.md](../README.md).
