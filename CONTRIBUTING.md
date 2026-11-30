# Contribuindo com HS Eye Utils

Contribuições, traduções, correções e melhorias são bem-vindas. O projeto é distribuído sob The Unlicense; preserve os avisos de terceiros e só envie material que você possa redistribuir.

## Antes de modificar

Leia [ambiente de desenvolvimento](docs/DEVELOPMENT.md), [arquitetura](docs/ARCHITECTURE.md) e [testes](docs/TESTING.md). A base da v1.1.0 usa Minecraft 26.3, Fabric, NeoForge, Forge e Java 25. Não atualize dependências, protocolo ou schema apenas para resolver um problema não relacionado.

## Fluxo sugerido

1. Faça um fork e clone seu fork.
2. Crie uma branch a partir de development: `git switch -c fix/nome-do-problema`.
3. Faça uma alteração pequena, com commits descritivos; mantenha configurações existentes e compatibilidade.
4. Rode verificações estáticas, testes Java e build. Valide no jogo com e sem os mods opcionais relevantes.
5. Abra um pull request explicando o problema, a solução, versões testadas, testes feitos e limitações. Inclua screenshots quando úteis.

## Princípios do projeto

- Um único menu nativo; Sodium é apenas uma rota de entrada opcional.
- A câmera fixa modifica somente a pose visual; jamais redirecione WASD ou force rotação do jogador nela. Movimento relativo pertence à câmera livre.
- Funcionalidades visuais não devem alterar atributos, efeitos ou estado de servidor. O Inspect opcional é somente leitura e deve respeitar alcance, alvo real, permissões e limites de dados.
- Delegação automática das funções sobrepostas; não adicione opções redundantes de compatibilidade.
- Configurações devem ser intuitivas, com descrições úteis, valores limitados e persistência única em ConfigManager.
- Inclua todas as chaves novas nos quatro arquivos de idioma. Use Lang.tr/Component.translatable para texto visível.
- Preserve IDs de recursos, chaves JSON e canais de protocolo; mudanças incompatíveis exigem migração documentada.
- Não copie código ou assets de outros mods sem licença compatível. Atualize os créditos quando necessário.

## Relatar problemas

Informe a versão HEU, Minecraft, modloader e suas dependências, Java, sistema, outros mods, passos para reproduzir e resultado esperado/observado. Para falhas de compilação, envie a primeira mensagem de erro; para crashes, o trecho relevante de `logs/latest.log` ou crash report. Remova tokens, IPs privados e outros dados pessoais antes de compartilhar.

## Versionamento

SemVer: 1.0.0 é a primeira versão estável. PATCH corrige bugs de forma compatível; MINOR adiciona funcionalidades compatíveis; MAJOR sinaliza incompatibilidades. O sufixo `-dev` identifica versões em desenvolvimento. A versão oficial é definida em `gradle.properties`, e todos os loaders recebem o mesmo valor no build. Os JARs terminam em `-fa`, `-nf` e `-fo`, respectivamente; esses sufixos não fazem parte da versão SemVer interna.
