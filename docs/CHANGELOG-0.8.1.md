# 0.8.1 (SemVer)

- Inclui o PNG original do Pet ESP (16×16 RGBA), como sprite `hud/indicators/pet_vision`. O importador aceita também `HEUPetIcon-frame0.png`.
- Estilo Ícones como padrão para novas configurações; configurações existentes preservadas. Os demais indicadores sem sprite continuam usando bolinhas.
- Eye Inspect: fallback de energia e fluido para armazenamento sem face quando a face observada não oferece armazenamento; sem somar faces, sem transferências ou alteração no protocolo. Provedores locais de bloco isolam falhas de APIs de terceiros e registram um aviso por provedor.
- Mantém as dependências, licença MIT, câmeras, zoom e integração opcional com Sodium.

Validação: verificações estruturais, PNG e testes Java independentes do jogo. Compilação Gradle com JDK 25 e testes reais com mods ainda pendentes. Não garante compatibilidade universal; APIs proprietárias podem requerer adaptadores específicos. O fallback não altera a validação de alcance, alvo ou bloqueio de contêineres no servidor.
