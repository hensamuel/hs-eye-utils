# 0.8.2 (PATCH, numeração solicitada)

- K abre o menu próprio independentemente da presença de Sodium. O botão Abrir no Sodium na aba Visão abre a integração existente; caso o bridge falhe, o menu próprio continua acessível. As opções de vídeo do Sodium continuam com a integração HEU.
- Ambos os menus editam a mesma configuração persistente, sem mudança de schema. Aplique as alterações pendentes no Sodium antes de sair.
- Incluídos cinco PNGs transparentes 16×16: visão noturna, FOV, câmera fixa, livre e cinematográfica. Pet ESP mantido byte a byte. Zoom usa a textura vanilla da luneta diretamente, sem `zoom.png` próprio. Modos bolinha/ícone, cor opcional e tamanho permanecem configuráveis.
- Dependências e versão de Sodium de compilação não mudaram. A compatibilidade de execução com Sodium 0.9.2 ainda deve ser testada.

## Teste no jogo

1. Sem Sodium: K abre a tela própria e o botão Sodium não aparece.
2. Com Sodium: K abre a tela própria; botão Abrir no Sodium abre a tela integrada e voltar retorna ao menu próprio. Testar também acesso pelas opções de vídeo.
3. Alterar uma opção no menu próprio, abrir Sodium e verificar valor. Alterar no Sodium, aplicar e voltar ao próprio; verificar valor e persistência após reiniciar.
4. HUD em Ícones, tamanho 16, tintura desligada: conferir os sete indicadores, com atenção à luneta e ao Pet ESP. Repetir no editor de posição e com tamanho 4–15. Testar Bolinhas e tintura.
5. Compilar com JDK 25, testar Sodium 0.9.3 e, separadamente, 0.9.2 com Iris se compatível. Não carregar dois JARs do Sodium simultaneamente.

A validação estrutural não substitui a compilação Gradle nem o teste de execução.
