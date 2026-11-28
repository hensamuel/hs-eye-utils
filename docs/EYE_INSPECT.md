> Atualização v0.6.1: este documento descreve a base v0.6.0. Para o novo suporte opcional a máquinas e limites de compatibilidade, veja [TESTE_V061.md](TESTE_V061.md).

# Eye Inspect (0.6.0)

Implementação independente inspirada na finalidade do Jade (https://github.com/Snownee/Jade/tree/26.3-fabric). Sem dependência Jade, sem uso de seu código. Usa mc.hitResult (alcance e oclusão vanilla), sem sondar atrás de paredes, enviar pacotes adicionais ou ler inventários remotos. Painel superior central, arrastável, opacidade ajustável, atalho I remapeável. O painel é suspenso em câmeras especiais, menus, F1 e, por padrão, quando Jade está instalado. Nome do alvo e do mod, ícone de bloco/item quando disponível, quantidade de item dropado, vida e armadura conhecidas pelo cliente, crescimento de CropBlock/nether wart, estados redstone POWER/POWERED/LIT, adequação da ferramenta para drops quando requerida e distância opcional. Não informa tipo ideal de ferramenta, níveis de baús, temporizadores de fornalha, combustível, inventários nem outros dados privados do servidor. Não inclui API de addons Jade. Dados podem ser incompletos em servidores sem sincronização.

## Testes manuais (pendentes)

1. Com e sem Sodium, verificar que a aba Inspect e opções do HUD funcionam e persistem. Testar com Jade; painel HEU deve sumir se a opção de compatibilidade estiver ligada.
2. Mirar pedra, trigo de diferentes idades, verruga, pó redstone e alavanca; comparar estados. Mirar item dropado, animal e mob; comparar vida conhecida. Mirar ar, abrir inventário e F1; painel deve desaparecer.
3. Testar arraste em diferentes resoluções, tamanho de GUI, opacidade e nomes longos. Ativar câmera fixa/orbital/cinematográfica; painel deve sumir.
4. Importar um PNG e deixar demais ausentes; selecionar Ícones; verificar fallback e cores originais/tonalização. Testar drag com botão esquerdo.
5. Compilar JDK 25, Gradle >=9.8, Minecraft 26.3 e testar regressões do zoom e câmeras.
