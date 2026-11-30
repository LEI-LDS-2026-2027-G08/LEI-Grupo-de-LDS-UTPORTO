# I050 - Recolha dos resultados "depois" (gate QG-05 com a configuracao da I050).
# Nao altera o repositorio: so le o codigo, corre o Gradle e copia os relatorios.
# Uso (PowerShell, a partir de qualquer pasta):
#   powershell -ExecutionPolicy Bypass -File C:\LDS\i050\i050-recolha-depois.ps1

param(
    [string]$Raiz = "C:\LDS\LEI-Grupo-de-LDS-UTPORTO",
    [string]$Pasta = "C:\LDS\i050"
)
$ErrorActionPreference = "Stop"
$raiz   = $Raiz
$mobile = Join-Path $raiz "src\frontend-mobile"
$pasta  = $Pasta
$saida  = Join-Path $pasta "depois"

if (-not $env:JAVA_HOME) { $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr" }

# 1. Confirmar que o repositorio esta limpo (nao se analisam alteracoes locais)
$estado = git -C $raiz status --porcelain -- src/frontend-mobile .github
if ($estado) { throw "Ha alteracoes por fazer commit em src/frontend-mobile ou .github. Faz primeiro o commit." }
$ramo = git -C $raiz rev-parse --abbrev-ref HEAD
if ($ramo -eq "develop" -or $ramo -eq "main") { throw "Estas no $ramo. Muda para o ramo da I050." }

if (Test-Path $saida) { Remove-Item $saida -Recurse -Force }
New-Item -ItemType Directory -Force -Path (Join-Path $saida "padrao") | Out-Null

# 2. Identificacao da versao analisada e das ferramentas
git -C $raiz log -1 --format="%H%n%h%n%ad%n%s" --date=iso | Out-File (Join-Path $saida "commit.txt") -Encoding utf8
git -C $raiz rev-parse --abbrev-ref HEAD | Out-File (Join-Path $saida "commit.txt") -Append -Encoding utf8

Push-Location $mobile
try {
    cmd /c "gradlew.bat --version > `"$saida\gradle-versao.txt`" 2>&1"
    cmd /c "gradlew.bat :app:dependencies --configuration ktlint > `"$saida\ktlint-versao.txt`" 2>&1"

    # 3. Gate QG-05 com a configuracao da I050 (checkAllWarnings, checkTestSources, warningsAsErrors)
    $inicio = Get-Date
    cmd /c "gradlew.bat ktlintCheck lintDebug --continue > `"$saida\padrao\consola.txt`" 2>&1"
    $codigoPadrao = $LASTEXITCODE
    $duracaoPadrao = (Get-Date) - $inicio
    if (Test-Path "app\build\reports\ktlint") { Copy-Item "app\build\reports\ktlint" (Join-Path $saida "padrao") -Recurse }
    Get-ChildItem "app\build\reports" -Filter "lint-results-debug.*" -ErrorAction SilentlyContinue | Copy-Item -Destination (Join-Path $saida "padrao")

}
finally {
    Pop-Location
}

@(
    "data=$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz')"
    "padrao.codigo_saida=$codigoPadrao"
    "padrao.duracao_s=$([math]::Round($duracaoPadrao.TotalSeconds))"
    "so=$([System.Environment]::OSVersion.VersionString)"
) | Out-File (Join-Path $saida "resumo.txt") -Encoding utf8

$zip = Join-Path $pasta "i050-depois-resultados.zip"
if (Test-Path $zip) { Remove-Item $zip -Force }
Compress-Archive -Path (Join-Path $saida "*") -DestinationPath $zip
Write-Host ""
Write-Host "Gate QG-05: codigo $codigoPadrao ($([math]::Round($duracaoPadrao.TotalSeconds)) s)"
Write-Host "Resultados: $zip"
