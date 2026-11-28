# Eye Inspect 0.7.0 — arquitetura e validação

Base: ZIP 0.6.1 disponibilizado anteriormente, não uma cópia do projeto local do usuário.

## Referências funcionais (não copiadas)

- Jade 26.3 Fabric: https://github.com/Snownee/Jade/tree/26.3-fabric
- Documentação de plugins e separação de provedores cliente/servidor: https://jademc.readthedocs.io/en/1.x/plugins20/getting-started/
- Comportamento do cliente e opções: https://github.com/Snownee/Jade/blob/26.3-fabric/src/main/java/snownee/jade/JadeClient.java
- Referência de assinaturas Minecraft 26.3: https://aldak0.ru/javadoc/26.3.x/ (Javadoc de NeoForge, não prova compatibilidade Fabric).

O HEU implementa um fluxo próprio, mais simples: alvo vanilla ou raycast opcional de fluido -> lista de leitores locais -> cache de medições remotas -> linhas e ícones -> renderizador. A lista interna de leitores é extensível no código, mas ainda não é uma API pública para add-ons. Não utiliza código, protocolo ou texturas do Jade nesta revisão. Preserva licença MIT existente; não foi feita auditoria jurídica completa do código anterior.

## Informações e dependências

| Informação | Origem |
|---|---|
| Tipo de ferramenta, drops, crescimento, redstone, estados como umidade, mel, portas, direção | Estado local |
| Vida, armadura, filhote, doméstico, pet próprio | Entidade sincronizada |
| Fluido no mundo (opção desativada por padrão) | Raycast local dentro do alcance do jogador |
| Nome do mod e recursos do item | Registry e APIs locais |
| Fundição, energia, fluido de máquina | Servidor HEU com canal v2, apenas APIs suportadas |
| Entrada, combustível e saída | Resumo de IDs e quantidades de fornalhas desbloqueadas; somente em detalhes |

O ícone de ferramenta é um exemplo de categoria, não uma indicação de nível mínimo. O aviso de drops depende da ferramenta na mão e da exigência de ferramenta do bloco; outras condições de loot, como Silk Touch, não são avaliadas. Modded states com os mesmos nomes podem ter semântica diferente; não há adaptadores específicos para todos os mods. Informações remotas indisponíveis são omitidas.

### Servidor

Por padrão o servidor integrado permite o resumo de slots de fornalha. Em servidor dedicado, só é enviado com `-Dhs_eye_utils.inspect.furnaceSlots=true` nos argumentos da JVM do servidor. `false` desativa inclusive no integrado. Não consulta inventários genéricos, baús, NBT ou conteúdo de itens; não tenta abrir fechaduras, e o resumo de fornalha é omitido se bloqueada ou se `canOpen` falhar. Servidores com sistemas de proteção externos precisam avaliar a integração antes de ativar o recurso. O servidor integrado pode incluir LAN; use `false` se não desejar compartilhamento de slots. Canal v2 tem limite de 512 caracteres, até 6 leituras, frequência limitada, validação de alcance, alvo e chunk carregado, expiração e verificação de estado/face no cliente. Não é compatível com o protocolo do Jade nem com o canal v1 do HEU. O cliente não depende de instalação no servidor.

## Teste em jogo (pendente)

1. Compile com JDK 25 e Gradle Wrapper 9.8+, sem apagar caches. Teste a instância sem Sodium e com `-PtestSodium=true` após mover o JAR para libs.
2. Mire em pedra/minérios com diferentes ferramentas e sem item; valide indicação de drops, barra de quebra, cancelamento e troca de alvo. Observe os detalhes ao agachar.
3. Mire em trigo, beterraba, verruga, redstone, portas, abelheira, terra arada. Compare estados com F3 quando aplicável.
4. Mire em pets seus e de outros, filhotes, mobs, jogadores e itens no chão. Confira corações, armadura e ícones.
5. Ative líquidos no mundo no menu de detalhes; teste água, lava, bloco encharcado e entidades na frente.
6. No mundo integrado, use fornalha, alto-forno e defumador; confira medidor e entradas/saídas ao agachar. Teste um servidor dedicado v2 com e sem configuração explícita de slots; confirme ausência de dados de fornalha bloqueada e de baús. Teste um servidor vanilla ou HEU v1: apenas dados locais.
7. Com mods Fabric compatíveis, teste tanques, baterias e itens com armazenamento. Ausência de API ou dados sincronizados deve resultar em ausência de linha, nunca capacidade inventada. Create RPM/stress, Mekanism e Draconic Evolution precisam de integração/loader/versão específicos ainda não validados.
8. Teste GUI Scale, resolução baixa, painel reposicionado, HUD oculto, mudança de dimensão, câmeras, zoom, Pet Vision, compatibilidade Jade/AppleSkin e nomes de itens em inventário.

Validação executada aqui: 10 verificações estruturais, parser sintático do JDK 21 para 38 classes, testes Java independentes de InspectMath, Optics e MachineReading. Não há validação de tipos contra Minecraft/Fabric, mixins, Gradle ou execução real.
