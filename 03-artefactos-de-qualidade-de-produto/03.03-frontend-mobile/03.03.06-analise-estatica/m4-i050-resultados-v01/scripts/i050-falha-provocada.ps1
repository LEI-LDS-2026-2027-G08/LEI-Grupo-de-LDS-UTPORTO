# I050 - Demonstracao de que o gate QG-05 bloqueia uma violacao.
# Repoe temporariamente o ApiClient.kt do develop (340da71, com "private" -> SyntheticAccessor),
# corre o gate, guarda os resultados e volta SEMPRE a versao do ramo (mesmo se houver erro).
# Uso: powershell -ExecutionPolicy Bypass -File C:\LDS\i050\i050-falha-provocada.ps1

param(
    [string]$Raiz = "C:\LDS\LEI-Grupo-de-LDS-UTPORTO",
    [string]$Pasta = "C:\LDS\i050"
)
$ErrorActionPreference = "Stop"
$raiz    = $Raiz
$mobile  = Join-Path $raiz "src\frontend-mobile"
$pasta   = $Pasta
$saida   = Join-Path $pasta "falha-provocada"
$ficheiro = "src/frontend-mobile/app/src/main/java/pt/ipp/estg/g08/clinica/core/api/ApiClient.kt"

if (-not $env:JAVA_HOME) { $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr" }
$estado = git -C $raiz status --porcelain -- src/frontend-mobile .github
if ($estado) { throw "Ha alteracoes por fazer commit. Faz primeiro o commit." }

if (Test-Path $saida) { Remove-Item $saida -Recurse -Force }
New-Item -ItemType Directory -Force -Path $saida | Out-Null
git -C $raiz log -1 --format="%H%n%h%n%ad%n%s" --date=iso | Out-File (Join-Path $saida "commit.txt") -Encoding utf8
"Alteracao provocada: $ficheiro reposto de 340da71 (funcao aguardar private)" | Out-File (Join-Path $saida "commit.txt") -Append -Encoding utf8

try {
    cmd /c "git -C `"$raiz`" checkout 340da71 -- $ficheiro 2>&1"
    Push-Location $mobile
    try {
        $inicio = Get-Date
        cmd /c "gradlew.bat ktlintCheck lintDebug --continue > `"$saida\consola.txt`" 2>&1"
        $codigo = $LASTEXITCODE
        $duracao = (Get-Date) - $inicio
        Get-ChildItem "app\build\reports" -Filter "lint-results-debug.*" -ErrorAction SilentlyContinue | Copy-Item -Destination $saida
    }
    finally { Pop-Location }
}
finally {
    cmd /c "git -C `"$raiz`" checkout HEAD -- $ficheiro 2>&1"
}

"codigo_saida=$codigo`nduracao_s=$([math]::Round($duracao.TotalSeconds))" | Out-File (Join-Path $saida "resumo.txt") -Encoding utf8
$zip = Join-Path $pasta "i050-falha-provocada.zip"
if (Test-Path $zip) { Remove-Item $zip -Force }
Compress-Archive -Path (Join-Path $saida "*") -DestinationPath $zip
Write-Host ""
Write-Host "Gate com a falha provocada: codigo $codigo (esperado: diferente de 0)"
Write-Host "Estado do repositorio depois de repor:"
git -C $raiz status --short
Write-Host "Resultados: $zip"
