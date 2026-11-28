# Eye Inspect — 1.0.0

Painel de informações do alvo, independente do Jade e sem depender de sua API. Quando Jade está instalado, o painel HEU e as solicitações do cliente são desativados automaticamente. Não há opção de forçar os dois painéis simultaneamente.

## O que pode mostrar

Nome, origem, ícone, vida/armadura, dono e detalhes de entidades, estimativas de montaria, crescimento, estados relevantes de redstone, ferramenta adequada e progresso de mineração; dados de máquinas, energia/fluidos e prévia de inventários quando disponíveis. Nem todo bloco/entidade de outro mod tem suporte. O painel usa o alvo vanilla, é suspenso com menu/F1/câmeras especiais e pode exigir Shift para informações detalhadas.

Personalização: posição arrastável, opacidade 20–100%, largura 80–180%, cores HEX de fundo, título e destaque. O tamanho é largura do painel, não escala integral de texto. Atalho I.

## Fluxo de dados

```text
Alvo vanilla (mc.hitResult)
    -> TargetInspector + LocalInspectProviders -> painel
    -> InspectClient (somente se canal disponível)
        -> InspectProtocol -> InspectServer
        -> ContainerInspection / ResourceInspection
        <- snapshot limitado e validado
    -> painel (somente alvo/mundo atuais)
```

O cliente funciona sem o mod no servidor; informações não disponíveis não devem ser inventadas. O protocolo próprio usa inspect_request_v3 / inspect_response_v3 para blocos e inspect_entity_request_v1 / inspect_entity_response_v1 para entidades. Não é compatível com o protocolo Jade.

## Servidor opcional

Instale a mesma versão do HEU e Fabric API no servidor para habilitar os canais. A leitura é somente leitura; não há interação de inventário nem alteração de estado. O servidor integrado habilita prévias de inventário/slots de fornalha por padrão, enquanto o dedicado exige opt-in para elas.

Propriedades JVM disponíveis no servidor dedicado:

```text
-Dhs_eye_utils.inspect.containers=true
-Dhs_eye_utils.inspect.furnaceSlots=true
```

Coloque as propriedades antes de `-jar` no comando Java usado pelo seu servidor, se o administrador decidir habilitá-las. O servidor valida alvo, alcance e oclusão, aplica limitação de requisições e respeita restrições dos contêineres implementadas pelo provedor. Não habilite em servidor público sem avaliar as regras de privacidade e gameplay. Outros dados de máquinas podem estar disponíveis sem esses dois opt-ins.

## Limites de implementação

- Pedidos espaçados em aproximadamente 300 ms no cliente e limitados a 200 ms no servidor; snapshots expiram após cerca de 1 s.
- Respostas associadas a alvo, mundo e serial; mudanças de alvo invalidam caches.
- Inventário: até 54 slots, 8192 caracteres no formato de transporte, somente identificador e contagem; dados completos/NBT não são enviados nesse snapshot.
- Medições de máquinas possuem formato limitado; respostas de detalhes têm limite de 512 caracteres no protocolo.
- Baús de barcos/carrinhos e animais com inventário dependem dos tipos suportados e das verificações de acesso. Não assuma suporte universal.
- Energia/fluidos usam integrações de capacidades disponíveis; não abra transações de escrita.
- Vida/saturação/detalhes podem ser incompletos quando o servidor não os sincroniza.

## Estender provedores

Adicione leitura isolada em LocalInspectProviders ou ResourceInspection, mantenha o HUD separado, normalize dados e trate falhas de integração sem quebrar outros provedores. Novos payloads devem ter limites explícitos, validação no servidor, compatibilidade documentada e testes de dados inválidos. Preserve a natureza read-only.

Teste blocos, entidades, máquinas, contêineres vazios e cheios, alvo fora de alcance, alvo atrás de parede, troca de mundo, servidor sem HEU e servidor com opt-in ligado/desligado. Consulte [TESTING](TESTING.md).
