# setup-curl-alias.ps1
# Cria/atualiza o alias `curl` para apontar para `curl.exe` no profile do PowerShell
# Faz backup do profile antes de alterar e aplica o alias na sessão atual.

$profilePath = $PROFILE
if (!(Test-Path -Path $profilePath)) { New-Item -Type File -Path $profilePath -Force | Out-Null }

$entryRemove = 'Remove-Item -Path Alias:curl -ErrorAction SilentlyContinue'
$entryNew = 'New-Alias -Name curl -Value curl.exe'

# Faz backup do profile antes de alterar
$backupPath = "$profilePath.bak"
Copy-Item -Path $profilePath -Destination $backupPath -Force

# Adiciona entradas se não existirem (verifica conteúdo do profile de forma robusta)
$profileContent = ""
if (Test-Path -Path $profilePath) {
  $profileContent = Get-Content -Path $profilePath -Raw -ErrorAction SilentlyContinue
}
if ($profileContent -notlike "*$entryNew*") {
  Add-Content -Path $profilePath -Value $entryRemove
  Add-Content -Path $profilePath -Value $entryNew
  Write-Output "Profile atualizado: $profilePath (backup em $backupPath)"
} else {
  Write-Output "Profile já contém o alias. Nenhuma alteração feita no profile."
}

# Para evitar conflitos com o alias interno do PowerShell, definimos uma função `curl`
$funcMarker = 'function curl {'
$funcDef = @'
function curl {
    param(
        [Parameter(ValueFromRemainingArguments = $true)]
        $Args
    )
    & '"'curl.exe'"' @Args
}
'@

# Se a função não existir no profile, adiciona-a
if ($profileContent -notlike "*$funcMarker*") {
  Add-Content -Path $profilePath -Value "`n$funcDef"
  Write-Output "Função curl adicionada ao profile: $profilePath"
} else {
  Write-Output "Profile já contém a função curl. Nenhuma alteração feita na função."
}

# Aplicar imediatamente na sessão atual: remove alias e define a função
Remove-Item -Path Alias:curl -ErrorAction SilentlyContinue -Force
Invoke-Expression $funcDef

Write-Output "Alias aplicado nesta sessão. Teste abaixo:"
Write-Output "curl -s http://localhost:8080/actuator/health"
Write-Output "Para recarregar o profile na sessão atual execute: . $PROFILE"
Write-Output "Para executar este script (se necessário): .\setup-curl-alias.ps1"

# --- Garantia adicional: persistir override do alias para curl.exe nos profiles do usuário ---
$aliasLines = @(
  'Remove-Item -Path Alias:curl -ErrorAction SilentlyContinue -Force',
  'New-Alias -Name curl -Value curl.exe -Force'
)
foreach($p in @($PROFILE.CurrentUserCurrentHost, $PROFILE.CurrentUserAllHosts)) {
  if (!(Test-Path $p)) { New-Item -ItemType File -Path $p -Force | Out-Null }
  $content = Get-Content -Path $p -Raw -ErrorAction SilentlyContinue
  $needs = $false
  foreach($line in $aliasLines) { if ($content -notlike "*$line*") { $needs = $true } }
  if ($needs) {
    Copy-Item -Path $p -Destination "$p.bak" -Force
    Add-Content -Path $p -Value "`n# Force curl to call curl.exe and remove PowerShell's alias`n$($aliasLines -join "`n")"
    Write-Output "Alias override adicionado: $p (backup em $p.bak)"
  } else {
    Write-Output "Alias override já presente: $p"
  }
}

# Aplicar imediatamente na sessão atual
Remove-Item -Path Alias:curl -ErrorAction SilentlyContinue -Force
New-Alias -Name curl -Value curl.exe -Force
