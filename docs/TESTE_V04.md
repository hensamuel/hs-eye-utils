# Checklist v0.4.0

Validação local desta entrega: sintaxe Java (parser JDK 21, não compilação), JSON, estrutura e regras estáticas. JDK 25 e dependências completas não disponíveis no ambiente de criação. Não é um JAR testado.

1. `./gradlew clean build` com JDK 25 / Gradle 9.9.0+.
2. Sem Sodium no classpath: K abre HS Eye Utils com abas, não opções de vídeo. Confira `run/logs/latest.log` e conflitos de keybind se abrir outra tela.
3. Com Sodium 0.9.3: K abre a página Visão no Sodium; ajuste e aplique tamanho do HUD e opções de alimentação; confirme persistência ao alternar instalações.
4. Teste todos os botões, sliders, cores, modo ícones sem PNG, posição arrastável e resolução pequena. Confirme ausência de duplicatas do Sodium no log.
5. Em sobrevivência, reduza fome/saturação; segure alimentos diferentes na mão principal/secundária. Verifique ícones translúcidos, contorno dourado e o limite de 20 pontos. Teste com AppleSkin para verificar que não sobrepõe a visualização.
6. Repita testes de regressão da v0.3: pets, zoom, câmeras C/B/G, FOV e visão noturna. Não foram modificados os mixins de câmera ou filtros de pets.

Observação: bridge de abertura direta usa classes internas de Sodium 0.9.3, verificadas no código-fonte da tag mc26.3-0.9.3; versões futuras podem exigir adaptação. A API de opções continua pública. Se houver alterações pendentes no Sodium, aplique antes de abrir editores auxiliares. Saturação do servidor não é sincronizada pelo HS Eye Utils.
