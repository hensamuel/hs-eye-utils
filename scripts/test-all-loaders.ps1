# Compila os três projetos antes de abrir clientes em janelas de terminal separadas.
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Push-Location $root
try {
    foreach ($project in @('.', 'neoforge', 'forge')) {
        & .\gradlew.bat -p $project build --no-daemon @args
        if ($LASTEXITCODE -ne 0) { throw "Falha na compilação: $project" }
    }
    $loaders = [ordered]@{ Fabric = '.'; NeoForge = 'neoforge'; Forge = 'forge' }
    $previous = $env:HEU_DEV_LOADER
    try {
        foreach ($loader in $loaders.Keys) {
            $env:HEU_DEV_LOADER = $loader
            $project = $loaders[$loader]
            # Argumentos adicionais são repassados sem interpolação pelo cmd.exe.
            $quotedArgs = @($args | ForEach-Object { '"' + $_ + '"' })
            $command = ('title HEU - ' + $loader + ' && call gradlew.bat -p ' + $project + ' runClient --no-daemon --max-workers=2 ' + ($quotedArgs -join ' '))
            Start-Process -FilePath $env:ComSpec -WorkingDirectory $root -ArgumentList '/k', $command
        }
    } finally {
        $env:HEU_DEV_LOADER = $previous
    }
} finally {
    Pop-Location
}
