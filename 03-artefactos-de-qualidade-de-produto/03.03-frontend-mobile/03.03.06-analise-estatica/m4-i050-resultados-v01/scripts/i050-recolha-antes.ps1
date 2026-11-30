# I050 - Recolha dos resultados "antes" da analise estatica do frontend mobile.
# Nao altera o repositorio: so le o codigo, corre o Gradle e copia os relatorios.
# Uso (PowerShell, a partir de qualquer pasta):
#   powershell -ExecutionPolicy Bypass -File C:\LDS\i050\i050-recolha-antes.ps1

param(
    [string]$Raiz = "C:\LDS\LEI-Grupo-de-LDS-UTPORTO",
    [string]$Pasta = "C:\LDS\i050"
)
$ErrorActionPreference = "Stop"
$raiz   = $Raiz
$mobile = Join-Path $raiz "src\frontend-mobile"
$pasta  = $Pasta
$saida  = Join-Path $pasta "antes"
$init   = Join-Path $pasta "i050-exaustivo.init.gradle"

if (-not $env:JAVA_HOME) { $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr" }
if (-not (Test-Path $init)) { throw "Falta $init" }

# 1. Confirmar que o repositorio esta limpo (nao se analisam alteracoes locais)
$estado = git -C $raiz status --porcelain -- src/frontend-mobile
if ($estado) { throw "Ha alteracoes locais em src/frontend-mobile. Faz 'git stash' ou descarta-as antes." }

if (Test-Path $saida) { Remove-Item $saida -Recurse -Force }
New-Item -ItemType Directory -Force -Path (Join-Path $saida "padrao"), (Join-Path $saida "exaustivo") | Out-Null

# 2. Identificacao da versao analisada e das ferramentas
git -C $raiz log -1 --format="%H%n%h%n%ad%n%s" --date=iso | Out-File (Join-Path $saida "commit.txt") -Encoding utf8
git -C $raiz rev-parse --abbrev-ref HEAD | Out-File (Join-Path $saida "commit.txt") -Append -Encoding utf8

Push-Location $mobile
try {
    cmd /c "gradlew.bat --version > `"$saida\gradle-versao.txt`" 2>&1"
    cmd /c "gradlew.bat :app:dependencies --configuration ktlint > `"$saida\ktlint-versao.txt`" 2>&1"

    # 3. Execucao padrao (o gate QG-05 tal como esta no repositorio)
    $inicio = Get-Date
    cmd /c "gradlew.bat ktlintCheck lintDebug --continue > `"$saida\padrao\consola.txt`" 2>&1"
    $codigoPadrao = $LASTEXITCODE
    $duracaoPadrao = (Get-Date) - $inicio
    if (Test-Path "app\build\reports\ktlint") { Copy-Item "app\build\reports\ktlint" (Join-Path $saida "padrao") -Recurse }
    Get-ChildItem "app\build\reports" -Filter "lint-results-debug.*" -ErrorAction SilentlyContinue | Copy-Item -Destination (Join-Path $saida "padrao")

    # 4. Execucao exploratoria (todas as regras do Android Lint, com os testes, severidade original)
    $inicio = Get-Date
    cmd /c "gradlew.bat lintDebug --init-script `"$init`" --continue > `"$saida\exaustivo\consola.txt`" 2>&1"
    $codigoExaustivo = $LASTEXITCODE
    $duracaoExaustivo = (Get-Date) - $inicio
    Get-ChildItem "app\build\reports" -Filter "lint-results-debug.*" -ErrorAction SilentlyContinue | Copy-Item -Destination (Join-Path $saida "exaustivo")
}
finally {
    Pop-Location
}

@(
    "data=$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz')"
    "padrao.codigo_saida=$codigoPadrao"
    "padrao.duracao_s=$([math]::Round($duracaoPadrao.TotalSeconds))"
    "exaustivo.codigo_saida=$codigoExaustivo"
    "exaustivo.duracao_s=$([math]::Round($duracaoExaustivo.TotalSeconds))"
    "so=$([System.Environment]::OSVersion.VersionString)"
) | Out-File (Join-Path $saida "resumo.txt") -Encoding utf8

$zip = Join-Path $pasta "i050-antes-resultados.zip"
if (Test-Path $zip) { Remove-Item $zip -Force }
Compress-Archive -Path (Join-Path $saida "*") -DestinationPath $zip
Write-Host ""
Write-Host "Execucao padrao: codigo $codigoPadrao ($([math]::Round($duracaoPadrao.TotalSeconds)) s)"
Write-Host "Execucao exaustiva: codigo $codigoExaustivo ($([math]::Round($duracaoExaustivo.TotalSeconds)) s)"
Write-Host "Resultados: $zip"
